package at.pyte.domain.models;

import java.math.BigDecimal;
import java.util.Locale;
import java.math.RoundingMode;

import at.pyte.domain.enums.Kontoart;
import at.pyte.exceptions.KontoException;

abstract class Konto {
    private String kontoinhaber;
    private String bankleitzahl;
    private final String kontonummer;
    private BigDecimal kontostand;
    private BigDecimal ueberziehungsrahmen;
    private BigDecimal kontofuehrungsgebuehr;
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
        this.kontostand = kontostand;
        this.ueberziehungsrahmen = this.geldbetrag(ueberziehungsrahmen);
        this.kontofuehrungsgebuehr = this.geldbetrag(kontofuehrungsgebuehr); // 10 Euro im Monat
        this.aufgeloest = false;
    }

    public String getKontoinhaber() {
        return kontoinhaber;
    }

    public void setKontoinhaber(String kontoinhaber) {
        pruefeNichtAufgeloest();
        this.kontoinhaber = kontoinhaber;
    }

    public String getBankleitzahl() {
        return bankleitzahl;
    }

    public void setBankleitzahl(String bankleitzahl) {
        pruefeNichtAufgeloest();
        this.bankleitzahl = bankleitzahl;
    }

    public String getKontonummer() {
        return kontonummer;
    }

    public BigDecimal getKontostand() {
        return kontostand;
    }

    public void setKontostand(BigDecimal kontostand) {
        pruefeNichtAufgeloest();
        this.kontostand = kontostand;
    }

    public BigDecimal getUeberziehungsrahmen() {
        return ueberziehungsrahmen;
    }

    public void setUeberziehungsrahmen(BigDecimal ueberziehungsrahmen) {
        pruefeNichtAufgeloest();
        this.ueberziehungsrahmen = ueberziehungsrahmen;
    }

    public BigDecimal getKontofuehrungsgebuehr() {
        return kontofuehrungsgebuehr;
    }

    public void setKontofuehrungsgebuehr(BigDecimal kontofuehrungsgebuehr) {
        pruefeNichtAufgeloest();
        this.kontofuehrungsgebuehr = kontofuehrungsgebuehr;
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
        // Darf nicht kleiner 1 sein
        // was macht compareto? 0 = gleich, 1 = größer, -1 = kleiner
        if (betrag.compareTo(BigDecimal.ONE) < 0) {
            throw new IllegalArgumentException("Betrag darf nicht kleiner als 1 sein!");
        }

        this.kontostand = this.kontostand.add(betrag);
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
                                                         // Exception geworfen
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
        if (aufgeloest) {
            System.out.println("Konto ist bereits aufgelöst.");
            return;
        }
        if (this.kontostand.compareTo(BigDecimal.ZERO) != 0) {
            System.out.println("Auflösen nicht möglich, Kontostand muss erst beglichen werden!");
            return;
        }
        this.aufgeloest = true;
        System.out.println("Konto wurde aufgelöst.");
    }

    public abstract Kontoart getKontoart();
}
