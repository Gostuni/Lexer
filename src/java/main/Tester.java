package main;

import token.Token;
import token.TokenType;

class Tester {
    static Token newToken = new Token(TokenType.IDENTIFIER, "x");

    public static void main(String[] args) {
        System.out.println(newToken);
    }
}