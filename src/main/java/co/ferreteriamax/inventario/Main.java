package co.ferreteriamax.inventario;

import co.ferreteriamax.inventario.dao.impl.CategoriaDAOImpl;
import co.ferreteriamax.inventario.dao.impl.ProductoDAOImpl;
import co.ferreteriamax.inventario.servicio.ProductoServicio;
import co.ferreteriamax.inventario.vista.MenuProductos;

import java.util.Scanner;

/**
 * Punto de entrada del modulo de inventario de Ferreteria Max.
 * Ensambla las capas: DAO (JDBC) -> Servicio -> Vista (consola).
 *
 * Evidencia SENA GA7-220501096-AA2-EV01 - Codificacion de modulos del software.
 *
 * @author Yesid Mauricio Rincon Joya
 */
public class Main {

    public static void main(String[] args) {
        ProductoServicio productoServicio = new ProductoServicio(
                new ProductoDAOImpl(), new CategoriaDAOImpl());

        try (Scanner lector = new Scanner(System.in)) {
            new MenuProductos(productoServicio, lector).iniciar();
        }
    }
}
