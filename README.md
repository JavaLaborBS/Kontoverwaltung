# Lab 04: Kontoverwaltung mit grafischer Oberfläche

| | |
|---|---|
| Name | Auer Alexander |
| Klasse | 2aAPC |
| Datum | 09.12.2026 |

## 1. Ziel

JavaFX-Anwendung zum Anlegen und Bedienen von Giro-, Spar- und Kreditkonten. Die Konten werden nicht dauerhaft gespeichert.

Start mit Java 21: `mvn javafx:run` · Tests: `mvn test`

## 2. Aufbau

| Klasse | Aufgabe |
|---|---|
| `Launcher` / `App` | Start, Kontenliste, Navigation und Menüleiste |
| `SelectionMenu` | Kontenübersicht und Kontoauswahl |
| `KontoMenu` | Kontoaktionen und Verlauf |
| Dialogklassen | Eingaben für Kontoerstellung, Betrag und Überweisung |
| `Konto` und Unterklassen | Kontodaten, Berechnungen und Geschäftsregeln |

## 3. Oberfläche

`HBox` und `VBox` ordnen die Inhalte an, `BorderPane` ergänzt die Menüleiste. Dialoge verwenden `TextField` und `ComboBox`, der Verlauf eine nicht editierbare `TextArea`.

![Kontenübersicht](media/out1.png)

![Kontomenü mit Verlauf](media/out2.png)

## 4. Ablauf: Überweisung

Zielkonto und Betrag im Dialog auswählen und bestätigen. Erfolg erscheint im Verlauf, Fehler als Dialog ohne Änderung der Kontostände. Eigene und aufgelöste Konten sind als Ziel ausgeschlossen.

## 5. Fehlerbehandlung

| Eingabe | Reaktion der Anwendung |
|---|---|
| Leeres Feld | Hinweis im Eingabedialog, Dialog bleibt offen |
| Text statt Zahl | Hinweis im Betragsdialog, keine Buchung |
| Abheben über dem Rahmen | Fehlerdialog, Kontostand bleibt unverändert |
| Betrag mit Bruchteilen von Cent | Model lehnt die Buchung ab |
| Auflösen mit Kontostand ungleich 0 € | Fehlerdialog, Konto bleibt aktiv |

## 6. Reflexion

1. **Trennung:** Geschäftsregeln bleiben im Model, unabhängig von der Oberfläche.
2. **Tests:** Model-Tests bleiben für die GUI nutzbar; Exception-Erwartungen wurden angepasst und Fehlerfälle ergänzt.
3. **Fehlerbehandlung:** Eingabeprüfung und abgefangene Exceptions verhindern Abstürze.

## 7. Probleme und Lösungen

| Problem | Lösung |
|---|---|
| Ungültige Beträge | `BigDecimal` und Prüfung im Model |
| Fehler bei Überweisungen | Ziel und Betrag vor dem Abbuchen prüfen, Exceptions an die GUI weitergeben |
| Konto auflösen | Bestätigung, Prüfung auf 0 € und Rückkehr mit `PauseTransition` |

## 8. Quellen und Hilfsmittel1

Aufgabenblatt, JavaFX-Übersicht und eigene Konsolenanwendung aus Lab 02. OpenCode (KI) für GUI, Fehlerbehebung, Tests und README.
