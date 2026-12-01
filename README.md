# mini-sql-engine

A small SQL query engine over CSV files, written from scratch in plain Java 21 with no
libraries. The goal is to understand what happens between typing

```sql
SELECT department, AVG(salary) FROM employees WHERE age > 30 GROUP BY department;
```

and getting rows back: splitting the text into tokens, parsing it into a tree, and executing
that tree against data.

**Status: stage 1 of 8 in progress.**

## Roadmap

| # | Stage | What it adds | Status |
|---|---|---|---|
| 0 | Skeleton | Maven build, token types, CI | done |
| 1 | Tokenizer | SQL text → tokens, with error positions | in progress |
| 2 | Parser | Tokens → syntax tree for `SELECT … FROM … WHERE`, operator precedence | |
| 3 | Storage | Loading CSV files into tables, column types | |
| 4 | Executor | Scan → filter → project, expression evaluation | |
| 5 | Sorting | `ORDER BY`, `LIMIT` | |
| 6 | Aggregation | `GROUP BY`, `COUNT / SUM / AVG / MIN / MAX`, `HAVING` | |
| 7 | Joins | Nested-loop join, then hash join, with a benchmark comparing them | |
| 8 | Shell | Interactive prompt, `EXPLAIN` to print the query plan | |

Each stage has a short specification in [docs/stages](docs/stages) and a set of tests that
define when it is finished.

## How this project is built

I am building this to learn, one stage at a time, on a branch per stage merged through a pull
request. Each stage starts from a written specification and a test suite, and I write the
implementation against them.

## Build and test

Requires JDK 21. Maven is downloaded by the wrapper on first use.

```bash
./mvnw verify
```

## Project layout

```
src/main/java/dev/yefymovych/minisql/
  lexer/     Token, TokenType, Keywords, Tokenizer, SqlSyntaxException
docs/stages/ one specification per stage
```
