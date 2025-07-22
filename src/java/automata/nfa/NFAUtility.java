package automata.nfa;

import token.TokenType;
import regex.RegexParser;
import automata.State;
import utility.Constants;
import utility.Functions;
import java.util.Stack;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Set;
import java.util.HashSet;
import java.util.AbstractMap.SimpleEntry;

public class NFAUtility {
    RegexParser regexParser = new RegexParser();
    private int stateCounter = 0;

    public NFAUtility(){};

    private String nextStateName() {
        return "q" + stateCounter++;
    }

    private NFA symbol(char c, TokenType type) {
        State start = new State(nextStateName(), Constants.NONACCEPTING, null);
        State accept = new State(nextStateName(), Constants.ACCEPTING, type);

        start.addTransition(c, accept);

        return new NFA(start, accept);
    }

    private NFA concatenation(NFA a, NFA b) {
        a.getAcceptState().setAccepting(Constants.NONACCEPTING);
        a.getAcceptState().setTokenType(null);
        a.getAcceptState().addTransition(Constants.EPSILON, b.getStartState());

        return new NFA(a.getStartState(), b.getAcceptState());
    }

    private NFA union(NFA a, NFA b) {
        State start = new State(nextStateName(), Constants.NONACCEPTING, null);
        State accept = new State(nextStateName(), Constants.ACCEPTING, null);
        TokenType type = a.getAcceptState().getTokenType();

        accept.setTokenType(type);

        a.getAcceptState().setAccepting(Constants.NONACCEPTING);
        a.getAcceptState().setTokenType(null);
        b.getAcceptState().setAccepting(Constants.NONACCEPTING);
        b.getAcceptState().setTokenType(null);

        start.addTransition(Constants.EPSILON, a.getStartState());
        start.addTransition(Constants.EPSILON, b.getStartState());

        a.getAcceptState().addTransition(Constants.EPSILON, accept);
        b.getAcceptState().addTransition(Constants.EPSILON, accept);

        return new NFA(start, accept);
    }

    private NFA kleeneClosure(NFA a) {
        State start = new State(nextStateName(), Constants.NONACCEPTING, null);
        State accept = new State(nextStateName(), Constants.ACCEPTING, null);
        TokenType type = a.getAcceptState().getTokenType();
        accept.setTokenType(type);

        a.getAcceptState().setAccepting(Constants.NONACCEPTING);
        a.getAcceptState().setTokenType(null);

        start.addTransition(Constants.EPSILON, a.getStartState());
        start.addTransition(Constants.EPSILON, accept);

        a.getAcceptState().addTransition(Constants.EPSILON, a.getStartState());
        a.getAcceptState().addTransition(Constants.EPSILON, accept);

        return new NFA(start, accept);
    }

    private NFA characterClass(char startSymbol, char endSymbol, TokenType type) {
        State start = new State(nextStateName(), Constants.NONACCEPTING, null);
        State accept = new State(nextStateName(), Constants.ACCEPTING, type);

        for(char c = startSymbol; c <= endSymbol; c++) {
            start.addTransition(c, accept);
        }

        return new NFA(start, accept);
    }

    public NFA constructNFA(String line) {
        Stack<NFA> nfaStack = new Stack<>();
        SimpleEntry<TokenType, Queue<Character>> result = regexParser.parseLine(line);
        TokenType type = result.getKey();
        Queue<Character> postfixRegex = result.getValue();

        while(!postfixRegex.isEmpty()) {
            char currentCharacter = postfixRegex.remove();
            NFA argOne;
            NFA argTwo;

            switch(currentCharacter) {
                case '.':
                    argTwo = nfaStack.pop();
                    argOne = nfaStack.pop();
                    nfaStack.push(concatenation(argOne, argTwo));
                    break;
                case '|':
                    argTwo = nfaStack.pop();
                    argOne = nfaStack.pop();
                    nfaStack.push(union(argOne, argTwo));
                    break;
                case '*':
                    argOne = nfaStack.pop();
                    nfaStack.push(kleeneClosure(argOne));
                    break;
                case '[':
                    StringBuilder characterClassString = new StringBuilder();
                    Stack<NFA> characterClassStack = new Stack<>();
                    String workingString;
                    char startingCharacter;
                    char endingCharacter;

                    currentCharacter = postfixRegex.remove();

                    while(currentCharacter != ']') {
                        characterClassString.append(currentCharacter);
                        currentCharacter = postfixRegex.remove();
                    }

                    workingString = characterClassString.toString();

                    for(int i = 0; i < workingString.length(); i++) {
                        int offset = 0;
                        startingCharacter = workingString.charAt(i);

                        if((i + 1) < (workingString.length() - 1)) {
                            char peekAhead = workingString.charAt(i + 1);
                            if(peekAhead == '-') offset = 2;
                        }

                        if(offset == 0) {
                            characterClassStack.push(symbol(startingCharacter, type));
                        }else {
                            endingCharacter = workingString.charAt(i + offset);
                            characterClassStack.push(characterClass(startingCharacter, endingCharacter, type));
                            i = i + offset;
                        }
                    }

                    while(characterClassStack.size() > 1) {
                        NFA classOne = characterClassStack.pop();
                        NFA classTwo = characterClassStack.pop();
                        characterClassStack.push(union(classOne, classTwo));
                    }

                    nfaStack.push(characterClassStack.pop());
                    break;
                case '\\':
                    currentCharacter = postfixRegex.remove();
                default:
                    nfaStack.push(symbol(currentCharacter, type));
                    break;
            }
        }

        return nfaStack.pop();
    }

    public NFAHead combineNFA(Stack<NFA> nfaList) {
        if(nfaList.size() == 1) {
            return new NFAHead(nfaList.pop().getStartState());
        }

        State start = new State(nextStateName(), Constants.NONACCEPTING, null);

        while(!nfaList.isEmpty()) {
            start.addTransition(Constants.EPSILON, nfaList.pop().getStartState());
        }

        return new NFAHead(start);
    }

    public Set<State> epsilonClosure(Set<State> states) {
        Set<State> closure = new HashSet<>(states);
        Stack<State> stateStack = new Stack<>();
        stateStack.addAll(states);

        while(!stateStack.isEmpty()) {
            State currentState = stateStack.pop();
            for(State nextState : currentState.getTransition(Constants.EPSILON)) {
                if(closure.add(nextState)) {
                    stateStack.push(nextState);
                }
            }
        }

        return closure;
    }

    public Set<State> move(Set<State> states, char symbol) {
        Set<State> result = new HashSet<>();

        for(State currentState : states) {
            Set<State> targets = currentState.getTransition(symbol);
            result.addAll(targets);
        }

        return result;
    }
}