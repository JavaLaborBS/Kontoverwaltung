package at.pyte.view;

import at.pyte.domain.models.Konto;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class App extends Application {

    public final ObservableList<Konto> konten = FXCollections.observableArrayList();

    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Kontoverwaltung");
        showSelectionMenu();
        stage.show();
    }

    private void showSelectionMenu() {
        stage.setScene(new Scene(new SelectionMenu(this, konten), 600, 400));
    }
    
}
