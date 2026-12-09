package cl.duoc.impulsopyme;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Aplicación principal JavaFX de Academia Impulso Pyme.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane(new Label("Academia Impulso Pyme — Estructura base"));
        Scene scene = new Scene(root, 640, 360);
        stage.setTitle("Academia Impulso Pyme — Gestión de inscripciones");
        stage.setScene(scene);
        stage.show();
    }
}
