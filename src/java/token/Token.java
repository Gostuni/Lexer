package token;

import token.TokenType;

public class Token {
    private final TokenType type;
    private final String lexeme;

    public Token(TokenType type, String lexeme) {
        this.type = type;
        this.lexeme = lexeme;
    }

    // This function is called implicitly
    // when trying to print a Token object
    // to standard output.
    @Override
    public String toString() {
        return String.format("<%s, \"%s\">", type.name(), lexeme);
    }
}