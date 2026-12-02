module ApartadosLabFIT {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires java.sql;
    requires java.desktop;
    requires com.github.librepdf.openpdf;

    exports application;
    exports application.controller;
    exports application.modelo;
    exports application.Librerias;

    opens application to javafx.graphics, javafx.fxml;
    opens application.controller to javafx.graphics, javafx.fxml;
    opens application.modelo to javafx.base;
}
