package dev.xrhozt.examen_poo;

import dev.xrhozt.examen_poo.controller.MainController;
import dev.xrhozt.examen_poo.repository.AventureroRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        Navegador.setStage(stage);
        stage.setMinHeight(600);
        stage.setMinWidth(800);

        MainController controlador = Navegador.navegar("main-view.fxml", "Control de Examenes");
        controlador.setRepositorio(new AventureroRepository());

        stage.show();
    }
}
