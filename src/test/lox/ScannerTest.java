package test.lox;

import java.util.Arrays;
import java.util.List;
import lox.Lox;
import lox.Scanner;
import lox.Token;
import lox.TokenType;

public final class ScannerTest {

  private static int total = 0;
  private static int failures = 0;

  public static void main(String[] args) {
    run("empty input", ScannerTest::emptyInput);
    run("single character tokens", ScannerTest::singleCharacterTokens);
    run("comparison operators", ScannerTest::comparisonOperators);
    run("keywords and identifiers", ScannerTest::keywordsAndIdentifiers);
    run("numbers and literals", ScannerTest::numbersAndLiterals);
    run("strings", ScannerTest::strings);
    run("comments and whitespace", ScannerTest::commentsAndWhitespace);
    run("unterminated string error", ScannerTest::unterminatedStringError);
    run("unexpected character error", ScannerTest::unexpectedCharacterError);
    run("number with trailing dot", ScannerTest::numberWithTrailingDot);
    run("complex expression", ScannerTest::complexExpression);

    System.out.printf("%nExecuted %d tests, %d failures.%n", total, failures);
    if (failures > 0)
      System.exit(1);
  }

  private static void run(String name, Runnable test) {
    total++;
    Lox.hadError = false;
    try {
      test.run();
      System.out.println("[PASS] " + name);
    } catch (AssertionError err) {
      failures++;
      System.err.println("[FAIL] " + name + " - " + err.getMessage());
    }
  }

  private static void emptyInput() {
    List<Token> tokens = scan("");
    expectSize(tokens, 1, "EOF only");
    expectToken(tokens, 0, TokenType.EOF, "", null, 1);
  }

  private static void singleCharacterTokens() {
    List<TokenType> expected = Arrays.asList(
        TokenType.LEFT_PAREN, TokenType.RIGHT_PAREN, TokenType.LEFT_BRACE,
        TokenType.RIGHT_BRACE, TokenType.DOT, TokenType.COMMA, TokenType.PLUS,
        TokenType.MINUS, TokenType.SEMINCOLON, TokenType.STAR, TokenType.EOF);
    List<Token> tokens = scan("(){}.,+-;*");
    expectSize(tokens, expected.size(), "single char tokens + EOF");
    for (int i = 0; i < expected.size(); i++) {
      expectEquals(expected.get(i), tokens.get(i).type,
                   "token type at index " + i);
    }
  }

  private static void comparisonOperators() {
    List<TokenType> expected = Arrays.asList(
        TokenType.BANG_EQUAL, TokenType.EQUAL_EQUAL, TokenType.LESS_EQUAL,
        TokenType.GREATER_EQUAL, TokenType.LESS, TokenType.GREATER,
        TokenType.EQUAL, TokenType.BANG, TokenType.EOF);
    List<Token> tokens = scan("!= == <= >= < > = !");
    expectSize(tokens, expected.size(), "comparison tokens + EOF");
    for (int i = 0; i < expected.size(); i++) {
      expectEquals(expected.get(i), tokens.get(i).type,
                   "comparison token index " + i);
    }
  }

  private static void keywordsAndIdentifiers() {
    List<Token> tokens = scan("and class else false for fun if nil or print "
                              + "return super this true var while variable");
    expectSize(tokens, 18, "keywords + identifier + EOF");
    expectToken(tokens, 0, TokenType.AND, "and", null, 1);
    expectToken(tokens, 14, TokenType.VAR, "var", null, 1);
    expectToken(tokens, 15, TokenType.WHILE, "while", null, 1);
    expectToken(tokens, 16, TokenType.IDENTIFIER, "variable", null, 1);
    expectToken(tokens, 17, TokenType.EOF, "", null, 1);
  }

  private static void numbersAndLiterals() {
    List<Token> tokens = scan("123 45.67 0.5 999");
    expectSize(tokens, 5, "numbers + EOF");
    expectNumber(tokens, 0, "123", 123.0);
    expectNumber(tokens, 1, "45.67", 45.67);
    expectNumber(tokens, 2, "0.5", 0.5);
    expectNumber(tokens, 3, "999", 999.0);
  }

  private static void strings() {
    List<Token> tokens = scan("\"hello\" \"\" \"test\\nline\"");
    expectSize(tokens, 4, "strings + EOF");
    expectToken(tokens, 0, TokenType.STRING, "\"hello\"", "hello", 1);
    expectToken(tokens, 1, TokenType.STRING, "\"\"", "", 1);
    expectToken(tokens, 2, TokenType.STRING, "\"test\\nline\"", "test\\nline",
                1);
    expectToken(tokens, 3, TokenType.EOF, "", null, 1);
  }

