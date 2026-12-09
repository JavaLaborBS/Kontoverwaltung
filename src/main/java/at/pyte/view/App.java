package at.pyte.view;

import at.pyte.domain.models.Konto;
import at.pyte.view.dialogs.KontoAnlegenDialog;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    private final ObservableList<Konto> konten = FXCollections.observableArrayList();

    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Kontoverwaltung");
        showSelectionMenu();
        stage.show();
    }

    public void showSelectionMenu() {
        stage.setScene(new Scene(new SelectionMenu(this, konten), 600, 400));
    }

    public void showKontoMenu(Konto selectedKonto) {
        stage.setScene(new Scene(new KontoMenu(this, selectedKonto, konten), 600, 400));
    }

    public void showKontoAnlegenDialog() {
        KontoAnlegenDialog dialog = new KontoAnlegenDialog();
        dialog.initOwner(stage);

        // Nur beim Speichern gibt es ein Ergebnis.
        // Die ObservableList aktualisiert anschließend die Anzeige im Hauptmenü.
        dialog.showAndWait().ifPresent(konto -> {
            konten.add(konto);
        });
    }

}
