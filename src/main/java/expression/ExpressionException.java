package expression;

/**
 * Исключение, возникающее при ошибке в математическом выражении.
 * Может означать синтаксическую ошибку, недопустимый символ,
 * деление на ноль, неизвестную функцию и т.п.
 *
 * @author Student
 * @version 1.0
 */
public class ExpressionException extends RuntimeException {

    /**
     * Создаёт исключение с указанным сообщением.
     *
     * @param message описание ошибки
     */
    public ExpressionException(String message) {
        super(message);
    }
}
