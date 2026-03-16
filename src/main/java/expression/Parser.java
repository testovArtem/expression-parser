package expression;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashSet;

/**
 * Синтаксический анализатор и вычислитель математических выражений.
 * Использует метод рекурсивного спуска.
 * <p>
 * Грамматика (от низшего приоритета к высшему):
 * <pre>
 *   expression = term (('+' | '-') term)*
 *   term       = power (('*' | '/') power)*
 *   power      = unary ('^' unary)*
 *   unary      = ('+' | '-') unary | atom
 *   atom       = NUMBER | IDENTIFIER | function '(' expression ')' | '(' expression ')'
 * </pre>
 * <p>
 * Поддерживаемые функции: sin, cos, tan, asin, acos, atan, sqrt, abs, log (log10), ln.
 *
 * @author Student
 * @version 1.0
 */
public class Parser {

    /** Список токенов для разбора. */
    private final List<Token> tokens;

    /** Текущая позиция в списке токенов. */
    private int pos;

    /** Значения переменных. */
    private final Map<String, Double> variables;

    /** Набор поддерживаемых функций. */
    private static final Set<String> FUNCTIONS = Set.of(
            "sin", "cos", "tan", "asin", "acos", "atan",
            "sqrt", "abs", "log", "ln"
    );

    /**
     * Создаёт парсер для указанного списка токенов.
     *
     * @param tokens    список токенов
     * @param variables карта переменных и их значений
     */
    public Parser(List<Token> tokens, Map<String, Double> variables) {
        this.tokens = tokens;
        this.pos = 0;
        this.variables = variables;
    }

    /**
     * Вычисляет значение выражения.
     *
     * @return результат вычисления
     * @throws ExpressionException если выражение содержит синтаксическую ошибку
     */
    public double parse() {
        double result = parseExpression();
        if (current().getType() != TokenType.EOF) {
            throw new ExpressionException("Неожиданный токен: " + current().getValue());
        }
        return result;
    }

    /**
     * Извлекает имена всех переменных из списка токенов.
     * Идентификаторы, совпадающие с именами функций, игнорируются.
     *
     * @param tokens список токенов
     * @return множество имён переменных (в порядке появления)
     */
    public static Set<String> extractVariables(List<Token> tokens) {
        Set<String> vars = new LinkedHashSet<>();
        for (int i = 0; i < tokens.size(); i++) {
            Token t = tokens.get(i);
            if (t.getType() == TokenType.IDENTIFIER && !FUNCTIONS.contains(t.getValue())) {
                vars.add(t.getValue());
            }
        }
        return vars;
    }

    private Token current() {
        return tokens.get(pos);
    }

    private Token consume() {
        Token t = tokens.get(pos);
        pos++;
        return t;
    }

    private Token expect(TokenType type) {
        Token t = current();
        if (t.getType() != type) {
            throw new ExpressionException("Ожидался " + type + ", получен " + t);
        }
        return consume();
    }

    /**
     * expression = term (('+' | '-') term)*
     */
    private double parseExpression() {
        double result = parseTerm();
        while (current().getType() == TokenType.OPERATOR
                && (current().getValue().equals("+") || current().getValue().equals("-"))) {
            String op = consume().getValue();
            double right = parseTerm();
            if (op.equals("+")) {
                result += right;
            } else {
                result -= right;
            }
        }
        return result;
    }

    /**
     * term = power (('*' | '/') power)*
     */
    private double parseTerm() {
        double result = parsePower();
        while (current().getType() == TokenType.OPERATOR
                && (current().getValue().equals("*") || current().getValue().equals("/"))) {
            String op = consume().getValue();
            double right = parsePower();
            if (op.equals("*")) {
                result *= right;
            } else {
                if (right == 0) {
                    throw new ExpressionException("Деление на ноль");
                }
                result /= right;
            }
        }
        return result;
    }

    /**
     * power = unary ('^' unary)*
     * Правоассоциативное возведение в степень.
     */
    private double parsePower() {
        double base = parseUnary();
        if (current().getType() == TokenType.OPERATOR && current().getValue().equals("^")) {
            consume();
            double exp = parsePower();
            return Math.pow(base, exp);
        }
        return base;
    }

    /**
     * unary = ('+' | '-') unary | atom
     */
    private double parseUnary() {
        if (current().getType() == TokenType.OPERATOR && current().getValue().equals("-")) {
            consume();
            return -parseUnary();
        }
        if (current().getType() == TokenType.OPERATOR && current().getValue().equals("+")) {
            consume();
            return parseUnary();
        }
        return parseAtom();
    }

    /**
     * atom = NUMBER | IDENTIFIER | function '(' expression ')' | '(' expression ')'
     */
    private double parseAtom() {
        Token t = current();

        if (t.getType() == TokenType.NUMBER) {
            consume();
            return Double.parseDouble(t.getValue());
        }

        if (t.getType() == TokenType.IDENTIFIER) {
            String name = t.getValue();
            consume();

            if (FUNCTIONS.contains(name)) {
                expect(TokenType.LPAREN);
                double arg = parseExpression();
                expect(TokenType.RPAREN);
                return applyFunction(name, arg);
            }

            if (!variables.containsKey(name)) {
                throw new ExpressionException("Неизвестная переменная: " + name);
            }
            return variables.get(name);
        }

        if (t.getType() == TokenType.LPAREN) {
            consume();
            double result = parseExpression();
            expect(TokenType.RPAREN);
            return result;
        }

        throw new ExpressionException("Неожиданный токен: " + t);
    }

    /**
     * Применяет математическую функцию к аргументу.
     *
     * @param name имя функции
     * @param arg  аргумент
     * @return результат вычисления функции
     * @throws ExpressionException если функция неизвестна или аргумент недопустим
     */
    private double applyFunction(String name, double arg) {
        switch (name) {
            case "sin":   return Math.sin(arg);
            case "cos":   return Math.cos(arg);
            case "tan":   return Math.tan(arg);
            case "asin":  return Math.asin(arg);
            case "acos":  return Math.acos(arg);
            case "atan":  return Math.atan(arg);
            case "sqrt":
                if (arg < 0) {
                    throw new ExpressionException("Квадратный корень из отрицательного числа");
                }
                return Math.sqrt(arg);
            case "abs":   return Math.abs(arg);
            case "log":
                if (arg <= 0) {
                    throw new ExpressionException("Логарифм от неположительного числа");
                }
                return Math.log10(arg);
            case "ln":
                if (arg <= 0) {
                    throw new ExpressionException("Логарифм от неположительного числа");
                }
                return Math.log(arg);
            default:
                throw new ExpressionException("Неизвестная функция: " + name);
        }
    }
}
