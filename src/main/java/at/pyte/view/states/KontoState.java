package at.pyte.view.states;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import at.pyte.helper.InputHelper;
import at.pyte.domain.enums.Kontoart;
import at.pyte.domain.models.*;

public class KontoState implements IState {

    private final HashMap<Integer, Runnable> actionMap = new HashMap<>();
    private IState returnState = null;

    private final Konto selectedKonto;

    public KontoState(Konto selectedKonto) {
        this.selectedKonto = selectedKonto;

        actionMap.put(0, () -> {
            System.exit(0);
        });
        actionMap.put(1, () -> {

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
        System.out.println("3 - Kontoauszug");
        System.out.println("4 - Konto auflösen");
        System.out.println("5 - Zurück zum Hauptmenü");
        System.out.println("0 - Programm beenden");
    }

}
