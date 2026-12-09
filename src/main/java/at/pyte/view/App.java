package at.pyte.view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        Label hallo = new Label("Hallo JavaFX");
        Scene scene = new Scene(new StackPane(hallo), 420, 360);
        stage.setTitle("Aufgabenliste");
        stage.setScene(scene);
        stage.show();
    }
}