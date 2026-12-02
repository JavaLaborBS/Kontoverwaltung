# Lab 02: Kontoverwaltung (Konsole)

| | |
|---|---|
| Name | Auer Alexander |
| Klasse |2aAPC |
| Datum | 02.12.2026|

## 1. Ziel

Das Programm verwaltet Giro-, Spar- und Kreditkonten über die Konsole. Man kann Konten anlegen, Geld einzahlen, abheben und überweisen.

## 2. Planung

`Konto` speichert gemeinsame Kontodaten und bietet Grundfunktionen. `Girokonto`, `Sparkonto` und `Kreditkonto` setzen die Regeln ihrer Kontoart um. `App` und die States steuern das Konsolenmenü.

```mermaid
classDiagram
    class Konto {
        <<abstract>>
        -String kontoinhaber
        -String bankleitzahl
        -String kontonummer
        -BigDecimal kontostand
        -BigDecimal ueberziehungsrahmen
        -BigDecimal kontofuehrungsgebuehr
        -boolean aufgeloest
        +einzahlen(BigDecimal betrag)
        +einzahlen(String betrag)
        +abheben(BigDecimal betrag)*
        +kontoauszug() String
        +aufloesen()
        +ueberweisen(Konto ziel, BigDecimal betrag)
        +getKontoart() Kontoart*
        +printKonto()*
    }
    class Girokonto {
        +abheben(BigDecimal betrag)
        +getKontoart() Kontoart
        +printKonto()
    }
    class Sparkonto {
        +abheben(BigDecimal betrag)
        +zinsenGutschreiben(BigDecimal zinssatz)
        +getKontoart() Kontoart
        +printKonto()
    }
    class Kreditkonto {
        +abheben(BigDecimal betrag)
        +getKontoart() Kontoart
        +printKonto()
    }
    class Kontoart {
        <<enumeration>>
        GIRO
        SPAR
        KREDIT
    }
    class App {
        -List~Konto~ konten
        +runApp()
    }
    class SelectionState {
        -List~Konto~ konten
        +loop() IState
    }
    class KontoState {
        -List~Konto~ konten
        -Konto selectedKonto
        +loop() IState
    }
    class IState {
        <<interface>>
        +loop() IState
    }
    Konto <|-- Girokonto
    Konto <|-- Sparkonto
    Konto <|-- Kreditkonto
    Konto --> Kontoart
    App o-- "0..*" Konto : verwaltet
    App --> SelectionState : startet
    SelectionState ..|> IState
    KontoState ..|> IState
    SelectionState --> KontoState : öffnet ausgewähltes Konto
    SelectionState --> "0..*" Konto : erstellt und wählt
    KontoState --> Konto : bearbeitet
    KontoState --> "0..*" Konto : Überweisungsziel
```

## 3. Regeln der Kontoarten

| Konto | Abheben | Einzahlen | Besonderheit |
|---|---|---|---|
| Girokonto | Bis 500 € Überziehung | Ab 1 € | 10 € Kontoführungsgebühr |
| Sparkonto | Nicht unter 0 € | Ab 1 € | Zinsen können gutgeschrieben werden |
| Kreditkonto | Bis zum Kreditrahmen | Ab 1 € | Startet mit 0 € Kontostand |

## 4. Umsetzung

- Überladen: `einzahlen(BigDecimal)` und `einzahlen(String)`.
- Überschreiben: Jede Kontoart implementiert `abheben()`.
- Die Konten werden in einer `List<Konto>` gespeichert.
- Bei einer Überweisung wird zuerst abgehoben und danach eingezahlt.

## 5. Beispielsitzung

![Konsolenausgabe – Teil 1](media/out1.png)

![Konsolenausgabe – Teil 2](media/out2.png)

## 6. Tests

| Test | Erwartung | Ergebnis |
|---|---|---|
| Abheben über dem Rahmen | Fehler, Stand bleibt gleich | Bestanden |
| Sparkonto negativ | Fehler, Stand bleibt gleich | Bestanden |
| Überweisung mit Fehler | Beide Stände bleiben gleich | Bestanden |
| Auflösen mit Kontostand ungleich 0 | Konto bleibt bestehen | Bestanden |

## 7. Reflexion

1. Statische Polymorphie: überladene `einzahlen`-Methoden. Dynamische Polymorphie: überschriebene Methoden der Kontoarten.
2. `Konto` ist abstrakt, weil nur konkrete Kontoarten angelegt werden sollen.
3. `BigDecimal` rechnet Geldbeträge genauer als `double`.

## 8. Probleme und Lösungen

| Problem | Lösung |
|---|---|
| Geldbeträge genau berechnen | `BigDecimal` verwenden |

## 9. Quellen und Hilfsmittel

Keine externen Quellen verwendet. KI für die Readme mermaid verwendet.
