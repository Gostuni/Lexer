package regex;

public enum RegexOperators {
    STAR('*', 3),
    CONCAT('.', 2),
    UNION('|', 1),
    LPAREN('(', 0),
    RPAREN(')', 0);

    private final char symbol;
    private final int precedence;

    RegexOperators(char symbol, int precedence) {
        this.symbol = symbol;
        this.precedence = precedence;
    }

    // Getters
    public char getSymbol() {
        return symbol;
    }

    public int getPrecedence() {
        return precedence;
    }

    public static boolean contains(char c) {
        for(RegexOperators op : values()) {
            if(op.getSymbol() == c) return true;
        }

        return false;
    }

    public static RegexOperators fromChar(char c) {
        for(RegexOperators op : values()) {
            if(op.getSymbol() == c) return op;
        }

        return null;
    }
}