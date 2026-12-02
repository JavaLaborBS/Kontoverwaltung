package at.pyte.domain.models;

import java.math.BigDecimal;
import at.pyte.domain.enums.*;

public class Girokonto extends Konto {

    public Girokonto(String kontoinhaber, String bankleitzahl, String kontonummer, BigDecimal kontostand) {
        super(kontoinhaber, bankleitzahl, kontonummer, kontostand, BigDecimal.valueOf(500), BigDecimal.valueOf(10));
    }

    @Override
    public void abheben(BigDecimal betrag) {
        super.abhebenBis(betrag, getUeberziehungsrahmen());
    }

    @Override
    public Kontoart getKontoart() {
        return Kontoart.GIRO;
    }

    @Override
    public void printKonto() {
        System.out.printf(java.util.Locale.GERMANY, "%s | Nr.: %s | Kontostand: %,.2f €%n",
                getKontoinhaber(), getKontonummer(), getKontostand());
    }
}
