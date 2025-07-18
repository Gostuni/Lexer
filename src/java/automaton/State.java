package automaton;

import token.TokenType;

public class State {
    private final int stateID;
    private final boolean isAccepting;
    private final TokenType type;

    // Accepting state constructor
    public State(int stateID, boolean isAccepting, TokenType type) {
        this.stateID = stateID;
        this.isAccepting = isAccepting;
        this.type = type;
    }

    // Non-Accepting state constructor
    public State(int stateID) {
        this.stateID = stateID;
        this.isAccepting = false;
        this.type = null;
    }

    // Getters
    public int getID() {
        return stateID;
    }

    public boolean isAccepting() {
        return isAccepting;
    }

    public TokenType getTokenType() {
        return type;
    }
}