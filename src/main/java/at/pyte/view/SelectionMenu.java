package at.pyte.view;

import at.pyte.domain.models.Konto;
import javafx.beans.binding.Bindings;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class SelectionMenu extends HBox {

    public SelectionMenu(App app, ObservableList<Konto> konten) {
        // HBox ordnet die beiden Bereiche nebeneinander an: Buttons links, Konten
        // rechts.
        setSpacing(20);
        setPadding(new Insets(20));

        // Buttons erstellen und in einer VBox untereinander anordnen
        Button kontoAnlegen = new Button("Konto anlegen");
        Button kontoauszuege = new Button("Kontoauszüge aller Konten anzeigen");
        Button kontoauswaehlen = new Button("Konto auswählen");

        // App öffnet den Eingabedialog
        kontoAnlegen.setOnAction(event -> {
            app.showKontoAnlegenDialog();
        });

        VBox buttons = new VBox(10);
        buttons.getChildren().addAll(kontoAnlegen, kontoauszuege, kontoauswaehlen);

        // Aufgelöste Konten bleiben gespeichert, werden hier aber ausgeblendet
        ObservableList<Konto> aktiveKonten = konten.filtered(konto -> !konto.isAufgeloest());
        ListView<Konto> kontenListe = new ListView<>(aktiveKonten);
        kontenListe.setPlaceholder(new Label("Keine aktiven Konten vorhanden."));

        // Für jede sichtbare Zeile verwendet JavaFX eine Kontoeintrag instanz
        // (ViewModel)
        kontenListe.setCellFactory(liste -> new KontoEintrag());

        // Buttons automatisch aktivieren/deaktivieren.
        // Ohne markiertes Konto kann man nicht auf "Konto auswählen" klicken.
        kontoauswaehlen.disableProperty().bind(
                kontenListe.getSelectionModel().selectedItemProperty().isNull());

        // Ohne Konten gibt es auch keine Kontoauszüge
        kontoauszuege.disableProperty().bind(Bindings.isEmpty(aktiveKonten));

        // Beim Klick das markierte Konto an App übergeben.
        kontoauswaehlen.setOnAction(event -> {
            Konto ausgewaehltesKonto = kontenListe.getSelectionModel().getSelectedItem();
            app.showKontoMenu(ausgewaehltesKonto);
        });

        // Rechte Seite mit Überschrift und Liste zusammenbauen
        VBox kontenBereich = new VBox(10);
        kontenBereich.getChildren().addAll(new Label("Gespeicherte Konten"), kontenListe);

        // Die Liste darf den restlichen Platz im Fenster ausfüllen.
        VBox.setVgrow(kontenListe, Priority.ALWAYS);
        HBox.setHgrow(kontenBereich, Priority.ALWAYS);
        getChildren().addAll(buttons, kontenBereich);
    }

    // ViewModel
    private static class KontoEintrag extends ListCell<Konto> {

        @Override
        protected void updateItem(Konto konto, boolean leer) {
            super.updateItem(konto, leer);

            // Alte texte löschen -> javaFX verwendet selbe Zeilen wieder (keine dupes /
            // glitches)
            if (leer || konto == null) {
                setText(null);
                return;
            }

            setText(konto.getKontoinhaber() + " - " + konto.getKontonummer()
                    + "\n" + konto.getKontoart());
        }
    }
}
