package test.lox;

import static org.junit.jupiter.api.Assertions.*;
import static lox.TokenType.*;
import lox.Scanner;
import lox.Token;
import lox.Lox;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ScannerTest {

    private Scanner scanner;

    @BeforeEach
    void setUp() {
        // Reset error state before each test
        Lox.hadError = false;
    }

    @Test
    void testEmptyInput() {
        scanner = new Scanner("");
        List<Token> tokens = scanner.scanTokens();

        assertEquals(1, tokens.size());
        assertEquals(EOF, tokens.get(0).type);
        assertEquals("", tokens.get(0).lexeme);
    }

    @Test
    void testSingleCharacterTokens() {
        scanner = new Scanner("(){}.,+-;*");
        List<Token> tokens = scanner.scanTokens();

        assertEquals(11, tokens.size()); // 10 tokens + EOF

        assertEquals(LEFT_PAREN, tokens.get(0).type);
        assertEquals(RIGHT_PAREN, tokens.get(1).type);
        assertEquals(LEFT_BRACE, tokens.get(2).type);
        assertEquals(RIGHT_BRACE, tokens.get(3).type);
        assertEquals(DOT, tokens.get(4).type);
        assertEquals(COMMA, tokens.get(5).type);
        assertEquals(PLUS, tokens.get(6).type);
        assertEquals(MINUS, tokens.get(7).type);
        assertEquals(SEMINCOLON, tokens.get(8).type);
        assertEquals(STAR, tokens.get(9).type);
        assertEquals(EOF, tokens.get(10).type);
    }

    @Test
    void testTwoCharacterTokens() {
        scanner = new Scanner("!= == <= >= < > = !");
        List<Token> tokens = scanner.scanTokens();

        assertEquals(9, tokens.size()); // 8 tokens + EOF

        assertEquals(BANG_EQUAL, tokens.get(0).type);
        assertEquals(EQUAL_EQUAL, tokens.get(1).type);
        assertEquals(LESS_EQUAL, tokens.get(2).type);
        assertEquals(GREATER_EQUAL, tokens.get(3).type);
        assertEquals(LESS, tokens.get(4).type);
        assertEquals(GREATER, tokens.get(5).type);
        assertEquals(EQUAL, tokens.get(6).type);
        assertEquals(BANG, tokens.get(7).type);
        assertEquals(EOF, tokens.get(8).type);
    }

    @Test
    void testAllKeywords() {
        scanner = new Scanner("and class else false for fun if nil or print return super this true var while");
        List<Token> tokens = scanner.scanTokens();

        assertEquals(17, tokens.size()); // 15 keywords + EOF

        assertEquals(AND, tokens.get(0).type);
        assertEquals(CLASS, tokens.get(1).type);
        assertEquals(ELSE, tokens.get(2).type);
        assertEquals(FALSE, tokens.get(3).type);
        assertEquals(FOR, tokens.get(4).type);
        assertEquals(FUN, tokens.get(5).type);
        assertEquals(IF, tokens.get(6).type);
        assertEquals(NIL, tokens.get(7).type);
        assertEquals(OR, tokens.get(8).type);
        assertEquals(PRINT, tokens.get(9).type);
        assertEquals(RETURN, tokens.get(10).type);
        assertEquals(SUPER, tokens.get(11).type);
        assertEquals(THIS, tokens.get(12).type);
        assertEquals(TRUE, tokens.get(13).type);
        assertEquals(VAR, tokens.get(14).type);
        assertEquals(WHILE, tokens.get(15).type);
        assertEquals(EOF, tokens.get(16).type);
    }

    @Test
    void testIdentifiers() {
        scanner = new Scanner("variable_name VariableName _underscore var123");
        List<Token> tokens = scanner.scanTokens();

        assertEquals(5, tokens.size()); // 4 identifiers + EOF

        assertEquals(IDENTIFIER, tokens.get(0).type);
        assertEquals("variable_name", tokens.get(0).lexeme);

        assertEquals(IDENTIFIER, tokens.get(1).type);
        assertEquals("VariableName", tokens.get(1).lexeme);

        assertEquals(IDENTIFIER, tokens.get(2).type);
        assertEquals("_underscore", tokens.get(2).lexeme);

        assertEquals(IDENTIFIER, tokens.get(3).type);
        assertEquals("var123", tokens.get(3).lexeme);

        assertEquals(EOF, tokens.get(4).type);
    }

    @Test
    void testNumbers() {
        scanner = new Scanner("123 45.67 0.5 999");
        List<Token> tokens = scanner.scanTokens();

        assertEquals(5, tokens.size()); // 4 numbers + EOF

        assertEquals(NUMBER, tokens.get(0).type);
        assertEquals("123", tokens.get(0).lexeme);
        assertEquals(123.0, tokens.get(0).literal);

        assertEquals(NUMBER, tokens.get(1).type);
        assertEquals("45.67", tokens.get(1).lexeme);
        assertEquals(45.67, tokens.get(1).literal);

        assertEquals(NUMBER, tokens.get(2).type);
        assertEquals("0.5", tokens.get(2).lexeme);
        assertEquals(0.5, tokens.get(2).literal);

        assertEquals(NUMBER, tokens.get(3).type);
        assertEquals("999", tokens.get(3).lexeme);
        assertEquals(999.0, tokens.get(3).literal);

        assertEquals(EOF, tokens.get(4).type);
    }

    @Test
    void testStrings() {
        scanner = new Scanner("\"hello world\" \"\" \"test\\nline\"");
        List<Token> tokens = scanner.scanTokens();

        assertEquals(4, tokens.size()); // 3 strings + EOF

        assertEquals(STRING, tokens.get(0).type);
        assertEquals("\"hello world\"", tokens.get(0).lexeme);
        assertEquals("hello world", tokens.get(0).literal);

        assertEquals(STRING, tokens.get(1).type);
        assertEquals("\"\"", tokens.get(1).lexeme);
        assertEquals("", tokens.get(1).literal);

        assertEquals(STRING, tokens.get(2).type);
        assertEquals("\"test\\nline\"", tokens.get(2).lexeme);
        assertEquals("test\\nline", tokens.get(2).literal);

        assertEquals(EOF, tokens.get(3).type);
    }

    @Test
    void testComments() {
        scanner = new Scanner("// This is a comment\nvar x = 5; // Another comment");
        List<Token> tokens = scanner.scanTokens();

        assertEquals(6, tokens.size()); // var, x, =, 5, ;, EOF

        assertEquals(VAR, tokens.get(0).type);
        assertEquals(IDENTIFIER, tokens.get(1).type);
        assertEquals("x", tokens.get(1).lexeme);
        assertEquals(EQUAL, tokens.get(2).type);
        assertEquals(NUMBER, tokens.get(3).type);
        assertEquals("5", tokens.get(3).lexeme);
        assertEquals(5.0, tokens.get(3).literal);
        assertEquals(SEMINCOLON, tokens.get(4).type);
        assertEquals(EOF, tokens.get(5).type);
    }

    @Test
    void testWhitespaceAndNewlines() {
        scanner = new Scanner("  \t\r\n  var x;  ");
        List<Token> tokens = scanner.scanTokens();

        assertEquals(4, tokens.size()); // var, x, ;, EOF

        assertEquals(VAR, tokens.get(0).type);
        assertEquals(IDENTIFIER, tokens.get(1).type);
        assertEquals("x", tokens.get(1).lexeme);
        assertEquals(SEMINCOLON, tokens.get(2).type);
        assertEquals(EOF, tokens.get(3).type);

        // Check that line numbers are tracked correctly
        assertEquals(2, tokens.get(0).line); // var (after newline)
        assertEquals(2, tokens.get(1).line); // x (after newline)
        assertEquals(2, tokens.get(2).line); // ;
    }

    @Test
    void testMixedTokens() {
        scanner = new Scanner("var x = 42; if (x > 10) { print \"Hello\"; }");
        List<Token> tokens = scanner.scanTokens();

        assertEquals(17, tokens.size()); // 16 tokens + EOF

        // Verify the sequence
        assertEquals(VAR, tokens.get(0).type);
        assertEquals(IDENTIFIER, tokens.get(1).type);
        assertEquals("x", tokens.get(1).lexeme);
        assertEquals(EQUAL, tokens.get(2).type);
        assertEquals(NUMBER, tokens.get(3).type);
        assertEquals("42", tokens.get(3).lexeme);
        assertEquals(42.0, tokens.get(3).literal);
        assertEquals(SEMINCOLON, tokens.get(4).type);
        assertEquals(IF, tokens.get(5).type);
        assertEquals(LEFT_PAREN, tokens.get(6).type);
        assertEquals(IDENTIFIER, tokens.get(7).type);
        assertEquals("x", tokens.get(7).lexeme);
        assertEquals(GREATER, tokens.get(8).type);
        assertEquals(NUMBER, tokens.get(9).type);
        assertEquals("10", tokens.get(9).lexeme);
        assertEquals(10.0, tokens.get(9).literal);
        assertEquals(RIGHT_PAREN, tokens.get(10).type);
        assertEquals(LEFT_BRACE, tokens.get(11).type);
        assertEquals(PRINT, tokens.get(12).type);
        assertEquals(STRING, tokens.get(13).type);
        assertEquals("\"Hello\"", tokens.get(13).lexeme);
        assertEquals("Hello", tokens.get(13).literal);
        assertEquals(SEMINCOLON, tokens.get(14).type);
        assertEquals(RIGHT_BRACE, tokens.get(15).type);
        assertEquals(EOF, tokens.get(16).type);
    }

    @Test
    void testUnterminatedString() {
        scanner = new Scanner("\"unterminated string");
        List<Token> tokens = scanner.scanTokens();

        // Should still produce EOF token
        assertEquals(1, tokens.size());
        assertEquals(EOF, tokens.get(0).type);

        // Should have set error flag
        assertTrue(Lox.hadError);
    }

    @Test
    void testUnexpectedCharacter() {
        scanner = new Scanner("@");
        List<Token> tokens = scanner.scanTokens();

        // Should still produce EOF token
        assertEquals(1, tokens.size());
        assertEquals(EOF, tokens.get(0).type);

        // Should have set error flag
        assertTrue(Lox.hadError);
    }

    @Test
    void testStringWithNewline() {
        scanner = new Scanner("\"line1\nline2\"");
        List<Token> tokens = scanner.scanTokens();

        assertEquals(2, tokens.size()); // string + EOF

        assertEquals(STRING, tokens.get(0).type);
        assertEquals("\"line1\nline2\"", tokens.get(0).lexeme);
        assertEquals("line1\nline2", tokens.get(0).literal);

        // Check that line number is tracked correctly
        assertEquals(2, tokens.get(0).line); // String ends on line 2
    }

    @Test
    void testKeywordVsIdentifier() {
        scanner = new Scanner("var variable");
        List<Token> tokens = scanner.scanTokens();

        assertEquals(3, tokens.size()); // var, variable, EOF

        assertEquals(VAR, tokens.get(0).type);
        assertEquals("var", tokens.get(0).lexeme);

        assertEquals(IDENTIFIER, tokens.get(1).type);
        assertEquals("variable", tokens.get(1).lexeme);

        assertEquals(EOF, tokens.get(2).type);
    }

    @Test
    void testNumberWithTrailingDot() {
        scanner = new Scanner("123.");
        List<Token> tokens = scanner.scanTokens();

        assertEquals(3, tokens.size()); // number, dot, EOF

        assertEquals(NUMBER, tokens.get(0).type);
        assertEquals("123", tokens.get(0).lexeme);
        assertEquals(123.0, tokens.get(0).literal);

        assertEquals(DOT, tokens.get(1).type);
        assertEquals(EOF, tokens.get(2).type);
    }

    @Test
    void testComplexExpression() {
        scanner = new Scanner("(a + b) * c / d - e == f");
        List<Token> tokens = scanner.scanTokens();

        assertEquals(14, tokens.size()); // 13 tokens + EOF

        assertEquals(LEFT_PAREN, tokens.get(0).type);
        assertEquals(IDENTIFIER, tokens.get(1).type);
        assertEquals("a", tokens.get(1).lexeme);
        assertEquals(PLUS, tokens.get(2).type);
        assertEquals(IDENTIFIER, tokens.get(3).type);
        assertEquals("b", tokens.get(3).lexeme);
        assertEquals(RIGHT_PAREN, tokens.get(4).type);
        assertEquals(STAR, tokens.get(5).type);
        assertEquals(IDENTIFIER, tokens.get(6).type);
        assertEquals("c", tokens.get(6).lexeme);
        assertEquals(SLASH, tokens.get(7).type);
        assertEquals(IDENTIFIER, tokens.get(8).type);
        assertEquals("d", tokens.get(8).lexeme);
        assertEquals(MINUS, tokens.get(9).type);
        assertEquals(IDENTIFIER, tokens.get(10).type);
        assertEquals("e", tokens.get(10).lexeme);
        assertEquals(EQUAL_EQUAL, tokens.get(11).type);
        assertEquals(IDENTIFIER, tokens.get(12).type);
        assertEquals("f", tokens.get(12).lexeme);
        assertEquals(EOF, tokens.get(13).type);
    }
}