package at.pyte.view.states;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;

import at.pyte.domain.enums.Kontoart;
import at.pyte.domain.models.Girokonto;
import at.pyte.domain.models.Konto;
import at.pyte.domain.models.Kreditkonto;
import at.pyte.domain.models.Sparkonto;
import at.pyte.helper.InputHelper;

public class SelectionState implements IState {

    private final HashMap<Integer, Runnable> actionMap = new HashMap<>();
    private IState returnState = null;

    private final List<Konto> konten;

    public SelectionState(List<Konto> konten) {
        this.konten = konten;

        actionMap.put(0, () -> {
            System.exit(0);
        });
        actionMap.put(1, () -> {
            kontoAnlegen();
        });
        actionMap.put(2, () -> {
            printKontenauszüge();
        });
        actionMap.put(3, () -> {
            selectKonto();
        });
    }

    public IState loop() {

        while (true) {
            System.out.println("-----------------------");
            printMenu();
            System.out.println("-----------------------");
            int selectionRange = (konten.size() > 0) ? actionMap.size() : 1;
            int selectedAction = InputHelper.getIntRange("Aktion: ", 0, selectionRange);
            System.out.println("-----------------------");
            handleAction(selectedAction);

            if (returnState != null)
                return returnState;
        }

    }

    private void handleAction(int input) {
        if (actionMap.containsKey(input)) {
            actionMap.get(input).run();
        }
    }

    private void printMenu() {

        if (konten.size() > 0) {
            System.out.println("1 - Konto anlegen");
            System.out.println("2 - Kontoauszüge aller Konten anzeigen");
            System.out.println("3 - Konto auswählen");
            System.out.println("0 - Programm beenden");
            System.out.println("Gespeicherte Konten:");
            for (Konto konto : konten) {
                konto.printKonto();
            }
        } else {
            System.out.println("Keine gespeicherten Konten!");
            System.out.println("1 - Konto anlegen");
            System.out.println("0 - Programm beenden");
        }
    }

    private void printKontenauszüge() {
        System.out.println("Gespeicherte Konten:");
        for (Konto konto : konten) {
            konto.kontoauszug();
        }
    }

    private void kontoAnlegen() {
        Kontoart kontoart = kontoartInput();

        String kontoInhaber = InputHelper.stringInput("Kontoinhaber: ");
        String bankleitzahl = InputHelper.stringInput("Bankleitzahl: ");
        String kontonummer = InputHelper.stringInput("Kontonummer: ");

        String questionText = (kontoart == Kontoart.KREDIT) ? "Kreditrahmen: " : "Kontostand: ";
        BigDecimal kontoStandOrKreditrahmen = InputHelper.getBigDecimal(questionText);

        Konto konto = switch (kontoart) {
            case GIRO -> new Girokonto(kontoInhaber, bankleitzahl, kontonummer,
                    kontoStandOrKreditrahmen);
            case SPAR -> new Sparkonto(kontoInhaber, bankleitzahl, kontonummer,
                    kontoStandOrKreditrahmen);
            case KREDIT -> new Kreditkonto(kontoInhaber, bankleitzahl, kontonummer,
                    kontoStandOrKreditrahmen);
        };

        konten.add(konto);
    }

    private static Kontoart kontoartInput() {
        String kontoArt;

        while (true) {
            kontoArt = InputHelper.stringInput("Kontoart(Girokonto, Sparkonto, Kreditkonto): ");
            switch (kontoArt.toLowerCase().trim()) {
                case "girokonto" -> {
                    return Kontoart.GIRO;
                }
                case "kreditkonto" -> {
                    return Kontoart.KREDIT;
                }
                case "sparkonto" -> {
                    return Kontoart.SPAR;
                }
                default ->
                    System.out.println("Ungültige Eingabe. Bitte Girokonto, Sparkonto oder Kreditkonto eingeben.");
            }
        }
    }

    private void selectKonto() {

        String selectedKontonummer = InputHelper.stringInput("Konto auswählen über Kontonummer: ");
        Konto selectedKonto = null;

        for (Konto konto : konten) {
            if (konto.getKontonummer().equals(selectedKontonummer)) {
                selectedKonto = konto;
                break;
            }
        }

        if (selectedKonto != null) {
            returnState = new KontoState(konten, selectedKonto);
        } else {
            System.out.println("Kein Konto mit dieser Kontonummer gefunden.");
        }
    }
}
