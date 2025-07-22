package regex;

import token.TokenType;
import java.util.Stack;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Map;
import java.util.AbstractMap.SimpleEntry;

public class RegexParser {
    private Queue<Character> outputQueue = new LinkedList<>();
    private Stack<RegexOperators> operatorStack = new Stack<>();

    private final Map<String, TokenType> tokenMap = Map.of(
        "identifier", TokenType.IDENTIFIER,
        "number", TokenType.NUMBER,
        "arithmetic", TokenType.ARITHMETIC,
        "comparison", TokenType.COMPARISON
    );

    private boolean isLiteral(char c) {
        return Character.isLetterOrDigit(c) || "_]~!@#$%^&-+=:<>,.?/".indexOf(c) != -1;
    }

    private boolean isPrefix(char c) {
        return Character.isLetterOrDigit(c) || "([~!@#$%^&-+=:<>,.?/".indexOf(c) != -1;
    }

    private boolean isPostfix(char c) {
        return isLiteral(c) || c == ')' || c == '*';
    }

    private boolean needsConcat(char curr, char next) {
        return (isPostfix(curr) && isPrefix(next));
    }

    private SimpleEntry<TokenType, String> preprocess(String regexLine) {
        int spaceIdx = regexLine.indexOf(' ');

        String tokenName = regexLine.substring(0, spaceIdx).toLowerCase();
        String line = regexLine.substring(spaceIdx + 1);

        StringBuilder postfix = new StringBuilder();

        for(int i = 0; i < line.length(); i++) {
            char currentChar = line.charAt(i);
            postfix.append(currentChar);

            if(currentChar == '[') {
                while(currentChar != ']') {
                    i++;
                    currentChar = line.charAt(i);
                    postfix.append(currentChar);
                }
            }

            if(i + 1 < line.length()) {
                char nextChar = line.charAt(i + 1);
                if(needsConcat(currentChar, nextChar)) postfix.append('.');
            }
        }

        TokenType type = tokenMap.get(tokenName);
        return new SimpleEntry<>(type, postfix.toString());
    }

    public SimpleEntry<TokenType, Queue<Character>> parseLine(String line) {
        SimpleEntry<TokenType, String> result = preprocess(line);
        TokenType type = result.getKey();
        line = result.getValue();
        RegexOperators currentOperator;

        for(int i = 0; i < line.length(); i++) {
            if(line.charAt(i) == '\\') {
                outputQueue.add(line.charAt(i));
                outputQueue.add(line.charAt(++i));
                continue;
            }

            if(RegexOperators.contains(line.charAt(i))) {
                currentOperator = RegexOperators.fromChar(line.charAt(i));

                if(!operatorStack.isEmpty() && currentOperator != RegexOperators.LPAREN) {
                    if(currentOperator == RegexOperators.RPAREN) {
                        RegexOperators previousOperator = operatorStack.pop();
                        while(previousOperator != RegexOperators.LPAREN) {
                            outputQueue.add(previousOperator.getSymbol());
                            previousOperator = operatorStack.pop();
                        }

                        continue;
                    }

                    while(!operatorStack.isEmpty()) {
                        RegexOperators previousOperator = operatorStack.pop();

                        if(previousOperator.getPrecedence() > currentOperator.getPrecedence()) {
                            outputQueue.add(previousOperator.getSymbol());
                        }else {
                            operatorStack.push(previousOperator);
                            break;
                        }
                    }
                }

                operatorStack.push(currentOperator);
                continue;

            }

            outputQueue.add(line.charAt(i));
        }

        while(!operatorStack.isEmpty()) {
            currentOperator = operatorStack.pop();
            outputQueue.add(currentOperator.getSymbol());
        }

        return new SimpleEntry<>(type, outputQueue);
    }
}