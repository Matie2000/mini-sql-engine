package dev.yefymovych.minisql.lexer;

import static dev.yefymovych.minisql.lexer.TokenType.COMMA;
import static dev.yefymovych.minisql.lexer.TokenType.DECIMAL;
import static dev.yefymovych.minisql.lexer.TokenType.DOT;
import static dev.yefymovych.minisql.lexer.TokenType.END;
import static dev.yefymovych.minisql.lexer.TokenType.EQUAL;
import static dev.yefymovych.minisql.lexer.TokenType.GREATER;
import static dev.yefymovych.minisql.lexer.TokenType.GREATER_EQUAL;
import static dev.yefymovych.minisql.lexer.TokenType.IDENTIFIER;
import static dev.yefymovych.minisql.lexer.TokenType.INTEGER;
import static dev.yefymovych.minisql.lexer.TokenType.KEYWORD;
import static dev.yefymovych.minisql.lexer.TokenType.LEFT_PAREN;
import static dev.yefymovych.minisql.lexer.TokenType.LESS;
import static dev.yefymovych.minisql.lexer.TokenType.LESS_EQUAL;
import static dev.yefymovych.minisql.lexer.TokenType.MINUS;
import static dev.yefymovych.minisql.lexer.TokenType.NOT_EQUAL;
import static dev.yefymovych.minisql.lexer.TokenType.PLUS;
import static dev.yefymovych.minisql.lexer.TokenType.RIGHT_PAREN;
import static dev.yefymovych.minisql.lexer.TokenType.SEMICOLON;
import static dev.yefymovych.minisql.lexer.TokenType.SLASH;
import static dev.yefymovych.minisql.lexer.TokenType.STAR;
import static dev.yefymovych.minisql.lexer.TokenType.STRING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * These tests define when stage 1 is finished. They are grouped in the order suggested in
 * docs/stages/01-tokenizer.md, so you can make them pass from top to bottom.
 */
class TokenizerTest {

    private final Tokenizer tokenizer = new Tokenizer();

    // ------------------------------------------------------------ helpers

    private List<Token> tokenize(String sql) {
        return tokenizer.tokenize(sql);
    }

    /** The token types of a statement, without the final END, which has its own tests. */
    private List<TokenType> types(String sql) {
        List<Token> tokens = tokenize(sql);
        return tokens.subList(0, tokens.size() - 1).stream().map(Token::type).toList();
    }

    /** The token texts of a statement, without the final END. */
    private List<String> texts(String sql) {
        List<Token> tokens = tokenize(sql);
        return tokens.subList(0, tokens.size() - 1).stream().map(Token::text).toList();
    }

    private SqlSyntaxException syntaxError(String sql) {
        return assertThrows(SqlSyntaxException.class, () -> tokenize(sql));
    }

    // ------------------------------------------------------------ 1. END and whitespace

    @Test
    void emptyInputGivesOnlyEnd() {
        assertEquals(List.of(new Token(END, "", 0)), tokenize(""));
    }

    @Test
    void whitespaceOnlyGivesEndAtTheLength() {
        assertEquals(List.of(new Token(END, "", 6)), tokenize("  \t\r\n "));
    }

    @Test
    void endIsAlwaysTheLastTokenAndAppearsOnce() {
        List<Token> tokens = tokenize("SELECT a FROM t");
        assertEquals(END, tokens.get(tokens.size() - 1).type());
        assertEquals(1, tokens.stream().filter(token -> token.type() == END).count());
        assertEquals(15, tokens.get(tokens.size() - 1).position());
    }

    // ------------------------------------------------------------ 2. single-character symbols

    @Test
    void singleCharacterSymbols() {
        assertEquals(List.of(STAR, COMMA, DOT, LEFT_PAREN, RIGHT_PAREN, SEMICOLON, PLUS, MINUS, SLASH),
                types("* , . ( ) ; + - /"));
        assertEquals(List.of("*", ",", ".", "(", ")", ";", "+", "-", "/"), texts("* , . ( ) ; + - /"));
    }

    @Test
    void symbolsDoNotNeedSpacesBetweenThem() {
        assertEquals(List.of(LEFT_PAREN, STAR, RIGHT_PAREN, SEMICOLON), types("(*);"));
    }

    // ------------------------------------------------------------ 3. identifiers and keywords

    @Test
    void identifiersKeepTheirCase() {
        assertEquals(List.of(IDENTIFIER, IDENTIFIER, IDENTIFIER, IDENTIFIER), types("Employees first_name _tmp col2"));
        assertEquals(List.of("Employees", "first_name", "_tmp", "col2"), texts("Employees first_name _tmp col2"));
    }

    @Test
    void keywordsAreUpperCasedWhateverCaseTheyWereWrittenIn() {
        assertEquals(List.of(KEYWORD, KEYWORD, KEYWORD), types("select FROM Where"));
        assertEquals(List.of("SELECT", "FROM", "WHERE"), texts("select FROM Where"));
    }

    @Test
    void wordThatOnlyStartsWithAKeywordIsAnIdentifier() {
        assertEquals(List.of(IDENTIFIER, IDENTIFIER, IDENTIFIER), types("selected fromage order_id"));
    }

    @Test
    void functionNamesAreIdentifiers() {
        assertEquals(List.of(IDENTIFIER, LEFT_PAREN, STAR, RIGHT_PAREN), types("COUNT(*)"));
        assertEquals("COUNT", texts("COUNT(*)").get(0));
    }

    @Test
    void qualifiedNameIsThreeTokens() {
        assertEquals(List.of(IDENTIFIER, DOT, IDENTIFIER), types("e.salary"));
    }

