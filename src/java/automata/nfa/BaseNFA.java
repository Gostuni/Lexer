package automata.nfa;

import utility.Constants;
import token.Token;
import token.TokenType;
import automata.State;
import java.util.Set;
import java.util.HashSet;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Map;

public abstract class BaseNFA {
    protected final State start;
    private NFAUtility nfaUtility = new NFAUtility();

    public BaseNFA(State start) {
        this.start = start;
    }

    public State getStartState() {
        return start;
    }

    public Token processInput(String input, int startIndex) {
        Set<State> currentStates = nfaUtility.epsilonClosure(Set.of(start));
        int lastAcceptingIndex = -1;
        TokenType type = null;

        for(int i = startIndex; i < input.length(); i++) {
            char c = input.charAt(i);

            currentStates = nfaUtility.epsilonClosure(nfaUtility.move(currentStates, c));

            if(currentStates.isEmpty()) break;

            for(State state : currentStates) {
                if(state.isAccepting()) {
                    lastAcceptingIndex = i;
                    type = state.getTokenType();
                }
            }
        }

        if(lastAcceptingIndex >= startIndex) {
            String lexeme = input.substring(startIndex, lastAcceptingIndex + 1);
            return new Token(type, lexeme, lexeme.length());
        }

        return null;
    }

    @Override
    public String toString() {
        Set<State> visited = new HashSet<>();
        Queue<State> queue = new LinkedList<>();
        StringBuilder output = new StringBuilder();

        output.append("Start State: ").append(start.getName()).append(start.isAccepting() ? " (ACCEPTING) " : "").append("\n");
        output.append("Transitions:\n");

        queue.add(start);
        visited.add(start);

        while(!queue.isEmpty()) {
            State current = queue.poll();

            for(Map.Entry<Character, Set<State>> entry : current.getAllTransitions().entrySet()) {
                char symbol = entry.getKey();
                String label = (symbol == Constants.EPSILON) ? "EPSILON" : Character.toString(symbol);
            
                for(State target : entry.getValue()) {
                    output.append(" ").append(current.getName()).append(current.isAccepting() ? " (ACCEPTING) " : "")
                          .append(" -- ").append(label).append(" --> ")
                          .append(target.getName())
                          .append(target.isAccepting() ? " (ACCEPTING) " : "")
                          .append("\n");

                    if(visited.add(target)) {
                        queue.add(target);
                    }
                }
            }
        }

        return output.toString();
    }
}