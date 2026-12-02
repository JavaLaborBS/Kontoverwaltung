package at.pyte.view;

import java.util.ArrayList;
import java.util.List;

import at.pyte.domain.models.Konto;
import at.pyte.view.states.IState;
import at.pyte.view.states.SelectionState;

public class App {
    private final List<Konto> konten = new ArrayList<>();
    private IState currentState;

    public App() {
        currentState = new SelectionState(konten);
    }

    public void runApp() {
        while (true) {
            currentState = currentState.loop();
        }
    }
}
