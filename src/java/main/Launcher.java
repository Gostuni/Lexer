package main;

import lexer.Lexer;
import automata.nfa.NFA;
import automata.nfa.NFAHead;
import automata.nfa.NFAUtility;
import java.util.Stack;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;

class Launcher {
    public static void main(String[] args) {
        if(args.length > 1 || args.length == 0) {
            System.out.println("Invalid argument count.");
            System.exit(1);
        }

        try {
            Lexer lexer = new Lexer();
            String source = Files.readString(Path.of(args[0]));
            lexer.tokenize(source);
        }catch(IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }
}