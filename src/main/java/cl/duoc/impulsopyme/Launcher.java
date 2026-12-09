package cl.duoc.impulsopyme;

import javafx.application.Application;

/**
 * Punto de entrada sin herencia directa de Application para ejecución desde IDE o JAR.
 */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