  private static void commentsAndWhitespace() {
    List<Token> tokens = scan("// comment\nvar x = 5; // tail");
    expectSize(tokens, 6, "statement tokens + EOF");
    expectToken(tokens, 0, TokenType.VAR, "var", null, 2);
    expectToken(tokens, 1, TokenType.IDENTIFIER, "x", null, 2);
    expectToken(tokens, 2, TokenType.EQUAL, "=", null, 2);
    expectNumber(tokens, 3, "5", 5.0);
    expectToken(tokens, 4, TokenType.SEMINCOLON, ";", null, 2);
    expectToken(tokens, 5, TokenType.EOF, "", null, 2);
  }

  private static void unterminatedStringError() {
    List<Token> tokens = scan("\"unterminated");
    expectSize(tokens, 1, "EOF only when unterminated");
    expectTrue(Lox.hadError, "unterminated string should set error flag");
  }

  private static void unexpectedCharacterError() {
    List<Token> tokens = scan("@");
    expectSize(tokens, 1, "EOF only when unexpected char");
    expectTrue(Lox.hadError, "unexpected character should set error flag");
  }

  private static void numberWithTrailingDot() {
    List<Token> tokens = scan("123.");
    expectSize(tokens, 3, "number, dot, EOF");
    expectNumber(tokens, 0, "123", 123.0);
    expectToken(tokens, 1, TokenType.DOT, ".", null, 1);
    expectToken(tokens, 2, TokenType.EOF, "", null, 1);
  }

  private static void complexExpression() {
    List<TokenType> expected = Arrays.asList(
        TokenType.LEFT_PAREN, TokenType.IDENTIFIER, TokenType.PLUS,
        TokenType.IDENTIFIER, TokenType.RIGHT_PAREN, TokenType.STAR,
        TokenType.IDENTIFIER, TokenType.SLASH, TokenType.IDENTIFIER,
        TokenType.MINUS, TokenType.IDENTIFIER, TokenType.EQUAL_EQUAL,
        TokenType.IDENTIFIER, TokenType.EOF);
    List<Token> tokens = scan("(a + b) * c / d - e == f");
    expectSize(tokens, expected.size(), "complex expression tokens + EOF");
    for (int i = 0; i < expected.size(); i++) {
      expectEquals(expected.get(i), tokens.get(i).type,
                   "complex token index " + i);
    }
  }

  private static List<Token> scan(String source) {
    return new Scanner(source).scanTokens();
  }

  private static void expectToken(List<Token> tokens, int index, TokenType type,
                                  String lexeme, Object literal, int line) {
    Token token = getToken(tokens, index);
    expectEquals(type, token.type, "type mismatch at index " + index);
    if (lexeme != null)
      expectEquals(lexeme, token.lexeme, "lexeme mismatch at index " + index);
    if (literal != null)
      expectEquals(literal, token.literal,
                   "literal mismatch at index " + index);
    if (line > 0)
      expectEquals(line, token.line, "line mismatch at index " + index);
  }

  private static void expectNumber(List<Token> tokens, int index, String lexeme,
                                   double expectedLiteral) {
    Token token = getToken(tokens, index);
    expectEquals(TokenType.NUMBER, token.type,
                 "expected number at index " + index);
    expectEquals(lexeme, token.lexeme,
                 "number lexeme mismatch at index " + index);
    expectTrue(token.literal instanceof Double,
               "number literal should be Double");
    double actual = (Double)token.literal;
    expectTrue(Double.compare(actual, expectedLiteral) == 0,
               "number literal mismatch at index " + index);
  }

  private static Token getToken(List<Token> tokens, int index) {
    expectTrue(index < tokens.size(), "token index out of range: " + index);
    return tokens.get(index);
  }

  private static void expectSize(List<Token> tokens, int expectedSize,
                                 String message) {
    expectEquals(expectedSize, tokens.size(),
                 "unexpected token count (" + message + ")");
  }

  private static void expectEquals(Object expected, Object actual,
                                   String message) {
    if (expected == null ? actual != null : !expected.equals(actual)) {
      throw new AssertionError(message + " expected=[" + expected +
                               "] actual=[" + actual + "]");
    }
  }

  private static void expectTrue(boolean condition, String message) {
    if (!condition)
      throw new AssertionError(message);
  }
}
