package cl.duoc.amunacion;

import cl.duoc.amunacion.dao.VentaDaoMySql;
import cl.duoc.amunacion.dao.VentaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // El repositorio debe existir antes de cargar la vista: MainController lo pide al crearse
        VentaRepository.inicializar(new VentaDaoMySql());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("main-view.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1050, 620);

        URL cssUrl = App.class.getResource("estilos.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("AMU-NACIÓN — Gestión de Ventas de Armas");
        stage.setMinWidth(920);
        stage.setMinHeight(540);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}