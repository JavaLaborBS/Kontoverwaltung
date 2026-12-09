package at.pyte.view.dialogs;

import java.math.BigDecimal;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class BetragDialog extends Dialog<BigDecimal> {

    private BigDecimal betrag;

    public BetragDialog(String titel) {
        setTitle(titel);

        // Textfeld
        TextField eingabe = new TextField();
        eingabe.setPromptText("z B 10,50");
        Label fehlermeldung = new Label();
        fehlermeldung.setWrapText(true);

        // Vertikales allignment von label, textfeld und möglicher fehlermeldung
        VBox formular = new VBox(10);
        formular.setPadding(new Insets(10));
        formular.getChildren().addAll(new Label("Betrag in €"), eingabe, fehlermeldung);
        getDialogPane().setContent(formular);

        // Button fürs bestätigen
        ButtonType bestaetigen = new ButtonType("Bestätigen", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(bestaetigen, ButtonType.CANCEL);

        // Eingaben prüfen, bevor der Dialog geschlossen wird -> wir haben im backend
        // auch noch mal validierung
        Button bestaetigenButton = (Button) getDialogPane().lookupButton(bestaetigen);

        // Wenn bestätigen geklickt wird, prüfen wir die Eingabe
        bestaetigenButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                String text = eingabe.getText().trim().replace(',', '.');
                betrag = new BigDecimal(text);

                if (betrag.compareTo(BigDecimal.ZERO) <= 0) {
                    fehlermeldung.setText("Bitte einen Betrag größer als 0 eingeben");
                    event.consume();
                }
            } catch (NumberFormatException fehler) {
                fehlermeldung.setText("Bitte eine gültige Zahl eingeben");
                event.consume();
            }
        });

        // Nur beim Bestätigen den geprüften Betrag zurückgeben
        setResultConverter(button -> {
            if (button == bestaetigen) {
                return betrag;
            }
            return null;
        });

        // Nach dem Öffnen kann direkt getippt werden
        setOnShown(event -> {
            Platform.runLater(() -> eingabe.requestFocus());
        });
    }
}
