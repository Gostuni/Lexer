package token;

import token.TokenType;

public class Token {
    private final TokenType type;
    private final String lexeme;
    private final int lexemeLength;

    public Token(TokenType type, String lexeme, int lexemeLength) {
        this.type = type;
        this.lexeme = lexeme;
        this.lexemeLength = lexemeLength;
    }

    public int getLength() {
        return lexemeLength;
    }

    // This function is called implicitly
    // when trying to print a Token object
    // to standard output.
    @Override
    public String toString() {
        return String.format("<%s, \"%s\", %s>", type.name(), lexeme, lexemeLength);
    }
}