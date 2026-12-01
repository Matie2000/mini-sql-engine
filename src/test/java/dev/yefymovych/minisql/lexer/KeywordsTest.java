package dev.yefymovych.minisql.lexer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class KeywordsTest {

    @Test
    void recognisesKeywordsInAnyCase() {
        assertTrue(Keywords.isKeyword("SELECT"));
        assertTrue(Keywords.isKeyword("select"));
        assertTrue(Keywords.isKeyword("WhErE"));
    }

    @Test
    void ordinaryNamesAreNotKeywords() {
        assertFalse(Keywords.isKeyword("employees"));
        assertFalse(Keywords.isKeyword("selected"));
        assertFalse(Keywords.isKeyword("count"));  // functions are plain identifiers
        assertFalse(Keywords.isKeyword(""));
    }

    @Test
    void tokenKnowsWhichKeywordItIs() {
        Token select = new Token(TokenType.KEYWORD, "SELECT", 0);
        assertTrue(select.isKeyword("SELECT"));
        assertFalse(select.isKeyword("FROM"));

        Token nameThatLooksLikeAKeyword = new Token(TokenType.IDENTIFIER, "SELECT", 0);
        assertFalse(nameThatLooksLikeAKeyword.isKeyword("SELECT"));
    }
}
