package com.techlab.articulo.menu;

import com.techlab.articulo.model.Articulo;
import com.techlab.articulo.model.ArticuloAlimenticio;
import com.techlab.articulo.model.ArticuloElectronico;
import com.techlab.articulo.model.Categoria;
import com.techlab.articulo.repository.Repositorio;
import com.techlab.articulo.utils.Secuencias;
import com.techlab.articulo.utils.Validaciones;

/**
 * CONSIGNA DE ESTA CLASE
 * ------------------------------------------------------------
 * Esta clase debe heredar de Menu y encargarse del CRUD de artículos.
 *
 * Debe trabajar con:
 * - Repositorio<Articulo>
 * - Repositorio<Categoria>
 *
 * ¿Por qué necesita también categorías?
 * Porque un artículo debe asociarse a una categoría ya existente.
 *
 * FUNCIONALIDADES ESPERADAS
 * ------------------------------------------------------------
 * 1) Ingresar artículo
 * 2) Listar artículos
 * 3) Consultar un artículo por código
 * 4) Modificar un artículo
 * 5) Eliminar un artículo
 * 0) Volver
 *
 * REQUISITOS IMPORTANTES
 * ------------------------------------------------------------
 * - Antes de crear un artículo, debe verificarse que existan categorías.
 * - Debe preguntarse qué tipo de artículo se quiere crear:
 *   - electrónico
 *   - alimenticio
 * - Debe pedirse:
 *   - nombre
 *   - precio
 *   - categoría por código
 * - Si es electrónico:
 *   - garantía en meses
 * - Si es alimenticio:
 *   - días para vencimiento
 *
 * VALIDACIONES
 * ------------------------------------------------------------
 * - nombre no vacío
 * - precio no negativo
 * - categoría existente
 * - garantía no negativa
 * - días para vencimiento no negativos
 *
 * SUGERENCIA DE MÉTODOS
 * ------------------------------------------------------------
 * - ingresarArticulo()
 * - listarArticulos()
 * - consultarArticulo()
 * - modificarArticulo()
 * - eliminarArticulo()
 * - pedirCategoriaExistente()
 * - pedirNombreArticulo()
 * - pedirPrecioArticulo()
 * - pedirGarantia()
 * - pedirDiasParaVencimiento()
 */
public class MenuArticulos extends Menu {

	private Repositorio<Articulo> repoArticulos;
    private Repositorio<Categoria> repoCategorias;

    public MenuArticulos(java.util.Scanner scanner, Repositorio<Articulo> repoArticulos, Repositorio<Categoria> repoCategorias) {
        super(scanner);
		this.repoArticulos = repoArticulos;
        this.repoCategorias = repoCategorias;
    }

    @Override
    public void mostrarMenu() {
        System.out.println("\n--- MENÚ ARTÍCULOS ---");
        System.out.println("1 - Ingresar artículo");
        System.out.println("2 - Listar artículos");
        System.out.println("3 - Consultar artículo");
        System.out.println("4 - Modificar artículo");
        System.out.println("5 - Eliminar artículo");
        System.out.println("0 - Volver");
    }

