package dev.yefymovych.minisql.lexer;

/**
 * One token of a SQL statement.
 *
 * @param type     what kind of token this is
 * @param text     the token's text; see {@link TokenType} for what each kind stores
 * @param position index of the token's first character in the original SQL string, starting at 0
 */
public record Token(TokenType type, String text, int position) {

    /** True when this token is the given keyword, for example {@code token.isKeyword("SELECT")}. */
    public boolean isKeyword(String keyword) {
        return type == TokenType.KEYWORD && text.equals(keyword);
    }

    @Override
    public String toString() {
        return text.isEmpty() ? type.name() : type + "(" + text + ")";
    }
}
