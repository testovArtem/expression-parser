package expression;

/**
 * Лексическая единица (токен) математического выражения.
 *
 * @author Student
 * @version 1.0
 */
public class Token {

    /** Тип токена. */
    private final TokenType type;

    /** Текстовое значение токена. */
    private final String value;

    /**
     * Создаёт токен с указанным типом и значением.
     *
     * @param type  тип токена
     * @param value текстовое значение
     */
    public Token(TokenType type, String value) {
        this.type = type;
        this.value = value;
    }

    /**
     * Возвращает тип токена.
     *
     * @return тип токена
     */
    public TokenType getType() {
        return type;
    }

    /**
     * Возвращает текстовое значение токена.
     *
     * @return значение токена
     */
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return type + "(" + value + ")";
    }
}
