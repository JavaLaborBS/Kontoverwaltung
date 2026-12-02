package at.pyte.domain.models;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Random;
import java.util.random.RandomGenerator;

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

    public Konto(String kontoinhaber, String bankleitzahl, String kontonummer, BigDecimal kontostand) {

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
        this.ueberziehungsrahmen = BigDecimal.valueOf(500);
        this.kontofuehrungsgebuehr = BigDecimal.TEN; // 10 Euro im Monat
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

    private void pruefeNichtAufgeloest() {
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

    public void abheben(BigDecimal betrag) {
        pruefeNichtAufgeloest();
        if (betrag.compareTo(BigDecimal.ONE) < 0) {
            throw new IllegalArgumentException("Betrag darf nicht kleiner als 1 sein!");
        }
        if (betrag.compareTo(kontostand) > -1) {
            throw new KontoException("Kontostand reicht nicht aus, um den Betrag abzuheben!");
        }

        this.kontostand = this.kontostand.subtract(betrag);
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
