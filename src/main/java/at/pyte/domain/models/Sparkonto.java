package at.pyte.domain.models;

import java.math.BigDecimal;
import java.math.RoundingMode;

import at.pyte.domain.enums.Kontoart;

public class Sparkonto extends Konto {

    public Sparkonto(String kontoinhaber, String bankleitzahl, String kontonummer, BigDecimal kontostand) {
        super(kontoinhaber, bankleitzahl, kontonummer, kontostand, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public void zinsenGutschreiben(BigDecimal zinssatz) {
        pruefeNichtAufgeloest();
        if (zinssatz.compareTo(BigDecimal.ZERO) != 1) // größer 0
            throw new IllegalArgumentException("Zinssatz muss größer als 0 sein.");

        // Zinsen = Kontostand * Zinssatz / 100
        // movePointLeft(2) verschiebt das Komma um 2 Stellen nach links, um den
        // Prozentsatz zu berücksichtigen -> also dividiert durch 100
        // setScale(2, RoundingMode.HALF_UP) rundet auf 2 Nachkommastellen,
        // roundingmode.HALF_UP rundet auf die nächste Zahl, wenn die nächste Zahl
        // größer oder gleich 5 ist
        BigDecimal zinsen = getKontostand().multiply(zinssatz)
                .movePointLeft(2).setScale(2, RoundingMode.HALF_UP);
        if (zinsen.compareTo(BigDecimal.ZERO) == 1) { // größer 0
            einzahlen(zinsen);
        }
    }

    @Override
    public void abheben(BigDecimal betrag) {
        abhebenBis(betrag, getUeberziehungsrahmen());
    }

    @Override
    public Kontoart getKontoart() {
        return Kontoart.SPAR;
    }

    @Override
    public void printKonto() {
        System.out.printf(java.util.Locale.GERMANY, "%s | Nr.: %s | Kontostand: %,.2f €%n",
                getKontoinhaber(), getKontonummer(), getKontostand());
    }

}
