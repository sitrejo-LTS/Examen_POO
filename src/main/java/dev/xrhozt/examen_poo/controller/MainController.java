package dev.xrhozt.examen_poo.controller;

import dev.xrhozt.examen_poo.Navegador;
import dev.xrhozt.examen_poo.dao.MaestroDAO;
import dev.xrhozt.examen_poo.dao.PersistenciaException;
import dev.xrhozt.examen_poo.model.Aventurero;
import dev.xrhozt.examen_poo.model.MaestroGremio;
import dev.xrhozt.examen_poo.model.ValidacionException;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
public class MainController {

    private final MaestroDAO dao = null;
    @FXML private Label mensajeLabel;
    @FXML private Label lblTotalAventureros;
    @FXML private Label lblSumaRecompensas;
    @FXML private TextField txtBuscar;
    @FXML private Button evaluarBotton;
    @FXML private Button registrarButton;
    @FXML private Button editarButton;
    @FXML private Button eliminarButton;

    //Tabla Vista principal
    @FXML private TableView<Aventurero> tblAventurero;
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



    }

    @FXML
    private void onEvaluar(){}
    @FXML
    private void onRegistrar(){
        MainController principal = Navegador.navegar("registro-view.fxml", "Registrar aventurero");
    }
    @FXML
    private void onEditar(){}
    @FXML
    private void onEliminar(){}




    private void cargarTabla() {
        try {
            tblAventurero.setItems(FXCollections.observableArrayList());
        } catch (PersistenciaException e) {
            tblAventurero.getItems().clear();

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



    }

