package expression;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

/**
 * Точка входа — интерактивный калькулятор математических выражений.
 * <p>
 * Поддерживает числа, операторы (+, -, *, /, ^), скобки,
 * переменные и функции (sin, cos, tan, asin, acos, atan, sqrt, abs, log, ln).
 * Если в выражении есть переменные, их значения запрашиваются у пользователя.
 *
 * @author Student
 * @version 1.0
 */
public class Main {

    /**
     * Точка входа в программу.
     *
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Калькулятор выражений");
        System.out.println("Поддерживаются: +, -, *, /, ^, скобки");
        System.out.println("Функции: sin, cos, tan, asin, acos, atan, sqrt, abs, log, ln");
        System.out.println("Переменные: любые имена (x, y, abc...)");
        System.out.println("Введите 'exit' для выхода.");
        System.out.println();

        while (true) {
            System.out.print("Выражение: ");
            String line = scanner.nextLine().trim();

            if (line.equalsIgnoreCase("exit")) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }

            try {
                Lexer lexer = new Lexer(line);
                List<Token> tokens = lexer.tokenize();

                Set<String> varNames = Parser.extractVariables(tokens);
                Map<String, Double> variables = new HashMap<>();

                for (String var : varNames) {
                    System.out.print("Введите значение " + var + " = ");
                    String val = scanner.nextLine().trim();
                    try {
                        variables.put(var, Double.parseDouble(val));
                    } catch (NumberFormatException e) {
                        throw new ExpressionException("Некорректное значение для переменной " + var + ": " + val);
                    }
                }

                Parser parser = new Parser(tokens, variables);
                double result = parser.parse();

                if (result == (long) result) {
                    System.out.println("Результат: " + (long) result);
                } else {
                    System.out.println("Результат: " + result);
                }

            } catch (ExpressionException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }

            System.out.println();
        }

        System.out.println("Завершение работы.");
        scanner.close();
    }
}
