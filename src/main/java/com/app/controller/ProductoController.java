package com.app.controller;

import com.app.dao.ProductoDAO;
import com.app.model.entity.Producto;
import com.app.view.View;

import java.util.List;
import java.util.Optional;

public class ProductoController {

    private final View view;
    private final ProductoDAO productoDAO;

    public ProductoController(View view, ProductoDAO productoDAO) {
        this.view = view;
        this.productoDAO = productoDAO;
    }

    public void run() {
        String[] menuOptions = {
                "Listar todos", "Buscar por ID", "Crear producto",
                "Actualizar producto", "Eliminar producto", "Salir"
        };

        boolean running = true;
        while (running) {
            view.showMenu(menuOptions, "Gestion de Productos");
            int choice = view.getMenuChoice();

            switch (choice) {
                case 1 -> listarTodos();
                case 2 -> buscarPorId();
                case 3 -> crearProducto();
                case 4 -> actualizarProducto();
                case 5 -> eliminarProducto();
                case 6 -> running = false;
                default -> view.showError("Opcion no valida");
            }
        }
        view.showMessage("Saliendo del modulo de productos.");
    }

    public void listarTodos() {
        List<Producto> productos = productoDAO.findAll();
        if (productos.isEmpty()) {
            view.showMessage("No hay productos registrados.");
        } else {
            view.showProductos(productos);
        }
    }

    public void buscarPorId() {
        String input = view.askInput("ID del producto");
        try {
            int id = Integer.parseInt(input);
            Optional<Producto> producto = productoDAO.findById(id);
            if (producto.isPresent()) {
                view.showProducto(producto.get());
            } else {
                view.showError("No se encontro producto con ID " + id);
            }
        } catch (NumberFormatException e) {
            view.showError("ID invalido: " + input);
        }
    }

    public void crearProducto() {
        String nombre = view.askInput("Nombre del producto");
        String precioTexto = view.askInput("Precio del producto");

        if (nombre.isBlank() || precioTexto.isBlank()) {
            view.showError("Nombre y precio son requeridos.");
            return;
        }

        try {
            double precio = Double.parseDouble(precioTexto);
            Producto nuevo = new Producto(0, nombre, precio);
            productoDAO.save(nuevo);
            view.showMessage("Producto creado con ID: " + nuevo.getId());
        } catch (NumberFormatException e) {
            view.showError("Precio invalido.");
        }
    }

    public void actualizarProducto() {
        String input = view.askInput("ID del producto a actualizar");
        try {
            int id = Integer.parseInt(input);
            Optional<Producto> opt = productoDAO.findById(id);

            if (opt.isEmpty()) {
                view.showError("No se encontro producto con ID " + id);
                return;
            }

            Producto producto = opt.get();
            String nombre = view.askInput("Nuevo nombre [" + producto.getNombre() + "]");
            String precioTexto = view.askInput("Nuevo precio [" + producto.getPrecio() + "]");

            if (!nombre.isBlank()) {
                producto.setNombre(nombre);
            }

            if (!precioTexto.isBlank()) {
                producto.setPrecio(Double.parseDouble(precioTexto));
            }

            boolean ok = productoDAO.update(producto);
            view.showMessage(ok ? "Producto actualizado." : "No se pudo actualizar.");
        } catch (NumberFormatException e) {
            view.showError("Dato invalido.");
        }
    }

    public void eliminarProducto() {
        String input = view.askInput("ID del producto a eliminar");
        try {
            int id = Integer.parseInt(input);
            if (view.confirm("Confirmar eliminacion del producto " + id + "?")) {
                boolean ok = productoDAO.deleteById(id);
                view.showMessage(ok ? "Producto eliminado." : "No se encontro el producto.");
            }
        } catch (NumberFormatException e) {
            view.showError("ID invalido.");
        }
    }
}
