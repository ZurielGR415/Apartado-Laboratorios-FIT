package application;

import javafx.application.Application;

public class Main {
    public static void main(String[] args) {
        CIndicadores.cargadedatos();
        Application.launch(CIndicadores.class, args);
    }
}
