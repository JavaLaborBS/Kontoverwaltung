package at.pyte.view.dialogs;

import java.math.BigDecimal;

import at.pyte.domain.enums.Kontoart;
import at.pyte.domain.models.Girokonto;
import at.pyte.domain.models.Konto;
import at.pyte.domain.models.Kreditkonto;
import at.pyte.domain.models.Sparkonto;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

// Der Dialog liefert beim Speichern ein Konto zurück.
// Er kennt die Kontenliste nicht und fügt selbst kein Konto hinzu.
public class KontoAnlegenDialog extends Dialog<Konto> {

    public KontoAnlegenDialog() {
        setTitle("Konto anlegen");
        setHeaderText("Neues Konto anlegen (Startguthaben und Kreditrahmen: 0 €)");

        // Eingabefelder und Fehlermeldung erstellen (Fehlermeldung anfangs leer
        // natürlich)
        TextField inhaber = new TextField();
        TextField bankleitzahl = new TextField();
        TextField kontonummer = new TextField();

        // Dropdown mit allen Kontoarten -> giro ist default
        ComboBox<Kontoart> kontoart = new ComboBox<>();
        kontoart.getItems().addAll(Kontoart.values());
        kontoart.setValue(Kontoart.GIRO);

        Label fehlermeldung = new Label();
        fehlermeldung.setWrapText(true);

        VBox formular = new VBox(10);
        formular.setPadding(new Insets(10));
        formular.getChildren().addAll(
                new Label("Kontoart"), kontoart,
                new Label("Kontoinhaber"), inhaber,
                new Label("Bankleitzahl"), bankleitzahl,
                new Label("Kontonummer"), kontonummer,
                fehlermeldung);
        getDialogPane().setContent(formular);

        // Dialog Button -> was ist buttonbar.buttondata.ok_done? -> Es ist ein Button,
        // der als "OK" gilt und den Dialog schließt, wenn er geklickt wird.
        ButtonType speichern = new ButtonType("Speichern", ButtonBar.ButtonData.OK_DONE);
        // addAll fügt die Buttons in der Reihenfolge hinzu, wie sie im Code stehen.
        // Cancel ist meist rechts
        getDialogPane().getButtonTypes().addAll(speichern, ButtonType.CANCEL);

        // Eingaben prüfen, bevor JavaFX den Dialog schließt
        Button speichernButton = (Button) getDialogPane().lookupButton(speichern);
        speichernButton.addEventFilter(ActionEvent.ACTION, event -> {
            if (inhaber.getText().trim().isEmpty()
                    || bankleitzahl.getText().trim().isEmpty()
                    || kontonummer.getText().trim().isEmpty()) {
                fehlermeldung.setText("Bitte alle Felder ausfüllen.");

                // Den Klick abfangen: Der Dialog bleibt zum Korrigieren geöffnet.
                event.consume();
            }
        });

        // Nur beim Speichern ein Konto zurückgeben
        setResultConverter(button -> {
            if (button == speichern) {
                String name = inhaber.getText().trim();
                String blz = bankleitzahl.getText().trim();
                String nummer = kontonummer.getText().trim();

                // Je nach Auswahl die passende Konto-Klasse instanziieren
                return switch (kontoart.getValue()) {
                    case GIRO -> new Girokonto(name, blz, nummer, BigDecimal.ZERO);
                    case SPAR -> new Sparkonto(name, blz, nummer, BigDecimal.ZERO);
                    case KREDIT -> new Kreditkonto(name, blz, nummer, BigDecimal.ZERO);
                };
            }

            // Abbrechen liefert null
            return null;
        });
    }
}
