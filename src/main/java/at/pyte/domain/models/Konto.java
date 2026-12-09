package at.pyte.domain.models;

import java.math.BigDecimal;
import java.util.Locale;
import java.math.RoundingMode;

import at.pyte.domain.enums.Kontoart;
import at.pyte.exceptions.KontoException;

public abstract class Konto {
    private final String kontoinhaber;
    private final String bankleitzahl;
    private final String kontonummer;
    private BigDecimal kontostand;
    private final BigDecimal ueberziehungsrahmen;
    private final BigDecimal kontofuehrungsgebuehr;
    private boolean aufgeloest;

    protected Konto(String kontoinhaber, String bankleitzahl, String kontonummer, BigDecimal kontostand,
            BigDecimal ueberziehungsrahmen, BigDecimal kontofuehrungsgebuehr) {

        if (kontoinhaber == null || kontoinhaber.isEmpty()) {
            throw new IllegalArgumentException("Kontoinhaber darf nicht leer sein.");
        }
        if (bankleitzahl == null || bankleitzahl.isEmpty()) {
            throw new IllegalArgumentException("Bankleitzahl darf nicht leer sein.");
        }
        if (kontonummer == null || kontonummer.isEmpty()) {
            throw new IllegalArgumentException("Kontonummer darf nicht leer sein.");
        }

        this.kontoinhaber = kontoinhaber;
        this.bankleitzahl = bankleitzahl;
        this.kontonummer = kontonummer;
        this.kontostand = geldbetrag(kontostand);
        this.ueberziehungsrahmen = geldbetrag(ueberziehungsrahmen);
        this.kontofuehrungsgebuehr = geldbetrag(kontofuehrungsgebuehr); // 10 Euro im Monat
        this.aufgeloest = false;
    }

    public boolean isAufgeloest() {
        return aufgeloest;
    }

    public String getKontoinhaber() {
        return kontoinhaber;
    }

    public String getBankleitzahl() {
        return bankleitzahl;
    }

    public String getKontonummer() {
        return kontonummer;
    }

    public BigDecimal getKontostand() {
        return kontostand;
    }

    public void setKontostand(BigDecimal kontostand) {
        pruefeNichtAufgeloest();
        this.kontostand = geldbetrag(kontostand);
    }

    public BigDecimal getUeberziehungsrahmen() {
        return ueberziehungsrahmen;
    }

    public BigDecimal getKontofuehrungsgebuehr() {
        return kontofuehrungsgebuehr;
    }

    // Methoden

    // Prüft, ob der Betrag positiv ist und gibt ihn zurück
    protected static BigDecimal positiverBetrag(BigDecimal betrag) {
        BigDecimal geld = geldbetrag(betrag);
        if (geld.compareTo(BigDecimal.ZERO) <= 0) { // Wenn geld kleiner 0
            throw new IllegalArgumentException("Der Betrag muss größer als 0 sein.");
        }
        return geld;
    }

    // Wandelt den Betrag in einen BigDecimal um und prüft, ob er höchstens zwei
    // Nachkommastellen hat
    protected static BigDecimal geldbetrag(BigDecimal betrag) {
        if (betrag == null) {
            throw new IllegalArgumentException("Ein Betrag ist erforderlich.");
        }
        try {
            return betrag.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Beträge dürfen höchstens zwei Nachkommastellen haben.", e);
        }
    }

    protected void pruefeNichtAufgeloest() {
        if (aufgeloest) {
            throw new KontoException("Das Konto ist bereits aufgelöst.");
        }
    }

    public void einzahlen(BigDecimal betrag) {
        pruefeNichtAufgeloest();
        BigDecimal geld = positiverBetrag(betrag);
        this.kontostand = this.kontostand.add(geld);
    }

    public void einzahlen(String betrag) {
        pruefeNichtAufgeloest();
        BigDecimal decimalBetrag = new BigDecimal(betrag);
        einzahlen(decimalBetrag);
    }

    public abstract void abheben(BigDecimal betrag);

    // Prüft, ob abheben mit übergebenem Rahmen möglich ist, und zieht den Betrag
    // ab, wenn möglich, wirft sonst exception
    protected final void abhebenBis(BigDecimal betrag, BigDecimal rahmen) {
        BigDecimal geld = positiverBetrag(betrag);
        pruefeNichtAufgeloest();
        BigDecimal neuerStand = kontostand.subtract(geld);
        if (neuerStand.compareTo(rahmen.negate()) < 0) { // .negate gibt den negativen Wert zurück, also -rahmen, also
                                                         // wenn neuerStand kleiner als -rahmen ist, dann wird die
                                                         // Exception geworfen. Wir müssen auch nix vom Rahmen
                                                         // subtrahieren weil
                                                         // dieser ja hier schon als negativwert genommen wird
            throw new KontoException("Abheben nicht möglich: Guthaben bzw. Rahmen reicht nicht aus.");
        }
        kontostand = neuerStand;
    }

    public String kontoauszug() {
        pruefeNichtAufgeloest();
        return "Kontoauszug\n"
                + "--------------------------------------------\n"
                + String.format("Kontoinhaber:   %s%n", kontoinhaber) // %s%n = String + new line
                + String.format("BLZ:            %s%n", bankleitzahl)
                + String.format("Kontonummer:    %s%n", kontonummer)
                + String.format("Kontoart:       %s%n", getClass().getSimpleName())
                + "--------------------------------------------\n"
                + String.format(Locale.GERMANY, "Kontostand:     %,.2f €%n", kontostand) // Was macht diese Zeile? %,.2f
                                                                                         // = 2 Nachkommastellen, , =
                                                                                         // Tausendertrennzeichen, € =
                                                                                         // Eurozeichen, %n = new line
                + String.format(Locale.GERMANY, "Überziehungsrahmen: %,.2f €%n", ueberziehungsrahmen)
                + String.format(Locale.GERMANY, "Kontoführungsgebühr: %,.2f €%n", kontofuehrungsgebuehr)
                + "============================================";
    }

    public void aufloesen() {
        pruefeNichtAufgeloest();
        if (this.kontostand.compareTo(BigDecimal.ZERO) != 0) {
            throw new KontoException("Auflösen nicht möglich, Kontostand muss erst beglichen werden!");
        }
        this.aufgeloest = true;
    }

    public void ueberweisen(Konto zielKonto, BigDecimal betrag) {
        // Alle Eingaben und das Ziel prüfen, bevor Geld abgebucht wird
        pruefeNichtAufgeloest();
        BigDecimal geld = positiverBetrag(betrag);
        if (zielKonto == null) {
            throw new KontoException("Bitte ein Zielkonto auswählen.");
        }
        if (zielKonto == this) {
            throw new KontoException("Das Zielkonto darf nicht das eigene Konto sein.");
        }
        zielKonto.pruefeNichtAufgeloest();

        // Abheben prüft den verfügbaren Rahmen vor der Änderung des Kontostands
        this.abheben(geld);
        zielKonto.einzahlen(geld);
    }

    public abstract Kontoart getKontoart();

    public abstract void printKonto();
}
