package at.pyte.view.states;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import at.pyte.helper.InputHelper;
import at.pyte.domain.enums.Kontoart;
import at.pyte.domain.models.*;
import at.pyte.exceptions.KontoException;

public class KontoState implements IState {

    private final HashMap<Integer, Runnable> actionMap = new HashMap<>();
    private IState returnState = null;

    private final Konto selectedKonto;
    private final List<Konto> konten;

    public KontoState(List<Konto> konten, Konto selectedKonto) {
        this.konten = konten;
        this.selectedKonto = selectedKonto;

        actionMap.put(0, () -> {
            System.exit(0);
        });
        actionMap.put(1, () -> {
            selectedKonto.einzahlen(InputHelper.getBigDecimal("Betrag: "));
        });
        actionMap.put(2, () -> {
            selectedKonto.abheben(InputHelper.getBigDecimal("Betrag: "));
        });
        actionMap.put(3, () -> {
            ueberweisen(InputHelper.getBigDecimal("Betrag: "));
        });
        actionMap.put(4, () -> {
            System.out.println(selectedKonto.kontoauszug());
        });
        actionMap.put(5, () -> {
            selectedKonto.aufloesen();
            returnState = new SelectionState(konten);
        });
        actionMap.put(6, () -> {
            returnState = new SelectionState(konten);
        });
    }

    public IState loop() {
        while (true) {
            System.out.println("-----------------------");
            printMenu();
            System.out.println("-----------------------");
            int userInput = InputHelper.getIntRange("Aktion: ", 1, actionMap.size());
            System.out.println("-----------------------");
            handleAction(userInput);

            if (returnState != null)
                return returnState;
        }
    }

    private void handleAction(int input) {
        if (actionMap.containsKey(input)) {
            actionMap.get(input).run();
        }
    }

    private static void printMenu() {
        System.out.println("Welche Aktion möchten Sie durchführen?");
        System.out.println("1 - einzahlen");
        System.out.println("2 - abheben");
        System.out.println("3 - überweisen");
        System.out.println("4 - Kontoauszug");
        System.out.println("5 - Konto auflösen");
        System.out.println("6 - Zurück zum Hauptmenü");
        System.out.println("0 - Programm beenden");
    }

    private void ueberweisen(BigDecimal betrag) {
        String kontonummer = InputHelper.stringInput("Zielkontonummer: ");
        Konto zielKonto = null;

        for (Konto konto : konten) {
            if (konto.getKontonummer().equals(kontonummer)) {
                zielKonto = konto;
                break;
            }
        }

        if (zielKonto != null)
            selectedKonto.ueberweisen(zielKonto, betrag);
    }

}
