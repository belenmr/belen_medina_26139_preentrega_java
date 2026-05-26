package com.techlab.articulo.menu;

import com.techlab.articulo.model.Articulo;
import com.techlab.articulo.model.Categoria;
import com.techlab.articulo.repository.Repositorio;
import com.techlab.articulo.utils.Secuencias;
import com.techlab.articulo.utils.Validaciones;

/**
 * CONSIGNA DE ESTA CLASE
 * ------------------------------------------------------------
 * Esta clase debe heredar de Menu y encargarse del CRUD de categorías.
 *
 * Debe trabajar con:
 * - Repositorio<Categoria>
 * - Repositorio<Articulo>
 *
 * ¿Por qué necesita también artículos?
 * Porque antes de eliminar una categoría debe verificarse si está
 * siendo utilizada por algún artículo.
 *
 * FUNCIONALIDADES ESPERADAS
 * ------------------------------------------------------------
 * 1) Ingresar categoría
 * 2) Listar categorías
 * 3) Consultar una categoría por código
 * 4) Modificar una categoría
 * 5) Eliminar una categoría
 * 0) Volver
 *
 * VALIDACIONES
 * ------------------------------------------------------------
 * - nombre no vacío
 * - descripción no vacía
 * - no permitir categorías repetidas por nombre
 *
 * REGLA DE NEGOCIO IMPORTANTE
 * ------------------------------------------------------------
 * No se puede eliminar una categoría si existe al menos un artículo
 * asociado a ella.
 *
 * SUGERENCIA DE MÉTODOS
 * ------------------------------------------------------------
 * - ingresarCategoria()
 * - listarCategorias()
 * - consultarCategoria()
 * - modificarCategoria()
 * - eliminarCategoria()
 * - categoriaTieneArticulosAsociados(...)
 */
public class MenuCategorias extends Menu {

	private Repositorio<Categoria> repoCategorias;
    private Repositorio<Articulo> repoArticulos;

    public MenuCategorias(java.util.Scanner scanner, Repositorio<Categoria> repoCategorias, Repositorio<Articulo> repoArticulos) {
        super(scanner);
		this.repoCategorias = repoCategorias;
        this.repoArticulos = repoArticulos;
    }

    @Override
    public void mostrarMenu() {
        System.out.println("\n--- MENÚ CATEGORÍAS ---");
        System.out.println("1 - Ingresar categoría");
        System.out.println("2 - Listar categorías");
        System.out.println("3 - Consultar categoría");
        System.out.println("4 - Modificar categoría");
        System.out.println("5 - Eliminar categoría");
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
                case 1 -> ingresarCategoria();
                case 2 -> listarCategorias();
                case 3 -> consultarCategoria();
                case 4 -> modificarCategoria();
                case 5 -> eliminarCategoria();
                case 0 -> System.out.println("Regresando al menú principal...");
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }

    // TODO:
    // Implementar todos los métodos del CRUD de categorías.
	private void ingresarCategoria() {
        System.out.println("\n--- NUEVA CATEGORÍA ---");
        String nombre = pedirNombreUnico();
        if (nombre == null) return;

        String descripcion = leerTexto("Ingrese la descripción: ");
        if (!Validaciones.validarTextoNoVacio(descripcion)) {
            System.out.println("Error: La descripción no puede estar vacía.");
            return;
        }

        int codigo = Secuencias.generarCodigoCategoria();
        Categoria nueva = new Categoria(codigo, nombre, descripcion);
        repoCategorias.agregar(nueva);
        System.out.println("Categoría creada exitosamente con código: " + codigo);
    }

    private void listarCategorias() {
        System.out.println("\n--- LISTADO DE CATEGORÍAS ---");
        if (repoCategorias.estaVacio()) {
            System.out.println("No hay categorías registradas.");
            return;
        }
        for (Categoria c : repoCategorias.listar()) {
            System.out.println(c);
        }
    }

    private void consultarCategoria() {
        int codigo = leerEntero("Ingrese el código de la categoría a buscar: ");
        Categoria c = repoCategorias.buscarPorCodigo(codigo);
        if (c == null) {
            System.out.println("Error: No se encontró ninguna categoría con ese código.");
        } else {
            System.out.println(c);
        }
    }

    private void modificarCategoria() {
        int codigo = leerEntero("Ingrese el código de la categoría a modificar: ");
        Categoria c = repoCategorias.buscarPorCodigo(codigo);
        if (c == null) {
            System.out.println("Error: Categoría no encontrada.");
            return;
        }

        System.out.println("Modificando la categoría: " + c.getNombre());
        String nuevoNombre = leerTexto("Nuevo nombre (dejar vacío para mantener actual): ");
        if (Validaciones.validarTextoNoVacio(nuevoNombre)) {
            // Validar que no se repita con otra
            if (existeNombreCategoria(nuevoNombre) && !c.getNombre().equalsIgnoreCase(nuevoNombre)) {
                System.out.println("Error: Ya existe otra categoría con ese nombre.");
                return;
            }
            c.setNombre(nuevoNombre);
        }

        String nuevaDesc = leerTexto("Nueva descripción (dejar vacío para mantener actual): ");
        if (Validaciones.validarTextoNoVacio(nuevaDesc)) {
            c.setDescripcion(nuevaDesc);
        }

        System.out.println("Categoría modificada correctamente.");
    }

    private void eliminarCategoria() {
        int codigo = leerEntero("Ingrese el código de la categoría a eliminar: ");
        Categoria c = repoCategorias.buscarPorCodigo(codigo);
        if (c == null) {
            System.out.println("Error: Categoría no encontrada.");
            return;
        }

        if (categoriaTieneArticulosAsociados(c)) {
            System.out.println("Error comercial: No se puede eliminar la categoría porque existen artículos asociados a ella.");
            return;
        }

        repoCategorias.eliminar(c);
        System.out.println("Categoría '" + c.getNombre() + "' eliminada con éxito.");
    }

    // Métodos Auxiliares
    private String pedirNombreUnico() {
        String nombre = leerTexto("Ingrese el nombre de la categoría: ");
        if (!Validaciones.validarTextoNoVacio(nombre)) {
            System.out.println("Error: El nombre no puede estar vacío.");
            return null;
        }
        if (existeNombreCategoria(nombre)) {
            System.out.println("Error: Ya existe una categoría con ese nombre.");
            return null;
        }
        return nombre;
    }

    private boolean existeNombreCategoria(String nombre) {
        for (Categoria c : repoCategorias.listar()) {
            if (c.getNombre().equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }

    private boolean categoriaTieneArticulosAsociados(Categoria categoria) {
        for (Articulo a : repoArticulos.listar()) {
            if (a.getCategoria().getCodigo() == categoria.getCodigo()) {
                return true;
            }
        }
        return false;
    }
}
