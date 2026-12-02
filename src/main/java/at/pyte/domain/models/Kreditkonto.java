package at.pyte.domain.models;

import java.math.BigDecimal;

import at.pyte.domain.enums.Kontoart;

public class Kreditkonto extends Konto {

    public Kreditkonto(String kontoinhaber, String bankleitzahl, String kontonummer, BigDecimal kreditRahmen) {
        super(kontoinhaber, bankleitzahl, kontonummer, BigDecimal.ZERO, kreditRahmen, BigDecimal.ZERO);
    }

    @Override
    public void abheben(BigDecimal betrag) {
        abhebenBis(betrag, getUeberziehungsrahmen());
    }

    @Override
    public Kontoart getKontoart() {
        return Kontoart.KREDIT;
    }
}
