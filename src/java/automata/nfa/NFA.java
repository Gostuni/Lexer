package automata.nfa;

import utility.Constants;
import automata.State;
import java.util.Set;
import java.util.HashSet;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Map;

public class NFA extends BaseNFA{
    private final State accept;

    public NFA(State start, State accept) {
        super(start);
        this.accept = accept;
    }

    // Getters
    public State getAcceptState() {
        return accept;
    }

    @Override
    public String toString() {
        return super.toString() + "Accepting State: " + accept.getName() + "\n";
    }
}