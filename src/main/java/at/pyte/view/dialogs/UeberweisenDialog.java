package at.pyte.view.dialogs;

import java.math.BigDecimal;
import java.util.List;

import at.pyte.domain.models.Konto;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

// Der Dialog liefert den Betrag zurück und stellt das ausgewählte Zielkonto bereit
public class UeberweisenDialog extends Dialog<BigDecimal> {

    private final ComboBox<Konto> zielkonto = new ComboBox<>();
    private BigDecimal betrag;

    public UeberweisenDialog(Konto eigenesKonto, List<Konto> konten) {
        setTitle("Überweisen");

        // Nur andere aktive Konten als mögliche Empfänger
        for (Konto konto : konten) {
            if (konto != eigenesKonto && !konto.isAufgeloest()) {
                zielkonto.getItems().add(konto);
            }
        }

        // Kontoinhaber und Kontonummer statt der Java-Objektadresse anzeigen
        zielkonto.setCellFactory(liste -> new KontoEintrag());
        zielkonto.setButtonCell(new KontoEintrag());
        zielkonto.setPromptText("Zielkonto auswählen");
        zielkonto.setMaxWidth(Double.MAX_VALUE);

        TextField eingabe = new TextField();
        eingabe.setPromptText("z B 10,50");
        Label fehlermeldung = new Label();
        fehlermeldung.setWrapText(true);

        if (zielkonto.getItems().isEmpty()) {
            fehlermeldung.setText("Es ist noch kein anderes Konto vorhanden");
        }

        VBox formular = new VBox(10);
        formular.setPadding(new Insets(10));
        formular.getChildren().addAll(
                new Label("Zielkonto"), zielkonto,
                new Label("Betrag in €"), eingabe,
                fehlermeldung);
        getDialogPane().setContent(formular);

        ButtonType bestaetigen = new ButtonType("Bestätigen", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(bestaetigen, ButtonType.CANCEL);

        // Bei fehlenden oder ungültigen Eingaben bleibt der Dialog geöffnet
        Button bestaetigenButton = (Button) getDialogPane().lookupButton(bestaetigen);
        bestaetigenButton.addEventFilter(ActionEvent.ACTION, event -> {
            if (zielkonto.getValue() == null) {
                fehlermeldung.setText("Bitte ein Zielkonto auswählen");
                event.consume();
                return;
            }

            try {
                betrag = new BigDecimal(eingabe.getText().trim().replace(',', '.'));
                if (betrag.compareTo(BigDecimal.ZERO) <= 0) {
                    fehlermeldung.setText("Bitte einen Betrag größer als 0 eingeben");
                    event.consume();
                }
            } catch (NumberFormatException fehler) {
                fehlermeldung.setText("Bitte eine gültige Zahl eingeben");
                event.consume();
            }
        });

        // Abbrechen liefert kein Ergebnis
        setResultConverter(button -> {
            if (button == bestaetigen) {
                return betrag;
            }
            return null;
        });

        setOnShown(event -> {
            Platform.runLater(() -> eingabe.requestFocus());
        });
    }

    public Konto getZielkonto() {
        return zielkonto.getValue();
    }

    // Viewmodel
    private static class KontoEintrag extends ListCell<Konto> {

        @Override
        protected void updateItem(Konto konto, boolean leer) {
            super.updateItem(konto, leer);

            if (leer || konto == null) {
                setText(null);
                return;
            }

            setText(konto.getKontoinhaber() + " - " + konto.getKontonummer());
        }
    }
}
