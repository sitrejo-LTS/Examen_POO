package dev.xrhozt.examen_poo.controller;

import dev.xrhozt.examen_poo.Navegador;
import dev.xrhozt.examen_poo.dao.PersistenciaException;
import dev.xrhozt.examen_poo.model.Aventurero;
import dev.xrhozt.examen_poo.model.MaestroGremio;
import dev.xrhozt.examen_poo.model.ValidacionException;
import dev.xrhozt.examen_poo.repository.AventureroRepository;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.text.DecimalFormat;
import java.util.Optional;


public class MainController {

    private static final DecimalFormat FORMATO_ORO = new DecimalFormat("#,##0.##");

    private AventureroRepository repo;

    @FXML private Label lblTotalAventureros;
    @FXML private Label lblSumaRecompensas;
    @FXML private TextField txtBuscar;
    @FXML private Button evaluarButton;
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
    @FXML private TableColumn<Aventurero, String> colRecompensa;

    @FXML
    private void initialize(){
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory( c -> new  SimpleStringProperty(c.getValue().getNombre()));
        colTipo.setCellValueFactory( c -> new  SimpleStringProperty(c.getValue().getTipo()));
        colTier.setCellValueFactory( c -> new SimpleStringProperty(c.getValue().getTier()));
        colNivel.setCellValueFactory(c-> new SimpleObjectProperty<>(c.getValue().getNivel()));
        colMaestro.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getMaestro()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colRecompensa.setCellValueFactory(c -> new ReadOnlyStringWrapper(FORMATO_ORO.format(c.getValue().getRecompensaFinal())));
        txtBuscar.textProperty().addListener((obs, anterior, nuevoTexto) -> filtrar(nuevoTexto));
        var sinSeleccion = tblAventureros.getSelectionModel().selectedItemProperty().isNull();
        editarButton.disableProperty().bind(sinSeleccion);
        eliminarButton.disableProperty().bind(sinSeleccion);
        evaluarButton.disableProperty().bind(sinSeleccion);
    }

    @FXML
    private void onEvaluar(){
        Aventurero seleccion = tblAventureros.getSelectionModel().getSelectedItem();
        if (seleccion == null){
            return;
        }
        TextInputDialog dialogo = new TextInputDialog();
        dialogo.setTitle("Evaluar misión");
        dialogo.setHeaderText("Evaluar a " + seleccion.getNombre());
        dialogo.setContentText("Nivel mínimo de la misión (1 a 100):");
        Optional<String> texto = dialogo.showAndWait();
        if (texto.isEmpty()){
            return;
        }
        try {
            int nivel = leerNivelMision(texto.get());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Resultado", "Evaluación de misión",
                    seleccion.describirParticipacion(nivel));
        } catch (ValidacionException e){
            mostrarAlerta(Alert.AlertType.WARNING, "Revise los datos", "No se pudo evaluar", e.getMessage());
        }
    }

    @FXML
    private void onRegistrar(){
        RegistroController formulario = Navegador.navegar("registro-view.fxml", "Registrar aventurero");
        formulario.setRepositorio(repo);
        formulario.prepararRegistro();
    }

    @FXML
    private void onEditar(){
        Aventurero seleccion = tblAventureros.getSelectionModel().getSelectedItem();
        if (seleccion == null){
            return;
        }
        RegistroController formulario = Navegador.navegar("registro-view.fxml", "Editar aventurero");
        formulario.setRepositorio(repo);
        formulario.prepararEdicion(seleccion);
    }

    @FXML
    private void onEliminar(){
        Aventurero seleccion = tblAventureros.getSelectionModel().getSelectedItem();
        if(seleccion == null){
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion requerida", "Ningun Aventurero Seleccionado" ,
                    "Por favor, haga click en un aventurero de la tabla para eliminar");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar a " + seleccion.getNombre() + " (" + seleccion.getCodigo() + ")?",
                ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Esta acción no se puede deshacer");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK){
            return;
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
            repo.listarAventureros();
            tblAventureros.setItems(FXCollections.observableArrayList(repo.obtenerConsulta(txtBuscar.getText())));
            lblTotalAventureros.setText(String.valueOf(repo.obtenerTotalAventureros()));
            lblSumaRecompensas.setText(FORMATO_ORO.format(repo.obtenerSumaRecompensas()) + " monedas de oro");
        } catch (PersistenciaException e) {
            tblAventureros.setItems(FXCollections.observableArrayList());
            lblTotalAventureros.setText("0");
            lblSumaRecompensas.setText("0 monedas de oro");
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudieron cargar los datos", e.getMessage());
        }
    }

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

