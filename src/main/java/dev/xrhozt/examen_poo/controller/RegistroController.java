package dev.xrhozt.examen_poo.controller;

import dev.xrhozt.examen_poo.Navegador;
import dev.xrhozt.examen_poo.dao.PersistenciaException;
import dev.xrhozt.examen_poo.model.ValidacionException;
import dev.xrhozt.examen_poo.model.Aventurero;
import dev.xrhozt.examen_poo.model.GuerreroADistancia;
import dev.xrhozt.examen_poo.model.GuerreroCuerpoACuerpo;
import dev.xrhozt.examen_poo.model.MaestroGremio;
import dev.xrhozt.examen_poo.repository.AventureroRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

/** Formulario (vista secundaria) para registrar */
public class RegistroController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTier;
    @FXML private TextField txtAnios;
    @FXML private TextField txtNivel;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private HBox boxCuerpo;
    @FXML private ComboBox<String> cmbArmadura;
    @FXML private HBox boxDistancia;
    @FXML private ComboBox<String> cmbEspecializacion;
    @FXML private TextField txtAlcance;
    @FXML private ComboBox<MaestroGremio> cmbMaestro;
    @FXML private CheckBox chkMaestroNuevo;
    @FXML private GridPane gridMaestroNuevo;
    @FXML private TextField txtCodigoMaestro;
    @FXML private TextField txtNombreMaestro;
    @FXML private ComboBox<String> cmbRango;
    @FXML private TextField txtAniosServicio;
    @FXML private Button btnGuardar;

    private AventureroRepository repositorio;
    private Aventurero original;

    @FXML
    private void initialize() {
        cmbTier.setItems(FXCollections.observableArrayList(Aventurero.TIERS));
        cmbEstado.setItems(FXCollections.observableArrayList(Aventurero.ESTADOS));
        cmbTipo.setItems(FXCollections.observableArrayList(GuerreroCuerpoACuerpo.TIPO, GuerreroADistancia.TIPO));
        cmbArmadura.setItems(FXCollections.observableArrayList(GuerreroCuerpoACuerpo.ARMADURAS));
        cmbEspecializacion.setItems(FXCollections.observableArrayList(GuerreroADistancia.ESPECIALIZACIONES));
        cmbRango.setItems(FXCollections.observableArrayList(MaestroGremio.RANGOS));

        // RF6: solo quedan habilitados los datos propios del tipo elegido.
        cmbTipo.valueProperty().addListener((obs, anterior, tipo) -> habilitarDatosPropios(tipo));
        habilitarDatosPropios(null);

        // RF1: elegir un maestro registrado o registrar uno nuevo en el mismo formulario.
        chkMaestroNuevo.selectedProperty().addListener((obs, anterior, nuevo) -> habilitarMaestroNuevo(nuevo));
        habilitarMaestroNuevo(false);

        cmbEstado.setValue(Aventurero.ESTADO_REGISTRADO);
        cmbEstado.setDisable(true);
    }

    public void setRepositorio(AventureroRepository repositorio) {
        this.repositorio = repositorio;
        try {
            cmbMaestro.setItems(FXCollections.observableArrayList(repositorio.listarMaestros()));
        } catch (PersistenciaException e) {
            mostrarError("No se pudieron cargar los maestros de gremio", e.getMessage());
        }
    }

    public void prepararRegistro() {
        original = null;
        lblTitulo.setText("Registrar aventurero");
        cmbEstado.setValue(Aventurero.ESTADO_REGISTRADO);
        cmbEstado.setDisable(true);
    }

    /** Abre el formulario con los datos cargados; */
    public void prepararEdicion(Aventurero aventurero) {
        original = aventurero;
        lblTitulo.setText("Editar aventurero");

        txtCodigo.setText(aventurero.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(aventurero.getNombre());
        cmbTier.setValue(aventurero.getTier());
        txtAnios.setText(String.valueOf(aventurero.getAniosExperiencia()));
        txtNivel.setText(String.valueOf(aventurero.getNivel()));
        cmbEstado.setValue(aventurero.getEstado());
        cmbEstado.setDisable(false);
        cmbTipo.setValue(aventurero.getTipo());
        cmbTipo.setDisable(true);
        cmbMaestro.setValue(aventurero.getMaestro());

        if (aventurero instanceof GuerreroCuerpoACuerpo cuerpo) {
            cmbArmadura.setValue(cuerpo.getCalidadArmadura());
        } else if (aventurero instanceof GuerreroADistancia distancia) {
            cmbEspecializacion.setValue(distancia.getEspecializacion());
            txtAlcance.setText(String.valueOf(distancia.getAlcanceMetros()));
        }
    }

    private void habilitarDatosPropios(String tipo) {
        boxCuerpo.setDisable(!GuerreroCuerpoACuerpo.TIPO.equals(tipo));
        boxDistancia.setDisable(!GuerreroADistancia.TIPO.equals(tipo));
    }

    private void habilitarMaestroNuevo(boolean nuevo) {
        gridMaestroNuevo.setDisable(!nuevo);
        cmbMaestro.setDisable(nuevo);
    }
// se necesita repo para implementar esto
    @FXML
    private void onGuardar() {
        try {
            Aventurero aventurero = construirAventurero();
            boolean maestroNuevo = chkMaestroNuevo.isSelected();
            if (original == null) {
                repositorio.registrar(aventurero, maestroNuevo);
            } else {
                repositorio.actualizar(aventurero, maestroNuevo);
            }
            volver();
        } catch (ValidacionException e) {
            mostrarAdvertencia("No se pudo guardar", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        volver();
    }

    /**
     Arma el objeto del modelo; las clases del modelo validan cada dato y lanzan una
     ValidacionException que indica qué corregir. En edición se crea un objeto nuevo con el
     mismo código, así un rechazo no altera al original de la tabla.
     */
    private Aventurero construirAventurero() throws ValidacionException {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw ValidacionException.campoVacio("Tipo de guerrero");
        }
        String codigo = (original != null) ? original.getCodigo() : txtCodigo.getText();
        String nombre = txtNombre.getText();
        String tier = cmbTier.getValue();
        int anios = leerEntero("Años de experiencia", txtAnios.getText());
        int nivel = leerEntero("Nivel", txtNivel.getText());
        String estado = (original == null) ? Aventurero.ESTADO_REGISTRADO : cmbEstado.getValue();

        if (GuerreroCuerpoACuerpo.TIPO.equals(tipo)) {
            return new GuerreroCuerpoACuerpo(codigo, nombre, tier, anios, nivel, estado, obtenerMaestro(),
                    cmbArmadura.getValue());
        }
        return new GuerreroADistancia(codigo, nombre, tier, anios, nivel, estado, obtenerMaestro(),
                cmbEspecializacion.getValue(), leerEntero("Alcance de ataque (m)", txtAlcance.getText()));
    }

    private MaestroGremio obtenerMaestro() throws ValidacionException {
        if (!chkMaestroNuevo.isSelected()) {
            MaestroGremio maestro = cmbMaestro.getValue();
            if (maestro == null) {
                throw ValidacionException.campoVacio("Maestro de gremio");
            }
            return maestro;
        }
        return new MaestroGremio(txtCodigoMaestro.getText(), txtNombreMaestro.getText(), cmbRango.getValue(),
                leerEntero("Años de servicio", txtAniosServicio.getText()));
    }


    private int leerEntero(String campo, String texto) throws ValidacionException {
        if (texto == null || texto.isBlank()) {
            throw ValidacionException.campoVacio(campo);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw ValidacionException.formatoInvalido(campo, "Ingrese solo números enteros, sin letras ni decimales.");
        }
    }

    private void mostrarAdvertencia(String encabezado, String mensaje) {
        mostrarAlerta(Alert.AlertType.WARNING, "Revise los datos", encabezado, mensaje);
    }

    private void mostrarError(String encabezado, String mensaje) {
        mostrarAlerta(Alert.AlertType.ERROR, "Error", encabezado, mensaje);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String encabezado, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.showAndWait();
    }

    private void volver() {
        MainController principal = Navegador.navegar("main-view.fxml", "Gremio Dungeoneer");
        principal.setRepositorio(repositorio);
    }
}
