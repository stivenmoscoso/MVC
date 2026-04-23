package com.app;

import com.app.config.AppConfig;
import com.app.controller.ProductoController;
import com.app.controller.UsuarioController;
import com.app.dao.ProductoDAO;
import com.app.dao.UsuarioDAO;
import com.app.dao.impl.ProductoDAOImpl;
import com.app.dao.impl.UsuarioDAOImpl;
import com.app.view.ConsoleView;
import com.app.view.SwingView;
import com.app.view.View;

public class Main {

    public static void main(String[] args) {
        AppConfig config = AppConfig.getInstance();
        View view = createView(config.getViewType());

        UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
        ProductoDAO productoDAO = new ProductoDAOImpl();

        UsuarioController usuarioController = new UsuarioController(view, usuarioDAO);
        ProductoController productoController = new ProductoController(view, productoDAO);

        view.showMessage("Bienvenido a " + config.getAppName());

        boolean running = true;
        while (running) {
            String[] menuPrincipal = {
                    "Gestionar usuarios",
                    "Gestionar productos",
                    "Salir"
            };

            view.showMenu(menuPrincipal, "Menu Principal");
            int choice = view.getMenuChoice();

            switch (choice) {
                case 1 -> usuarioController.run();
                case 2 -> productoController.run();
                case 3 -> running = false;
                default -> view.showError("Opcion no valida");
            }
        }

        view.showMessage("Hasta luego.");
    }

    private static View createView(String type) {
        return switch (type.toLowerCase()) {
            case "swing" -> new SwingView();
            default -> new ConsoleView();
        };
    }
}
