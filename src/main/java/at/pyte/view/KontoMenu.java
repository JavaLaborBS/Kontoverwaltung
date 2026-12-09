package at.pyte.view;

import java.util.List;

import at.pyte.domain.models.Konto;
import at.pyte.exceptions.KontoException;
import at.pyte.view.dialogs.BetragDialog;
import at.pyte.view.dialogs.UeberweisenDialog;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class KontoMenu extends VBox {

    private final Konto konto;
    private final TextArea verlauf = new TextArea();

    public KontoMenu(App app, Konto selectedKonto, List<Konto> konten) {
        this.konto = selectedKonto;

        setSpacing(20);
        setPadding(new Insets(20));

        Label ueberschrift = new Label("Konto " + konto.getKontonummer());
        Label inhaber = new Label("Kontoinhaber: " + konto.getKontoinhaber());
        Label kontoart = new Label("Kontoart: " + konto.getKontoart());
        Label status = new Label();
        status.setWrapText(true);
        VBox kontodaten = new VBox(5, ueberschrift, inhaber, kontoart, status);

        // Links: Buttons untereinander
        Button einzahlen = new Button("Einzahlen");
        Button abheben = new Button("Abheben");
        Button ueberweisen = new Button("Überweisen");
        Button kontoauszug = new Button("Kontoauszug");
        Button aufloesen = new Button("Konto auflösen");
        Button zurueck = new Button("Zurück zum Hauptmenü");

        VBox buttons = new VBox(10);
        // Die linke Spalte darf nicht schmaler als ihre Button-Texte werden
        buttons.setMinWidth(VBox.USE_PREF_SIZE);
        buttons.getChildren().addAll(
                einzahlen, abheben, ueberweisen, kontoauszug, aufloesen, zurueck);

        // Rechts: Ausgaben der Aktionen als fortlaufender Text
        // Der Benutzer darf den Verlauf lesen, aber nicht selbst verändern
        verlauf.setEditable(false);
        verlauf.setWrapText(true);
        verlauf.setPromptText("Hier erscheinen später deine Aktionen.");

        VBox verlaufBereich = new VBox(10);
        verlaufBereich.getChildren().addAll(new Label("Verlauf"), verlauf);

        // Buttons und Verlauf nebeneinander anordnen
        HBox inhalt = new HBox(20, buttons, verlaufBereich);

        // Der Verlauf bekommt den restlichen Platz beim Vergrößern des Fensters
        HBox.setHgrow(verlaufBereich, Priority.ALWAYS);
        VBox.setVgrow(verlauf, Priority.ALWAYS);
        VBox.setVgrow(inhalt, Priority.ALWAYS);

        getChildren().addAll(kontodaten, inhalt);

        // BUTTON-LOGIK

        einzahlen.setOnAction(event -> {
            BetragDialog dialog = new BetragDialog("Einzahlen");
            dialog.initOwner(getScene().getWindow());

            // Bei Abbrechen wird dieser Teil nicht ausgeführt
            dialog.showAndWait().ifPresent(betrag -> {
                try {
                    // Die fachlichen Regeln prüft das Konto
                    konto.einzahlen(betrag);
                    verlauf.appendText("Eingezahlt: " + betrag.toPlainString() + " €\n");
                } catch (IllegalArgumentException | KontoException fehler) {
                    Alert meldung = new Alert(Alert.AlertType.ERROR);
                    meldung.initOwner(getScene().getWindow());
                    meldung.setHeaderText("Einzahlen nicht möglich");
                    meldung.setContentText(fehler.getMessage());
                    meldung.showAndWait();
                }
            });
        });

        abheben.setOnAction(event -> {
            BetragDialog dialog = new BetragDialog("Abheben");
            dialog.initOwner(getScene().getWindow());

            dialog.showAndWait().ifPresent(betrag -> {
                try {
                    konto.abheben(betrag);
                    verlauf.appendText("Abgehoben: " + betrag.toPlainString() + " €\n");
                } catch (IllegalArgumentException | KontoException fehler) { // | -> mehrere Exceptions abfangen
                    Alert meldung = new Alert(Alert.AlertType.ERROR);
                    meldung.initOwner(getScene().getWindow());
                    meldung.setHeaderText("Abheben nicht möglich");
                    meldung.setContentText(fehler.getMessage());
                    meldung.showAndWait();
                }

            });

        });

        ueberweisen.setOnAction(event -> {
            UeberweisenDialog dialog = new UeberweisenDialog(konto, konten);
            dialog.initOwner(getScene().getWindow());

            dialog.showAndWait().ifPresent(betrag -> {
                try {
                    Konto zielkonto = dialog.getZielkonto();
                    selectedKonto.ueberweisen(zielkonto, betrag);
                    verlauf.appendText(
                            "Überwiesen: " + betrag.toPlainString() + " € | An: "
                                    + zielkonto.getKontoinhaber() + "\n");
                } catch (IllegalArgumentException | KontoException fehler) {
                    Alert meldung = new Alert(Alert.AlertType.ERROR);
                    meldung.initOwner(getScene().getWindow());
                    meldung.setHeaderText("Überweisen nicht möglich");
                    meldung.setContentText(fehler.getMessage());
                    meldung.showAndWait();
                }

            });
        });

        kontoauszug.setOnAction(event -> {
            verlauf.appendText(selectedKonto.kontoauszug() + "\n");
        });

        // Die Pause blockiert die Oberfläche nicht -> wird gebraucht für Konto auflösen
        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(event -> app.showSelectionMenu());

        aufloesen.setOnAction(event -> {
            Alert bestaetigung = new Alert(Alert.AlertType.CONFIRMATION);
            bestaetigung.initOwner(getScene().getWindow());
            bestaetigung.setTitle("Konto auflösen");
            bestaetigung.setHeaderText("Konto " + konto.getKontonummer() + " wirklich auflösen?");
            bestaetigung.setContentText("Das Konto kann danach nicht mehr verwendet werden.");

            // Bei Abbrechen oder Schließen des Dialogs bleibt alles unverändert
            if (bestaetigung.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                return;
            }

            try {
                // Das Model prüft, ob der Kontostand 0 € beträgt
                konto.aufloesen();
                verlauf.appendText("Konto wurde aufgelöst\n");
                status.setText("Konto wurde aufgelöst – zurück zum Hauptmenü in 2 Sekunden");
                status.setTextFill(Color.GREEN);

                // Weitere Aktionen auf diesem Konto verhindern
                einzahlen.setDisable(true);
                abheben.setDisable(true);
                ueberweisen.setDisable(true);
                kontoauszug.setDisable(true);
                aufloesen.setDisable(true);

                pause.playFromStart();
            } catch (KontoException fehler) {
                Alert meldung = new Alert(Alert.AlertType.ERROR);
                meldung.initOwner(getScene().getWindow());
                meldung.setHeaderText("Auflösen nicht möglich");
                meldung.setContentText(fehler.getMessage());
                meldung.showAndWait();
            }
        });

        zurueck.setOnAction(event -> {
            // Bei manueller Rückkehr den automatischen Wechsel abbrechen
            pause.stop();
            app.showSelectionMenu();
        });

    }

}
