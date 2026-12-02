package at.pyte.domain.models;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import at.pyte.exceptions.KontoException;

import static org.junit.jupiter.api.Assertions.*;

class KontoTest {

    @Test
    void abhebenUeberDemUeberziehungsrahmenSchlaegtFehl() {
        Girokonto konto = new Girokonto("Anna", "10000", "1001", new BigDecimal("100.00"));

        assertThrows(KontoException.class, () -> konto.abheben(new BigDecimal("600.01")));
        assertEquals(0, new BigDecimal("100.00").compareTo(konto.getKontostand()));
    }

    @Test
    void sparkontoWirdNichtNegativ() {
        Sparkonto konto = new Sparkonto("Anna", "10000", "1002", new BigDecimal("100.00"));

        assertThrows(KontoException.class, () -> konto.abheben(new BigDecimal("100.01")));
        assertEquals(0, new BigDecimal("100.00").compareTo(konto.getKontostand()));
    }

    @Test
    void fehlgeschlageneUeberweisungVeraendertKeinenKontostand() {
        Girokonto quelle = new Girokonto("Anna", "10000", "1001", new BigDecimal("100.00"));
        Sparkonto ziel = new Sparkonto("Ben", "10000", "2001", new BigDecimal("50.00"));

        quelle.ueberweisen(ziel, new BigDecimal("600.01"));

        assertEquals(0, new BigDecimal("100.00").compareTo(quelle.getKontostand()));
        assertEquals(0, new BigDecimal("50.00").compareTo(ziel.getKontostand()));
    }

    @Test
    void aufloesenBeiKontostandUngleichNullSchlaegtFehl() {
        Girokonto konto = new Girokonto("Anna", "10000", "1001", new BigDecimal("100.00"));

        konto.aufloesen();

        assertEquals(0, new BigDecimal("100.00").compareTo(konto.getKontostand()));
        assertDoesNotThrow(konto::kontoauszug);
    }
}
