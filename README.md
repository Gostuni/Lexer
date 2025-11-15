# Lexer: A From-Scratch Lexical Analyzer in Java

## Overview

This project is a complete, from-scratch implementation of a lexical analyzer in Java. It demonstrates the foundational principles of compiler design by turning a set of regular expressions into a functioning tokenizer that can process source code and output a stream of tokens.

The core of the project is built on two classic computer science algorithms:
1.  **Shunting-yard Algorithm**: To convert infix regular expressions to postfix (Reverse Polish Notation).
2.  **Thompson's Construction**: To build a Nondeterministic Finite Automaton (NFA) from a postfix regular expression.

## How It Works

The lexer operates in a pipeline, transforming high-level token rules into a state machine capable of recognizing those patterns in text.

1.  **Rule Definition**: The process begins with a simple text file, `resources/regex.txt`, where each line defines a token type and its corresponding regular expression.

    ```
    IDENTIFIER [a-zA-Z_][a-zA-Z0-9_]*
    NUMBER [0-9]*
    ARITHMETIC +|-|/|*
    ...
    ```

2.  **Regex to Postfix Conversion**: The `RegexParser` reads each rule. It first preprocesses the regular expression to make concatenation explicit (e.g., `ab` becomes `a.b`). Then, it uses the **Shunting-yard algorithm** to convert the infix expression into a postfix (RPN) queue.

3.  **Postfix to NFA Construction**: The `NFAUtility` class takes the postfix expression and, using **Thompson's construction**, builds a small NFA for that rule. This process creates states and epsilon-transitions to handle concatenation, union (`|`), and Kleene closure (`*`).

4.  **NFA Combination & Simulation**:
    *   An NFA is built for each rule in `regex.txt`.
    *   All individual NFAs are then combined into a single, large NFA by creating a new start state with epsilon-transitions to the start state of each rule's NFA.
    *   The `Lexer` class then simulates this NFA on an input string. It uses the "maximal munch" principle, iterating through the input to find the longest possible substring that matches a token.

## Project Structure

The code is organized into logical packages:

-   `main`: Contains the `Launcher` class, the main entry point for the application.
-   `lexer`: The primary `Lexer` class that orchestrates the tokenization process.
-   `token`: Defines the `Token` and `TokenType` classes.
-   `regex`: Contains the `RegexParser` for converting regular expressions to postfix notation.
-   `automata`: Contains the `State` and NFA-related classes (`NFA`, `NFAHead`, `NFAUtility`) that implement the finite automata.
-   `utility`: Helper classes for constants and debugging.

## How to Build and Run

### Build

The project includes a `Makefile` for easy compilation. From the root directory, run:

```bash
make build
```
This will compile all Java source files and place the `.class` files in the `build/` directory.

### Run

The `Launcher` class takes one argument: the path to the text file you want to tokenize.

To run the lexer on the provided sample file (`resources/text.txt`), use the following command:

```bash
# Make sure you have built the project first
java -cp build main.Launcher resources/text.txt
```

You will see the token stream printed to standard output, for example:

```
<IDENTIFIER, "_hellO12Dc", 10>
<ARITHMETIC, "+", 1>
<NUMBER, "89", 2>
<IDENTIFIER, "x", 1>
<ARITHMETIC, "*", 1>
<NUMBER, "34", 2>
<NUMBER, "1", 1>
<COMPARISON, ">", 1>
<NUMBER, "15", 2>
<IDENTIFIER, "123hello", 8>
<COMPARISON, "==", 2>
```

## Future Improvements

-   **NFA to DFA Conversion**: For better performance, the NFA could be converted to a Deterministic Finite Automaton (DFA) using the subset construction algorithm. DFAs are faster to simulate.
-   **Robust Error Handling**: Implement graceful error handling for unrecognized characters in the input stream instead of crashing.
-   **Configuration**: Remove the hardcoded path to `regex.txt` in `Lexer.java` and make it a configurable parameter.
-   **Expanded Regex Support**: Add support for more advanced regex features like the `+` (one or more) and `?` (zero or one) operators.
