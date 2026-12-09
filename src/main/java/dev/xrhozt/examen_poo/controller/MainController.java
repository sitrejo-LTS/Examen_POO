package dev.xrhozt.examen_poo.controller;

import dev.xrhozt.examen_poo.Navegador;
import dev.xrhozt.examen_poo.dao.PersistenciaException;
import dev.xrhozt.examen_poo.model.Aventurero;
import dev.xrhozt.examen_poo.model.MaestroGremio;
import dev.xrhozt.examen_poo.model.ValidacionException;
import dev.xrhozt.examen_poo.repository.AventureroRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;


public class MainController {

    private AventureroRepository repo;

    @FXML private Label lblTotalAventureros;
    @FXML private Label lblSumaRecompensas;
    @FXML private TextField txtBuscar;
    @FXML private Button evaluarBotton;
    @FXML private Button registrarButton;
    @FXML private Button editarButton;
    @FXML private Button eliminarButton;

    //Tabla Vista principal
    @FXML private TableView<Aventurero> tblAventureros;
    @FXML private TableColumn< Aventurero, String> colCodigo;
    @FXML private TableColumn<Aventurero, String> colNombre;
    @FXML private TableColumn<Aventurero, String> colTipo;
    @FXML private TableColumn<Aventurero, String> colTier;
    @FXML private TableColumn<Aventurero, Integer> colNivel;
    @FXML private TableColumn<Aventurero, MaestroGremio> colMaestro;
    @FXML private TableColumn<Aventurero, String> colEstado;
    @FXML private TableColumn<Aventurero, Integer> colRecompensa;

    @FXML
    private void initialize(){
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory( c -> new  SimpleStringProperty(c.getValue().getNombre()));
        colTipo.setCellValueFactory( c -> new  SimpleStringProperty(c.getValue().getTipo()));
        colTier.setCellValueFactory( c -> new SimpleStringProperty(c.getValue().getTier()));
        colNivel.setCellValueFactory(c-> new SimpleObjectProperty<>(c.getValue().getNivel()));
        colMaestro.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getMaestro()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colRecompensa.setCellValueFactory( c -> new SimpleObjectProperty<>(c.getValue().calcularRecompensaBase()));

        //lisener para la busqueda activa
        txtBuscar.textProperty().addListener((obs, anterior, nuevoTexto) -> filtrar(nuevoTexto));


    }

    @FXML
    private void onEvaluar(){
    }
    @FXML
    private void onRegistrar(){
        MainController principal = Navegador.navegar("registro-view.fxml", "Registrar aventurero");
    }
    @FXML
    private void onEditar(){
        MainController principal = Navegador.navegar("registro-view.fxml", "Registrar aventurero");
    }
    @FXML
    private void onEliminar(){
        Aventurero seleccion = tblAventureros.getSelectionModel().getSelectedItem();
        if(seleccion == null){
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion requerida", "Ningun Aventurero Seleccionado" ,
                    "Por favor, haga click en un aventurero de la tabla para eliminar");
        }
        try {
            repo.eliminarAventurero(seleccion.getCodigo());
            cargarTabla();
        } catch (PersistenciaException e){
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar", "No se pudo Eliminar Aventurero", e.getMessage());
        }
    }

    public void setRepositorio(AventureroRepository repo){
        this.repo = repo;
        cargarTabla();
    }

    private void filtrar(String texto){
        if (repo == null){
            return;
        }
        tblAventureros.setItems(FXCollections.observableArrayList(repo.obtenerConsulta(texto)));
    }
    private void cargarTabla() {
        if (repo == null){
            return;
        }
        try {
            tblAventureros.setItems(FXCollections.observableArrayList(repo.listarAventureros()));
            lblTotalAventureros.setText(String.valueOf(repo.obtenerTotalAventureros()));
            lblSumaRecompensas.setText(String.valueOf(repo.obtenerSumaRecompenza()));
        } catch (PersistenciaException e) {
            tblAventureros.getItems().clear();
            lblTotalAventureros.setText("0");
            lblSumaRecompensas.setText("0");
        //hay que ver donde mostramos este error en la vista pricipal
        }
    }
    /** Convierte el texto ingresado en un nivel de misión entre 1 y 100. */
    private int leerNivelMision(String texto) throws ValidacionException {
        String campo = "Nivel mínimo de la misión";
        if (texto == null || texto.isBlank()) {
            throw ValidacionException.campoVacio(campo);
        }
        int nivel;
        try {
            nivel = Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw ValidacionException.formatoInvalido(campo, "Ingrese solo números enteros, sin letras ni decimales.");
        }
        if (nivel < 1 || nivel > 100) {
            throw ValidacionException.rangoInvalido(campo, 1, 100);
        }
        return nivel;
    }
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String encabezado, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.showAndWait();
    }




    }

