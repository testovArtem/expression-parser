package expression;

import java.util.ArrayList;
import java.util.List;

/**
 * Лексический анализатор математических выражений.
 * Разбивает входную строку на последовательность токенов.
 * <p>
 * Поддерживает: целые и дробные числа, операторы (+, -, *, /, ^),
 * скобки, идентификаторы (переменные и имена функций).
 *
 * @author Student
 * @version 1.0
 */
public class Lexer {

    /** Исходная строка выражения. */
    private final String input;

    /** Текущая позиция в строке. */
    private int pos;

    /**
     * Создаёт лексер для указанной строки.
     *
     * @param input строка с математическим выражением
     */
    public Lexer(String input) {
        this.input = input;
        this.pos = 0;
    }

    /**
     * Выполняет лексический анализ и возвращает список токенов.
     * Последний токен всегда имеет тип {@link TokenType#EOF}.
     *
     * @return список токенов
     * @throws ExpressionException если встречен недопустимый символ
     */
    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (pos < input.length()) {
            char c = input.charAt(pos);

            if (Character.isWhitespace(c)) {
                pos++;
                continue;
            }

            if (Character.isDigit(c) || c == '.') {
                tokens.add(readNumber());
            } else if (Character.isLetter(c) || c == '_') {
                tokens.add(readIdentifier());
            } else if (c == '+' || c == '-' || c == '*' || c == '/' || c == '^') {
                tokens.add(new Token(TokenType.OPERATOR, String.valueOf(c)));
                pos++;
            } else if (c == '(') {
                tokens.add(new Token(TokenType.LPAREN, "("));
                pos++;
            } else if (c == ')') {
                tokens.add(new Token(TokenType.RPAREN, ")"));
                pos++;
            } else {
                throw new ExpressionException("Недопустимый символ '" + c + "' на позиции " + pos);
            }
        }

        tokens.add(new Token(TokenType.EOF, ""));
        return tokens;
    }

    /**
     * Считывает числовой литерал (целый или дробный).
     *
     * @return токен с типом {@link TokenType#NUMBER}
     * @throws ExpressionException если формат числа некорректен
     */
    private Token readNumber() {
        int start = pos;
        boolean hasDot = false;

        while (pos < input.length()) {
            char c = input.charAt(pos);
            if (Character.isDigit(c)) {
                pos++;
            } else if (c == '.' && !hasDot) {
                hasDot = true;
                pos++;
            } else {
                break;
            }
        }

        String number = input.substring(start, pos);
        if (number.equals(".")) {
            throw new ExpressionException("Некорректное число на позиции " + start);
        }
        return new Token(TokenType.NUMBER, number);
    }

    /**
     * Считывает идентификатор (имя переменной или функции).
     *
     * @return токен с типом {@link TokenType#IDENTIFIER}
     */
    private Token readIdentifier() {
        int start = pos;
        while (pos < input.length() && (Character.isLetterOrDigit(input.charAt(pos)) || input.charAt(pos) == '_')) {
            pos++;
        }
        return new Token(TokenType.IDENTIFIER, input.substring(start, pos));
    }
}
