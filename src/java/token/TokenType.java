package token;

// Token tags start at 256 to keep ASCII
// characters available
public enum TokenType {
    IDENTIFIER(256),
    NUMBER(257),
    ASSIGNMENT('='),
    EOF(-1);

    private final int tag;

    TokenType(int tag) {
        this.tag = tag;
    }

    public int getTag() {
        return this.tag;
    }
}