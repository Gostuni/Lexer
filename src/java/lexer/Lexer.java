package lexer;

import token.Token;
import automata.nfa.NFA;
import automata.nfa.NFAHead;
import automata.nfa.NFAUtility;
import java.util.Stack;
import java.util.List;
import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Lexer {
    private NFAUtility nfaUtil;
    private NFAHead nfa;

    public Lexer() throws IOException {
        nfaUtil = new NFAUtility();
        
        try(BufferedReader reader = new BufferedReader(new FileReader("/home/ostunid/projects/Lexer/resources/regex.txt"))) {
            String line;
            Stack<NFA> nfaList = new Stack<>();

            while((line = reader.readLine()) != null) {
                nfaList.push(nfaUtil.constructNFA(line));
            }

            nfa = nfaUtil.combineNFA(nfaList);
        }catch(IOException e) {
            throw e;
        }
    }

    public void tokenize(String input) {
        List<Token> tokenList = new ArrayList<>();
        int startIndex = 0;

        while(startIndex < input.length()) {
            if(Character.isWhitespace(input.charAt(startIndex))) {
                startIndex++;
                continue;
            }

            Token matchedToken = nfa.processInput(input, startIndex);

            tokenList.add(matchedToken);
            startIndex += matchedToken.getLength();
        }
        
        for(int i = 0; i < tokenList.size(); i++) {
            System.out.println(tokenList.get(i));
        }

        //return tokenList;
    }
}