package at.pyte.domain.models;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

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

        assertThrows(KontoException.class, () -> quelle.ueberweisen(ziel, new BigDecimal("600.01")));

        assertEquals(0, new BigDecimal("100.00").compareTo(quelle.getKontostand()));
        assertEquals(0, new BigDecimal("50.00").compareTo(ziel.getKontostand()));
    }

    @Test
    void aufloesenBeiKontostandUngleichNullSchlaegtFehl() {
        Girokonto konto = new Girokonto("Anna", "10000", "1001", new BigDecimal("100.00"));

        assertThrows(KontoException.class, konto::aufloesen);

        assertEquals(0, new BigDecimal("100.00").compareTo(konto.getKontostand()));
        assertFalse(konto.isAufgeloest());
        assertDoesNotThrow(konto::kontoauszug);
    }

    @Test
    void kontoMitNullstandKannAufgeloestWerden() {
        Girokonto konto = new Girokonto("Anna", "10000", "1001", BigDecimal.ZERO);

        konto.aufloesen();

        assertTrue(konto.isAufgeloest());
        assertThrows(KontoException.class, () -> konto.einzahlen(BigDecimal.TEN));
        assertThrows(KontoException.class, () -> konto.abheben(BigDecimal.ONE));
        assertThrows(KontoException.class, konto::kontoauszug);
        assertThrows(KontoException.class, konto::aufloesen);
    }

    @Test
    void kontoMitSchuldenKannNichtAufgeloestWerden() {
        Girokonto konto = new Girokonto("Anna", "10000", "1001", new BigDecimal("-10.00"));

        assertThrows(KontoException.class, konto::aufloesen);

        assertFalse(konto.isAufgeloest());
        assertEquals(0, new BigDecimal("-10.00").compareTo(konto.getKontostand()));
    }

    @Test
    void ueberweisungUnterEinemEuroIstMoeglich() {
        Girokonto quelle = new Girokonto("Anna", "10000", "1001", new BigDecimal("10.00"));
        Sparkonto ziel = new Sparkonto("Ben", "10000", "2001", BigDecimal.ZERO);

        quelle.ueberweisen(ziel, new BigDecimal("0.50"));

        assertEquals(new BigDecimal("9.50"), quelle.getKontostand());
        assertEquals(new BigDecimal("0.50"), ziel.getKontostand());
    }

    @Test
    void ueberweisungAufAufgeloestesKontoVeraendertKeinenKontostand() {
        Girokonto quelle = new Girokonto("Anna", "10000", "1001", new BigDecimal("10.00"));
        Sparkonto ziel = new Sparkonto("Ben", "10000", "2001", BigDecimal.ZERO);
        ziel.aufloesen();

        assertThrows(KontoException.class, () -> quelle.ueberweisen(ziel, BigDecimal.ONE));

        assertEquals(new BigDecimal("10.00"), quelle.getKontostand());
        assertEquals(new BigDecimal("0.00"), ziel.getKontostand());
    }

    @Test
    void ueberweisungOhneZielOderAufEigenesKontoSchlaegtFehl() {
        Girokonto konto = new Girokonto("Anna", "10000", "1001", new BigDecimal("10.00"));

        assertThrows(KontoException.class, () -> konto.ueberweisen(null, BigDecimal.ONE));
        assertThrows(KontoException.class, () -> konto.ueberweisen(konto, BigDecimal.ONE));

        assertEquals(new BigDecimal("10.00"), konto.getKontostand());
    }

    @ParameterizedTest
    @ValueSource(strings = { "0", "-1", "1.001" })
    void ungueltigeBetraegeVeraendernKeinenKontostand(String eingabe) {
        Girokonto quelle = new Girokonto("Anna", "10000", "1001", new BigDecimal("10.00"));
        Sparkonto ziel = new Sparkonto("Ben", "10000", "2001", BigDecimal.ZERO);
        BigDecimal betrag = new BigDecimal(eingabe);

        assertThrows(IllegalArgumentException.class, () -> quelle.einzahlen(betrag));
        assertThrows(IllegalArgumentException.class, () -> quelle.abheben(betrag));
        assertThrows(IllegalArgumentException.class, () -> quelle.ueberweisen(ziel, betrag));

        assertEquals(new BigDecimal("10.00"), quelle.getKontostand());
        assertEquals(new BigDecimal("0.00"), ziel.getKontostand());
    }

    @Test
    void nullBetragVeraendertKeinenKontostand() {
        Girokonto quelle = new Girokonto("Anna", "10000", "1001", new BigDecimal("10.00"));
        Sparkonto ziel = new Sparkonto("Ben", "10000", "2001", BigDecimal.ZERO);

        assertThrows(IllegalArgumentException.class, () -> quelle.einzahlen((BigDecimal) null));
        assertThrows(IllegalArgumentException.class, () -> quelle.ueberweisen(ziel, null));

        assertEquals(new BigDecimal("10.00"), quelle.getKontostand());
        assertEquals(new BigDecimal("0.00"), ziel.getKontostand());
    }

    @Test
    void kontostandMussEinGueltigerGeldbetragSein() {
        assertThrows(IllegalArgumentException.class,
                () -> new Girokonto("Anna", "10000", "1001", new BigDecimal("1.001")));

        Girokonto konto = new Girokonto("Anna", "10000", "1001", BigDecimal.ZERO);
        assertThrows(IllegalArgumentException.class, () -> konto.setKontostand(new BigDecimal("1.001")));
        assertThrows(IllegalArgumentException.class, () -> konto.setKontostand(null));

        assertEquals(new BigDecimal("0.00"), konto.getKontostand());
    }
}
