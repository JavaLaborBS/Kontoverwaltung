package at.pyte.view;

import at.pyte.domain.models.Konto;
import at.pyte.view.dialogs.KontoAnlegenDialog;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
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
        showView(new SelectionMenu(this, konten));
    }

    public void showKontoMenu(Konto selectedKonto) {
        showView(new KontoMenu(this, selectedKonto, konten));
    }

    private void showView(Parent inhalt) {
        // Menüitem hinzufügen -> beenden
        MenuItem beenden = new MenuItem("Beenden");
        beenden.setAccelerator(KeyCombination.keyCombination("Ctrl+Q"));
        beenden.setOnAction(event -> Platform.exit());

        // Menüitem zum menü datei hinzufügen
        Menu datei = new Menu("Datei");
        datei.getItems().add(beenden);

        // Für diese kurze Information reicht ein einfacher Alert -> weiteres Menüitem
        MenuItem ueber = new MenuItem("Über");
        ueber.setOnAction(event -> {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.initOwner(stage);
            info.setTitle("Über");
            info.setHeaderText("Kontoverwaltung");
            info.setContentText("Verwaltung von Giro-, Spar- und Kreditkonten mit JavaFX.\n"
                    + "Die Konten werden beim Beenden nicht gespeichert.");
            info.showAndWait();
        });

        Menu hilfe = new Menu("Hilfe");
        hilfe.getItems().add(ueber);

        MenuBar menueleiste = new MenuBar(datei, hilfe);

        // BorderPane zeigt die Menüleiste oben und das jeweilige Menü in der Mitte
        BorderPane layout = new BorderPane();
        layout.setTop(menueleiste);
        layout.setCenter(inhalt);
        Scene scene = new Scene(layout, 600, 300);

        // Die CSS-Datei aus resources für beide Menüs laden
        scene.getStylesheets().add(App.class.getResource("/style.css").toExternalForm());
        stage.setScene(scene);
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
