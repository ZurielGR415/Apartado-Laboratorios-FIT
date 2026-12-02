package application.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class CVista {

    @FXML private StackPane panelContenido;
    @FXML private Label lblTituloBarra;
    @FXML private Label lblFecha;
    @FXML private Label lblEdificio;

    @FXML private Button btnInicio;
    @FXML private Button btnApartar;
    @FXML private Button btnApartados;
    @FXML private Button btnDisponibilidad;
    @FXML private Button btnLaboratorios;
    @FXML private Button btnMaestros;
    @FXML private Button btnReportes;
    @FXML private Button btnAyuda;
    @FXML private Button btnEdificio;

    public StackPane getPanelContenido() { return panelContenido; }
    public Label getLblTituloBarra() { return lblTituloBarra; }
    public Label getLblFecha() { return lblFecha; }
    public Label getLblEdificio() { return lblEdificio; }

    public Button getBtnInicio() { return btnInicio; }
    public Button getBtnApartar() { return btnApartar; }
    public Button getBtnApartados() { return btnApartados; }
    public Button getBtnDisponibilidad() { return btnDisponibilidad; }
    public Button getBtnLaboratorios() { return btnLaboratorios; }
    public Button getBtnMaestros() { return btnMaestros; }
    public Button getBtnReportes() { return btnReportes; }
    public Button getBtnAyuda() { return btnAyuda; }
    public Button getBtnEdificio() { return btnEdificio; }
}
