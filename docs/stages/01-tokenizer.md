# Stage 1: the tokenizer

## Goal

Implement `Tokenizer.tokenize(String sql)` so that all 27 tests in `TokenizerTest` pass.

The tokenizer is the first step of running a query. It reads the SQL text one character at a
time and groups the characters into tokens: the "words" of the language. After this stage the
rest of the engine never looks at single characters again.

```
SELECT name FROM t WHERE age >= 30

KEYWORD(SELECT) IDENTIFIER(name) KEYWORD(FROM) IDENTIFIER(t) KEYWORD(WHERE)
IDENTIFIER(age) GREATER_EQUAL(>=) INTEGER(30) END
```

Only `Tokenizer.java` needs to change. `Token`, `TokenType`, `Keywords` and
`SqlSyntaxException` are ready to use.

## The rules

| Input | Token |
|---|---|
| spaces, tabs, line breaks | skipped |
| `--` up to the end of the line | skipped (a comment) |
| a letter or `_`, then letters, digits, `_` | `KEYWORD` if `Keywords.isKeyword` says so, with the text in upper case; otherwise `IDENTIFIER` with the text as written |
| digits | `INTEGER` |
| digits `.` digits | `DECIMAL`; a `.` after digits that is not followed by a digit is an error at the position of the `.` |
| `'` ... `'` | `STRING`; the text is the content without the quotes; `''` inside means one `'`; a missing closing quote is an error at the position of the opening quote |
| `* , . ( ) ; + - /` | `STAR COMMA DOT LEFT_PAREN RIGHT_PAREN SEMICOLON PLUS MINUS SLASH` |
| `=` `<>` `!=` `<` `<=` `>` `>=` | `EQUAL NOT_EQUAL NOT_EQUAL LESS LESS_EQUAL GREATER GREATER_EQUAL` |
| anything else, including a lone `!` | error at that character, with the character in the message |

Every token stores the index of its first character (`position`, starting at 0). The list always
ends with one `END` token whose text is empty and whose position is the length of the input.
For symbol tokens the text is the symbol as written (`"<="`, `"*"`).

Errors are reported by throwing `new SqlSyntaxException(message, position)`.

A minus sign is always its own token: `-5` is `MINUS`, `INTEGER`. Deciding whether it means
"negative" or "subtract" is the parser's job in stage 2.

## Suggested order

The tests in `TokenizerTest` are grouped in this order, so you can work from top to bottom and
watch the number of passing tests grow.

1. **The loop and `END`.** Walk over the string with an index, skip whitespace, add `END` at
   the end. The first three tests pass.
2. **Single-character symbols.** One `switch` on the current character.
3. **Identifiers and keywords.** When you see a letter or `_`, move forward while the characters
   still belong to the word, take the substring, and ask `Keywords.isKeyword`.
4. **Numbers.** Same idea with digits, then the optional decimal part.
5. **Comparison operators.** Here one character is not enough: after `<` you have to look at the
   next character before you know the token. Be careful at the very end of the string.
6. **Text literals.** Collect characters until the closing quote; treat `''` as an escaped quote.
7. **Comments.** When you see `--`, skip to the end of the line.
8. **Errors and positions.** Most of this already works if you stored the start index of every
   token before you began reading it.

Things worth thinking about before writing code:

- What is the one variable that says "where am I in the string", and who is allowed to move it?
- What happens when you look at "the next character" and there is none?
- Why does the tokenizer check for `--` before it treats `-` as `MINUS`?

## How to work on it

```bash
git checkout stage-1-tokenizer      # this branch already has the tests
./mvnw test                         # red at first: 4 failures and 23 errors
```

Run a single group while you work on it, for example:

```bash
./mvnw test -Dtest='TokenizerTest#integers+decimals'
```

Commit whenever a group goes green, with a message that says what now works
(`Tokenizer: identifiers and keywords`). When all 30 tests pass:

```bash
git push
gh pr create --base main --title "Stage 1: tokenizer" --body "What I implemented and what was hard"
```

CI runs the tests on the pull request.

## Done when

- `./mvnw verify` passes on the branch: 30 tests, 0 failures.
- The pull request is merged into `main`.
- You can explain, without looking at the code, how `<=` and `<>` are told apart from `<`,
  and why `'it''s'` produces `it's`.
