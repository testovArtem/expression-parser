package expression;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Unit-тесты для лексера, парсера и вычислителя выражений.
 *
 * @author Student
 * @version 1.0
 */
public class ExpressionTest {

    private double eval(String expr) {
        return eval(expr, new HashMap<>());
    }

    private double eval(String expr, Map<String, Double> vars) {
        List<Token> tokens = new Lexer(expr).tokenize();
        return new Parser(tokens, vars).parse();
    }

    // === Базовые числа ===

    @Test
    public void testInteger() {
        assertEquals(42.0, eval("42"), 1e-9);
    }

    @Test
    public void testDecimal() {
        assertEquals(3.14, eval("3.14"), 1e-9);
    }

    // === Арифметические операции ===

    @Test
    public void testAddition() {
        assertEquals(5.0, eval("2 + 3"), 1e-9);
    }

    @Test
    public void testSubtraction() {
        assertEquals(7.0, eval("10 - 3"), 1e-9);
    }

    @Test
    public void testMultiplication() {
        assertEquals(12.0, eval("3 * 4"), 1e-9);
    }

    @Test
    public void testDivision() {
        assertEquals(2.5, eval("5 / 2"), 1e-9);
    }

    @Test
    public void testPower() {
        assertEquals(8.0, eval("2 ^ 3"), 1e-9);
    }

    // === Приоритет операций ===

    @Test
    public void testPrecedence() {
        assertEquals(14.0, eval("2 + 3 * 4"), 1e-9);
    }

    @Test
    public void testPrecedenceWithParens() {
        assertEquals(20.0, eval("(2 + 3) * 4"), 1e-9);
    }

    @Test
    public void testComplexExpression() {
        assertEquals(10.0, eval("2 + 3 * 4 - 8 / 2"), 1e-9);
    }

    @Test
    public void testNestedParens() {
        assertEquals(6.0, eval("((1 + 2) * (3 - 1))"), 1e-9);
    }

    @Test
    public void testPowerPrecedence() {
        assertEquals(512.0, eval("2 ^ 3 ^ 2"), 1e-9); // правоассоциативно: 2^(3^2)=2^9=512
    }

    // === Унарные операторы ===

    @Test
    public void testUnaryMinus() {
        assertEquals(-5.0, eval("-5"), 1e-9);
    }

    @Test
    public void testUnaryPlus() {
        assertEquals(5.0, eval("+5"), 1e-9);
    }

    @Test
    public void testUnaryMinusInExpression() {
        assertEquals(-2.0, eval("3 + -5"), 1e-9);
    }

    @Test
    public void testDoubleNegation() {
        assertEquals(5.0, eval("--5"), 1e-9);
    }

    // === Функции ===

    @Test
    public void testSin() {
        assertEquals(0.0, eval("sin(0)"), 1e-9);
    }

    @Test
    public void testCos() {
        assertEquals(1.0, eval("cos(0)"), 1e-9);
    }

    @Test
    public void testSqrt() {
        assertEquals(4.0, eval("sqrt(16)"), 1e-9);
    }

    @Test
    public void testAbs() {
        assertEquals(5.0, eval("abs(-5)"), 1e-9);
    }

    @Test
    public void testLog() {
        assertEquals(2.0, eval("log(100)"), 1e-9);
    }

    @Test
    public void testLn() {
        assertEquals(1.0, eval("ln(2.718281828459045)"), 1e-6);
    }

    @Test
    public void testFunctionWithExpression() {
        assertEquals(5.0, eval("sqrt(9 + 16)"), 1e-9);
    }

    @Test
    public void testNestedFunctions() {
        assertEquals(1.0, eval("abs(sin(0) - 1) "), 1e-9);
    }

    // === Переменные ===

    @Test
    public void testVariable() {
        Map<String, Double> vars = new HashMap<>();
        vars.put("x", 5.0);
        assertEquals(5.0, eval("x", vars), 1e-9);
    }

    @Test
    public void testVariableExpression() {
        Map<String, Double> vars = new HashMap<>();
        vars.put("x", 3.0);
        vars.put("y", 4.0);
        assertEquals(7.0, eval("x + y", vars), 1e-9);
    }

    @Test
    public void testVariableWithFunction() {
        Map<String, Double> vars = new HashMap<>();
        vars.put("x", 25.0);
        assertEquals(5.0, eval("sqrt(x)", vars), 1e-9);
    }

    @Test
    public void testExtractVariables() {
        List<Token> tokens = new Lexer("x + sin(y) * z").tokenize();
        Set<String> vars = Parser.extractVariables(tokens);
        assertTrue(vars.contains("x"));
        assertTrue(vars.contains("y"));
        assertTrue(vars.contains("z"));
        assertFalse(vars.contains("sin"));
        assertEquals(3, vars.size());
    }

    @Test
    public void testNoVariables() {
        List<Token> tokens = new Lexer("2 + 3 * sin(0)").tokenize();
        Set<String> vars = Parser.extractVariables(tokens);
        assertTrue(vars.isEmpty());
    }

    // === Ошибки ===

    @Test(expected = ExpressionException.class)
    public void testDivisionByZero() {
        eval("5 / 0");
    }

    @Test(expected = ExpressionException.class)
    public void testSqrtNegative() {
        eval("sqrt(-1)");
    }

    @Test(expected = ExpressionException.class)
    public void testLogNegative() {
        eval("log(-5)");
    }

    @Test(expected = ExpressionException.class)
    public void testUnknownVariable() {
        eval("x + 1");
    }

    @Test(expected = ExpressionException.class)
    public void testInvalidCharacter() {
        eval("2 & 3");
    }

    @Test(expected = ExpressionException.class)
    public void testUnmatchedParen() {
        eval("(2 + 3");
    }

    @Test(expected = ExpressionException.class)
    public void testExtraParen() {
        eval("2 + 3)");
    }

    @Test(expected = ExpressionException.class)
    public void testEmptyExpression() {
        eval("");
    }

    @Test(expected = ExpressionException.class)
    public void testEmptyParens() {
        eval("()");
    }

    @Test(expected = ExpressionException.class)
    public void testMissingOperand() {
        eval("2 + * 3");
    }

    // === Лексер ===

    @Test
    public void testLexerTokenCount() {
        List<Token> tokens = new Lexer("2 + 3").tokenize();
        assertEquals(4, tokens.size()); // NUMBER, OPERATOR, NUMBER, EOF
    }

    @Test
    public void testLexerTypes() {
        List<Token> tokens = new Lexer("x * (2 + 3)").tokenize();
        assertEquals(TokenType.IDENTIFIER, tokens.get(0).getType());
        assertEquals(TokenType.OPERATOR, tokens.get(1).getType());
        assertEquals(TokenType.LPAREN, tokens.get(2).getType());
        assertEquals(TokenType.NUMBER, tokens.get(3).getType());
        assertEquals(TokenType.OPERATOR, tokens.get(4).getType());
        assertEquals(TokenType.NUMBER, tokens.get(5).getType());
        assertEquals(TokenType.RPAREN, tokens.get(6).getType());
        assertEquals(TokenType.EOF, tokens.get(7).getType());
    }
}