    @Override
    public void ejecutar() {
        // TODO:
        // Implementar el loop del menú y llamar a los métodos correspondientes.
		int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opción: ");
            switch (opcion) {
                case 1 -> ingresarArticulo();
                case 2 -> listarArticulos();
                case 3 -> consultarArticulo();
                case 4 -> modificarArticulo();
                case 5 -> eliminarArticulo();
                case 0 -> System.out.println("Regresando al menú principal...");
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }

    // TODO:
    // Implementar todos los métodos del CRUD de artículos.
	private void ingresarArticulo() {
        System.out.println("\n--- NUEVO ARTÍCULO ---");
        // Regla de negocio: No se puede crear un artículo si no existen categorías cargadas.
        if (repoCategorias.estaVacio()) {
            System.out.println("Error: No se pueden crear artículos si no existen categorías cargadas primero.");
            return;
        }

        System.out.println("Seleccione tipo de Artículo:");
        System.out.println("1 - Electrónico");
        System.out.println("2 - Alimenticio");
        int tipo = leerEntero("Opción: ");
        if (tipo != 1 && tipo != 2) {
            System.out.println("Tipo inválido. Cancelando.");
            return;
        }

        String nombre = pedirNombreArticulo();
        if (nombre == null) return;

        double precio = pedirPrecioArticulo();
        if (precio < 0) return;

        Categoria categoria = pedirCategoriaExistente();
        if (categoria == null) return;

        int codigo = Secuencias.generarCodigoArticulo();

        if (tipo == 1) {
            int garantia = pedirGarantia();
            if (garantia < 0) return;
            Articulo Electronico = new ArticuloElectronico(codigo, nombre, precio, categoria, garantia);
            repoArticulos.agregar(Electronico);
        } else {
            int dias = pedirDiasParaVencimiento();
            if (dias < 0) return;
            Articulo alimenticio = new ArticuloAlimenticio(codigo, nombre, precio, categoria, dias);
            repoArticulos.agregar(alimenticio);
        }

        System.out.println("Artículo registrado exitosamente con código automático: " + codigo);
    }

    private void listarArticulos() {
        System.out.println("\n--- LISTADO DE ARTÍCULOS ---");
        if (repoArticulos.estaVacio()) {
            System.out.println("No hay artículos registrados.");
            return;
        }
        for (Articulo a : repoArticulos.listar()) {
            System.out.println(a);
        }
    }

    private void consultarArticulo() {
        int codigo = leerEntero("Ingrese el código del artículo a buscar: ");
        Articulo a = repoArticulos.buscarPorCodigo(codigo);
        if (a == null) {
            System.out.println("Error: Artículo no encontrado.");
        } else {
            System.out.println(a);
        }
    }

    private void modificarArticulo() {
        int codigo = leerEntero("Ingrese el código del artículo a modificar: ");
        Articulo a = repoArticulos.buscarPorCodigo(codigo);
        if (a == null) {
            System.out.println("Error: Artículo no encontrado.");
            return;
        }

        System.out.println("Modificando: " + a.getNombre());
        String nuevoNombre = leerTexto("Nuevo nombre (dejar vacío para mantener): ");
        if (Validaciones.validarTextoNoVacio(nuevoNombre)) {
            a.setNombre(nuevoNombre);
        }

        double nuevoPrecio = leerDouble("Nuevo precio base (ingrese un número negativo para mantener): ");
        if (Validaciones.validarNoNegativo(nuevoPrecio)) {
            a.setPrecio(nuevoPrecio);
        }

        System.out.println("¿Desea cambiar la categoría? (Deje vacío o ponga un ID inválido para mantener)");
        int catCod = leerEntero("Código de la nueva categoría: ");
        Categoria nuevaCat = repoCategorias.buscarPorCodigo(catCod);
        if (nuevaCat != null) {
            a.setCategoria(nuevaCat);
        }

    
        if (a instanceof ArticuloElectronico electronico) {
            int nuevaGarantia = leerEntero("Nuevos meses de garantía (negativo para mantener): ");
            if (Validaciones.validarNoNegativo(nuevaGarantia)) {
                electronico.setGarantiaMeses(nuevaGarantia);
            }
        } else if (a instanceof ArticuloAlimenticio alimenticio) {
            int nuevosDias = leerEntero("Nuevos días para vencimiento (negativo para mantener): ");
            if (Validaciones.validarNoNegativo(nuevosDias)) {
                alimenticio.setDiasParaVencimiento(nuevosDias);
            }
        }

        System.out.println("Artículo actualizado con éxito.");
    }

    private void eliminarArticulo() {
        int codigo = leerEntero("Ingrese el código del artículo a eliminar: ");
        Articulo a = repoArticulos.buscarPorCodigo(codigo);
        if (a == null) {
            System.out.println("Error: Artículo no encontrado.");
            return;
        }
        repoArticulos.eliminar(a);
        System.out.println("Artículo eliminado con éxito.");
    }

    // Métodos Auxiliares para inputs con validaciones integradas
    private String pedirNombreArticulo() {
        String nombre = leerTexto("Nombre del artículo: ");
        if (!Validaciones.validarTextoNoVacio(nombre)) {
            System.out.println("Error: El nombre no puede estar vacío.");
            return null;
        }
        return nombre;
    }

    private double pedirPrecioArticulo() {
        double precio = leerDouble("Precio base: ");
        if (!Validaciones.validarNoNegativo(precio)) {
            System.out.println("Error: El precio no puede ser negativo.");
            return -1;
        }
        return precio;
    }

    private Categoria pedirCategoriaExistente() {
        int codigo = leerEntero("Código de la categoría a asociar: ");
        Categoria c = repoCategorias.buscarPorCodigo(codigo);
        if (c == null) {
            System.out.println("Error: La categoría seleccionada no existe.");
            return null;
        }
        return c;
    }

    private int pedirGarantia() {
        int g = leerEntero("Garantía (en meses): ");
        if (!Validaciones.validarNoNegativo(g)) {
            System.out.println("Error: La garantía no puede ser negativa.");
            return -1;
        }
        return g;
    }

    private int pedirDiasParaVencimiento() {
        int d = leerEntero("Días para el vencimiento: ");
        if (!Validaciones.validarNoNegativo(d)) {
            System.out.println("Error: Los días no pueden ser negativos.");
            return -1;
        }
        return d;
    }
}
