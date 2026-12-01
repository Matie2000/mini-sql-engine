package dev.yefymovych.minisql.lexer;

/**
 * Thrown when a SQL statement cannot be understood. It carries the position of the problem so
 * that the caller can point at the exact character.
 */
public class SqlSyntaxException extends RuntimeException {

    private final int position;

    public SqlSyntaxException(String message, int position) {
        super(message + " at position " + position);
        this.position = position;
    }

    /** Index of the offending character in the SQL string, starting at 0. */
    public int getPosition() {
        return position;
    }
}
