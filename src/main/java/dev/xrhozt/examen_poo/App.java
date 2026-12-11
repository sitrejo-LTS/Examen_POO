package dev.xrhozt.examen_poo;

import dev.xrhozt.examen_poo.controller.MainController;
import dev.xrhozt.examen_poo.dao.DBAventureroDAO;
import dev.xrhozt.examen_poo.dao.DBMaestroDAO;
import dev.xrhozt.examen_poo.repository.AventureroRepository;
import javafx.application.Application;
import javafx.stage.Stage;



public class App extends Application {
    @Override
    public void start(Stage stage)  {
        Navegador.setStage(stage);
        stage.setMinHeight(600);
        stage.setMinWidth(800);
        stage.setWidth(1000);
        stage.setHeight(650);

        AventureroRepository repositorio = new AventureroRepository(new DBAventureroDAO(), new DBMaestroDAO());

        MainController controlador = Navegador.navegar("main-view.fxml", "Gremio Dungeoneer");
        controlador.setRepositorio(repositorio);

        stage.show();
    }
}
