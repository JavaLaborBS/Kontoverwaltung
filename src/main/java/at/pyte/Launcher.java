package at.pyte;

import javafx.application.Application;
import at.pyte.view.*;

/**
 * Startklasse ohne "extends Application".
 * Sie verhindert die Fehlermeldung "JavaFX runtime components are missing",
 * wenn du die App in VS Code mit dem Run-Button startest.
 */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}