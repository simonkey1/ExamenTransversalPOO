package cl.duoc.impulsopyme;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Aplicación principal JavaFX de Academia Impulso Pyme.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/impulsopyme/view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1120, 680);
        stage.setTitle("Academia Impulso Pyme — Gestión de inscripciones");
        stage.setMinWidth(960);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }
}
