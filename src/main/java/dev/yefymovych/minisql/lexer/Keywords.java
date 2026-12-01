package dev.yefymovych.minisql.lexer;

import java.util.Locale;
import java.util.Set;

/** The reserved words of the SQL subset this engine understands. */
public final class Keywords {

    private static final Set<String> RESERVED = Set.of(
            "SELECT", "FROM", "WHERE", "AS",
            "AND", "OR", "NOT",
            "IS", "NULL", "TRUE", "FALSE",
            "ORDER", "BY", "ASC", "DESC", "LIMIT",
            "GROUP", "HAVING",
            "JOIN", "INNER", "ON");

    private Keywords() {
    }

    /** Keywords are case-insensitive: select, Select and SELECT are the same word. */
    public static boolean isKeyword(String word) {
        return RESERVED.contains(word.toUpperCase(Locale.ROOT));
    }
}
