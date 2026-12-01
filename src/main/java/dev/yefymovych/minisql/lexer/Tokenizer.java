package dev.yefymovych.minisql.lexer;

import java.util.List;

/**
 * Turns a SQL string into a list of tokens. This is the first step of running a query:
 * the parser works on tokens and never looks at single characters.
 *
 * <p>Stage 1 of the project is to implement {@link #tokenize(String)}. The exact rules and
 * a suggested order of work are in {@code docs/stages/01-tokenizer.md}; the tests that define
 * "done" are in {@code TokenizerTest}.
 */
public class Tokenizer {

    /**
     * @param sql the statement to split
     * @return the tokens in order, always ending with one {@link TokenType#END} token
     * @throws SqlSyntaxException for a character that is not part of the language, a text
     *                            literal without a closing quote, or a malformed number
     */
    public List<Token> tokenize(String sql) {
        throw new UnsupportedOperationException("Stage 1: not implemented yet");
    }
}
