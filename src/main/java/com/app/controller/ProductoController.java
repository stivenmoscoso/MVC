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
                "Actualizar producto", "Eliminar producto",
                "Buscar por categoria", "Actualizar stock", "Salir"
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
                case 6 -> buscarPorCategoria();
                case 7 -> actualizarStock();
                case 8 -> running = false;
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
        String categoria = view.askInput("Categoria del producto");
        String precioTexto = view.askInput("Precio del producto");
        String stockTexto = view.askInput("Stock inicial del producto");

        if (nombre == null || categoria == null || precioTexto == null || stockTexto == null) {
            view.showError("Operacion cancelada.");
            return;
        }

        if (nombre.isBlank() || categoria.isBlank() || precioTexto.isBlank() || stockTexto.isBlank()) {
            view.showError("Nombre, categoria, precio y stock son requeridos.");
            return;
        }

        try {
            double precio = Double.parseDouble(precioTexto);
            int stock = Integer.parseInt(stockTexto);
            if (stock < 0) {
                view.showError("El stock no puede ser negativo.");
                return;
            }

            Producto nuevo = new Producto(0, nombre, categoria, precio, stock);
            productoDAO.save(nuevo);
            view.showMessage("Producto creado con ID: " + nuevo.getId());
        } catch (NumberFormatException e) {
            view.showError("Precio o stock invalido.");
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
            String categoria = view.askInput("Nueva categoria [" + producto.getCategoria() + "]");
            String precioTexto = view.askInput("Nuevo precio [" + producto.getPrecio() + "]");
            String stockTexto = view.askInput("Nuevo stock [" + producto.getStock() + "]");

            if (nombre == null || categoria == null || precioTexto == null || stockTexto == null) {
                view.showError("Operacion cancelada.");
                return;
            }

            if (!nombre.isBlank()) {
                producto.setNombre(nombre);
            }
            if (!categoria.isBlank()) {
                producto.setCategoria(categoria);
            }

            if (!precioTexto.isBlank()) {
                producto.setPrecio(Double.parseDouble(precioTexto));
            }
            if (!stockTexto.isBlank()) {
                int stock = Integer.parseInt(stockTexto);
                if (stock < 0) {
                    view.showError("El stock no puede ser negativo.");
                    return;
                }
                producto.setStock(stock);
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

    public void buscarPorCategoria() {
        String categoria = view.askInput("Categoria a buscar");
        if (categoria == null) {
            view.showError("Operacion cancelada.");
            return;
        }
        if (categoria.isBlank()) {
            view.showError("La categoria es requerida.");
            return;
        }

        List<Producto> productos = productoDAO.findByCategoria(categoria);
        if (productos.isEmpty()) {
            view.showMessage("No se encontraron productos para la categoria indicada.");
        } else {
            view.showProductos(productos);
        }
    }

    public void actualizarStock() {
        String idTexto = view.askInput("ID del producto");
        String stockTexto = view.askInput("Nuevo stock");

        if (idTexto == null || stockTexto == null) {
            view.showError("Operacion cancelada.");
            return;
        }

        try {
            int id = Integer.parseInt(idTexto);
            int stock = Integer.parseInt(stockTexto);

            if (stock < 0) {
                view.showError("El stock no puede ser negativo.");
                return;
            }

            boolean ok = productoDAO.updateStock(id, stock);
            view.showMessage(ok ? "Stock actualizado." : "No se encontro el producto.");
        } catch (NumberFormatException e) {
            view.showError("ID o stock invalido.");
        }
    }
}
