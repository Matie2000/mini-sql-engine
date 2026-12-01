package dev.yefymovych.minisql.lexer;

/** The kinds of tokens the tokenizer produces. */
public enum TokenType {
    /** A reserved word such as SELECT or WHERE. The token text is always upper case. */
    KEYWORD,
    /** A table, column or function name. The token text keeps the case it was written in. */
    IDENTIFIER,
    /** A whole number such as 42. */
    INTEGER,
    /** A number with a decimal point such as 3.14. */
    DECIMAL,
    /** A text literal. The token text is the content without the surrounding quotes. */
    STRING,

    STAR,           // *
    COMMA,          // ,
    DOT,            // .
    LEFT_PAREN,     // (
    RIGHT_PAREN,    // )
    SEMICOLON,      // ;
    PLUS,           // +
    MINUS,          // -
    SLASH,          // /

    EQUAL,          // =
    NOT_EQUAL,      // <> or !=
    LESS,           // <
    LESS_EQUAL,     // <=
    GREATER,        // >
    GREATER_EQUAL,  // >=

    /** Always the last token. It lets the parser look ahead without checking for the end of the list. */
    END
}
