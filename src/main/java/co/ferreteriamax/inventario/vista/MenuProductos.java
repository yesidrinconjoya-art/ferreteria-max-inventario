package co.ferreteriamax.inventario.vista;

import co.ferreteriamax.inventario.excepcion.ValidacionException;
import co.ferreteriamax.inventario.modelo.Categoria;
import co.ferreteriamax.inventario.modelo.Producto;
import co.ferreteriamax.inventario.servicio.ProductoServicio;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Interfaz de consola del modulo de inventario de Ferreteria Max.
 * Permite al Almacenista o Administrador ejecutar el CRUD de productos.
 *
 * @author Yesid Mauricio Rincon Joya
 */
public class MenuProductos {

    private static final String LINEA = "-".repeat(84);

    private final ProductoServicio productoServicio;
    private final Scanner lector;

    public MenuProductos(ProductoServicio productoServicio, Scanner lector) {
        this.productoServicio = productoServicio;
        this.lector = lector;
    }

    /** Muestra el menu principal hasta que el usuario elija salir. */
    public void iniciar() {
        int opcion;
        do {
            mostrarOpciones();
            opcion = leerEntero("Seleccione una opcion: ");
            try {
                ejecutarOpcion(opcion);
            } catch (SQLException e) {
                System.out.println("[ERROR BD] " + e.getMessage());
            } catch (ValidacionException e) {
                System.out.println("[VALIDACION] " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void mostrarOpciones() {
        System.out.println();
        System.out.println("=========== FERRETERIA MAX - INVENTARIO ===========");
        System.out.println(" 1. Registrar producto          (Insercion)");
        System.out.println(" 2. Listar todos los productos  (Consulta)");
        System.out.println(" 3. Buscar producto por id      (Consulta)");
        System.out.println(" 4. Buscar producto por nombre  (Consulta)");
        System.out.println(" 5. Productos con stock bajo    (Consulta)");
        System.out.println(" 6. Actualizar producto         (Actualizacion)");
        System.out.println(" 7. Eliminar producto           (Eliminacion)");
        System.out.println(" 0. Salir");
        System.out.println("===================================================");
    }

    private void ejecutarOpcion(int opcion) throws SQLException, ValidacionException {
        switch (opcion) {
            case 1 -> registrarProducto();
            case 2 -> imprimirTabla(productoServicio.consultarTodos());
            case 3 -> buscarPorId();
            case 4 -> imprimirTabla(productoServicio.consultarPorNombre(
                    leerTexto("Texto a buscar: ")));
            case 5 -> imprimirTabla(productoServicio.consultarStockBajo());
            case 6 -> actualizarProducto();
            case 7 -> eliminarProducto();
            case 0 -> System.out.println("Hasta pronto.");
            default -> System.out.println("Opcion no valida.");
        }
    }

    private void registrarProducto() throws SQLException, ValidacionException {
        System.out.println("\n--- Registrar producto ---");
        mostrarCategorias();
        Producto producto = new Producto(
                leerTexto("Codigo: ").toUpperCase(),
                leerTexto("Nombre: "),
                leerTexto("Descripcion: "),
                leerDecimal("Precio de compra: "),
                leerDecimal("Precio de venta: "),
                leerEntero("Stock: "),
                leerEntero("Stock minimo: "),
                leerEntero("Id categoria: "));
        int idGenerado = productoServicio.registrarProducto(producto);
        System.out.println("Producto registrado con id " + idGenerado);
    }

    private void buscarPorId() throws SQLException {
        int idProducto = leerEntero("Id del producto: ");
        Optional<Producto> encontrado = productoServicio.consultarPorId(idProducto);
        if (encontrado.isPresent()) {
            imprimirDetalle(encontrado.get());
        } else {
            System.out.println("No existe un producto con id " + idProducto);
        }
    }

    private void actualizarProducto() throws SQLException, ValidacionException {
        int idProducto = leerEntero("Id del producto a actualizar: ");
        Optional<Producto> encontrado = productoServicio.consultarPorId(idProducto);
        if (encontrado.isEmpty()) {
            System.out.println("No existe un producto con id " + idProducto);
            return;
        }
        Producto producto = encontrado.get();
        imprimirDetalle(producto);
        System.out.println("Deje vacio un campo para conservar su valor actual.");

        producto.setCodigo(leerTextoOpcional("Codigo", producto.getCodigo()).toUpperCase());
        producto.setNombre(leerTextoOpcional("Nombre", producto.getNombre()));
        producto.setDescripcion(leerTextoOpcional("Descripcion", producto.getDescripcion()));
        producto.setPrecioCompra(leerDecimalOpcional("Precio de compra", producto.getPrecioCompra()));
        producto.setPrecioVenta(leerDecimalOpcional("Precio de venta", producto.getPrecioVenta()));
        producto.setStock(leerEnteroOpcional("Stock", producto.getStock()));
        producto.setStockMinimo(leerEnteroOpcional("Stock minimo", producto.getStockMinimo()));
        producto.setIdCategoria(leerEnteroOpcional("Id categoria", producto.getIdCategoria()));

        if (productoServicio.actualizarProducto(producto)) {
            System.out.println("Producto actualizado correctamente.");
        }
    }

    private void eliminarProducto() throws SQLException {
        int idProducto = leerEntero("Id del producto a eliminar: ");
        Optional<Producto> encontrado = productoServicio.consultarPorId(idProducto);
        if (encontrado.isEmpty()) {
            System.out.println("No existe un producto con id " + idProducto);
            return;
        }
        imprimirDetalle(encontrado.get());
        String confirmacion = leerTexto("Confirma la eliminacion? (S/N): ");
        if (confirmacion.equalsIgnoreCase("S")
                && productoServicio.eliminarProducto(idProducto)) {
            System.out.println("Producto eliminado.");
        } else {
            System.out.println("Operacion cancelada.");
        }
    }

    // ---------------------------------------------------------------
    // Impresion
    // ---------------------------------------------------------------

    private void mostrarCategorias() throws SQLException {
        System.out.println("Categorias disponibles:");
        for (Categoria categoria : productoServicio.consultarCategorias()) {
            System.out.println("  " + categoria);
        }
    }

    private void imprimirTabla(List<Producto> productos) {
        if (productos.isEmpty()) {
            System.out.println("No se encontraron productos.");
            return;
        }
        System.out.println(LINEA);
        System.out.printf("%-4s %-8s %-32s %12s %6s  %s%n",
                "ID", "CODIGO", "NOMBRE", "P. VENTA", "STOCK", "CATEGORIA");
        System.out.println(LINEA);
        productos.forEach(System.out::println);
        System.out.println(LINEA);
        System.out.println("Total: " + productos.size() + " producto(s)");
    }

    private void imprimirDetalle(Producto producto) {
        System.out.println(LINEA);
        System.out.println("Id:            " + producto.getIdProducto());
        System.out.println("Codigo:        " + producto.getCodigo());
        System.out.println("Nombre:        " + producto.getNombre());
        System.out.println("Descripcion:   " + producto.getDescripcion());
        System.out.println("Precio compra: " + producto.getPrecioCompra());
        System.out.println("Precio venta:  " + producto.getPrecioVenta());
        System.out.println("Stock:         " + producto.getStock()
                + (producto.requiereReabastecimiento() ? "  (REABASTECER)" : ""));
        System.out.println("Stock minimo:  " + producto.getStockMinimo());
        System.out.println("Categoria:     " + producto.getNombreCategoria());
        System.out.println("Registrado:    " + producto.getFechaRegistro());
        System.out.println(LINEA);
    }

    // ---------------------------------------------------------------
    // Lectura de datos
    // ---------------------------------------------------------------

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return lector.hasNextLine() ? lector.nextLine().trim() : "0";
    }

    private int leerEntero(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero entero valido.");
            }
        }
    }

    private BigDecimal leerDecimal(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje).replace(",", ".");
            try {
                return new BigDecimal(texto);
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un valor numerico valido.");
            }
        }
    }

    private String leerTextoOpcional(String campo, String valorActual) {
        String texto = leerTexto(campo + " [" + valorActual + "]: ");
        return texto.isEmpty() ? valorActual : texto;
    }

    private int leerEnteroOpcional(String campo, int valorActual) {
        String texto = leerTexto(campo + " [" + valorActual + "]: ");
        try {
            return texto.isEmpty() ? valorActual : Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            System.out.println("Valor invalido, se conserva " + valorActual);
            return valorActual;
        }
    }

    private BigDecimal leerDecimalOpcional(String campo, BigDecimal valorActual) {
        String texto = leerTexto(campo + " [" + valorActual + "]: ").replace(",", ".");
        try {
            return texto.isEmpty() ? valorActual : new BigDecimal(texto);
        } catch (NumberFormatException e) {
            System.out.println("Valor invalido, se conserva " + valorActual);
            return valorActual;
        }
    }
}