    // ------------------------------------------------------------ 4. numbers

    @Test
    void integers() {
        assertEquals(List.of(INTEGER, INTEGER, INTEGER), types("0 42 1000"));
        assertEquals(List.of("0", "42", "1000"), texts("0 42 1000"));
    }

    @Test
    void decimals() {
        assertEquals(List.of(DECIMAL, DECIMAL, DECIMAL), types("3.14 0.5 10.0"));
        assertEquals(List.of("3.14", "0.5", "10.0"), texts("3.14 0.5 10.0"));
    }

    @Test
    void minusIsNeverPartOfANumber() {
        // The parser decides whether a minus is a subtraction or a negative sign.
        assertEquals(List.of(MINUS, INTEGER), types("-5"));
        assertEquals(List.of(IDENTIFIER, MINUS, DECIMAL), types("a-2.5"));
    }

    @Test
    void decimalPointMustBeFollowedByADigit() {
        assertEquals(2, syntaxError("12.").getPosition());
        assertEquals(2, syntaxError("12.x").getPosition());
        assertEquals(9, syntaxError("price > 7. AND x").getPosition());
    }

    // ------------------------------------------------------------ 5. comparison operators

    @Test
    void comparisonOperators() {
        assertEquals(List.of(EQUAL, NOT_EQUAL, NOT_EQUAL, LESS, LESS_EQUAL, GREATER, GREATER_EQUAL),
                types("= <> != < <= > >="));
        assertEquals(List.of("=", "<>", "!=", "<", "<=", ">", ">="), texts("= <> != < <= > >="));
    }

    @Test
    void operatorsWorkWithoutSpaces() {
        assertEquals(List.of(IDENTIFIER, LESS_EQUAL, IDENTIFIER), types("a<=b"));
        assertEquals(List.of(IDENTIFIER, LESS, IDENTIFIER), types("a<b"));
        assertEquals(List.of(IDENTIFIER, GREATER_EQUAL, INTEGER), types("x>=10"));
        assertEquals(List.of(IDENTIFIER, NOT_EQUAL, INTEGER), types("x<>10"));
        assertEquals(List.of(IDENTIFIER, STAR, INTEGER), types("price*2"));
    }

    @Test
    void exclamationMarkAloneIsAnError() {
        SqlSyntaxException error = syntaxError("a ! b");
        assertEquals(2, error.getPosition());
    }

    // ------------------------------------------------------------ 6. text literals

    @Test
    void stringTextIsTheContentWithoutQuotes() {
        assertEquals(List.of(STRING), types("'hello'"));
        assertEquals(List.of("hello"), texts("'hello'"));
    }

    @Test
    void emptyString() {
        assertEquals(List.of(new Token(STRING, "", 0), new Token(END, "", 2)), tokenize("''"));
    }

    @Test
    void twoQuotesInsideAStringMeanOneQuote() {
        assertEquals(List.of("it's"), texts("'it''s'"));
        assertEquals(List.of("'"), texts("''''"));
    }

    @Test
    void stringContentIsNotTokenized() {
        assertEquals(List.of(STRING), types("'SELECT * FROM t -- not a comment'"));
        assertEquals(List.of("  Mixed Case, 42 "), texts("'  Mixed Case, 42 '"));
    }

    @Test
    void unterminatedStringPointsAtItsOpeningQuote() {
        SqlSyntaxException error = syntaxError("name = 'abc");
        assertEquals(7, error.getPosition());
    }

    // ------------------------------------------------------------ 7. comments

    @Test
    void commentRunsToTheEndOfTheLine() {
        assertEquals(List.of("SELECT", "a", "FROM", "t"), texts("SELECT a -- the name\nFROM t"));
    }

    @Test
    void commentAtTheEndOfInput() {
        assertEquals(List.of(KEYWORD, INTEGER), types("SELECT 1 -- done"));
        assertEquals(List.of(INTEGER), types("5--3"));  // in SQL two dashes always start a comment
    }

    // ------------------------------------------------------------ 8. errors and positions

    @Test
    void unknownCharacterIsAnErrorThatNamesIt() {
        SqlSyntaxException error = syntaxError("SELECT @x");
        assertEquals(7, error.getPosition());
        assertTrue(error.getMessage().contains("@"), "the message should show the character: " + error.getMessage());

        assertEquals(0, syntaxError("\"quoted\"").getPosition());
    }

    @Test
    void everyTokenKnowsWhereItStarts() {
        List<Token> tokens = tokenize("SELECT name\n  FROM t WHERE x >= 'a b'");
        assertEquals(List.of(0, 7, 14, 19, 21, 27, 29, 32, 37),
                tokens.stream().map(Token::position).toList());
    }

    // ------------------------------------------------------------ 9. everything together

    @Test
    void fullStatement() {
        String sql = "SELECT name, salary * 1.1 AS raised FROM employees WHERE age >= 30 AND dept <> 'HR';";
        assertEquals(List.of(
                        KEYWORD, IDENTIFIER, COMMA, IDENTIFIER, STAR, DECIMAL, KEYWORD, IDENTIFIER,
                        KEYWORD, IDENTIFIER,
                        KEYWORD, IDENTIFIER, GREATER_EQUAL, INTEGER, KEYWORD, IDENTIFIER, NOT_EQUAL, STRING,
                        SEMICOLON),
                types(sql));
        assertEquals(List.of(
                        "SELECT", "name", ",", "salary", "*", "1.1", "AS", "raised",
                        "FROM", "employees",
                        "WHERE", "age", ">=", "30", "AND", "dept", "<>", "HR",
                        ";"),
                texts(sql));
    }
}
