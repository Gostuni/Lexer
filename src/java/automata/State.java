package automata;

import token.TokenType;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Collections;

public class State {
    private final String stateName;
    private boolean isAccepting;
    private TokenType type;
    private HashMap<Character, Set<State>> transitions;

    // Accepting state constructor
    public State(String stateName, boolean isAccepting, TokenType type) {
        this.stateName = stateName;
        this.isAccepting = isAccepting;
        this.type = type;
        transitions = new HashMap<>();
    }

    // Getters
    public String getName() {
        return stateName;
    }

    public boolean isAccepting() {
        return isAccepting;
    }

    public TokenType getTokenType() {
        return type;
    }

    public Set<State> getTransition(char symbol) {
        return transitions.getOrDefault(symbol, Collections.emptySet());
    }

    public Map<Character, Set<State>> getAllTransitions() {
        return transitions;
    }

    public void setAccepting(boolean isAccepting) {
        this.isAccepting = isAccepting;
    }

    public void addTransition(char c, State target) {
        transitions.computeIfAbsent(c, k -> new HashSet<>()).add(target);
    }

    public void setTokenType(TokenType type) {
        this.type = type;
    }
}