package at.pyte.view.states;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import at.pyte.helper.InputHelper;
import at.pyte.domain.enums.Kontoart;
import at.pyte.domain.models.*;

public class MenuState implements IState {

    private final HashMap<Integer, Runnable> actionMap = new HashMap<>();
    private final IState returnState = null;

    private final List<Konto> konten = new ArrayList<>();

    public MenuState() {
        actionMap.put(1, () -> {
            kontoAnlegen();
        });
    }

    public IState loop() {

        while (true) {
            printMenu();

            if (returnState != null)
                return returnState;
        }
    }

    private static void printMenu() {
        System.out.println("Welche Aktion möchten Sie durchführen?");
        System.out.println("1 - Konto anlegen");
        System.out.println("2 - einzahlen");
        System.out.println("3 - abheben");
        System.out.println("4 - Kontoauszug");
        System.out.println("5 - Konto auflösen");
        System.out.println("0 - Programm beenden");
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
                case "girokonto" -> { return Kontoart.GIRO; }
                case "kreditkonto" -> { return Kontoart.KREDIT; }
                case "sparkonto" -> { return Kontoart.SPAR; }
                default -> System.out.println("Ungültige Eingabe. Bitte Girokonto, Sparkonto oder Kreditkonto eingeben.");
            }
        }
    }

}
