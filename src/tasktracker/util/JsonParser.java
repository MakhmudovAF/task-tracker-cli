package tasktracker.util;

import tasktracker.exception.JsonParseException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class JsonParser {

    private static final int MAX_DEPTH = 128;

    private final String json;

    private int position;

    private int depth;

    public JsonParser(String json) {
        this.json = Objects.requireNonNull(json, "JSON не должен быть null");
    }

    public Object parse() {
        position = 0;
        depth = 0;

        Object result = parseValue();

        skipWhitespace();

        if (hasNext()) {
            throw error("Обнаружены лишние символы после JSON");
        }

        return result;
    }

    private Object parseValue() {
        skipWhitespace();

        if (depth >= MAX_DEPTH) {
            throw error("Превышена максимальная глубина вложенности JSON");
        }

        depth++;

        try {
            char ch = peek();

            return switch (ch) {
                case '{' -> parseObject();
                case '[' -> parseArray();
                case '"' -> parseString();
                case 't' -> parseLiteral("true", true);
                case 'f' -> parseLiteral("false", false);
                case 'n' -> parseLiteral("null", null);

                default -> {
                    if (ch == '-' || isDigit(ch)) {
                        yield parseNumber();
                    }

                    throw error("Неожиданный символ: " + ch);
                }
            };
        } finally {
            depth--;
        }
    }

    private Map<String, Object> parseObject() {
        Map<String, Object> result = new LinkedHashMap<>();

        expect('{');

        skipWhitespace();

        if (match('}')) {
            return result;
        }

        while (true) {
            skipWhitespace();

            String key = parseString();

            skipWhitespace();

            expect(':');

            Object value = parseValue();

            if (result.containsKey(key)) {
                throw error("Повторяющийся ключ: " + key);
            }

            result.put(key, value);

            skipWhitespace();

            if (match('}')) {
                return result;
            }

            expect(',');
        }
    }

    private List<Object> parseArray() {
        List<Object> result = new ArrayList<>();

        expect('[');

        skipWhitespace();

        if (match(']')) {
            return result;
        }

        while (true) {
            result.add(parseValue());

            skipWhitespace();

            if (match(']')) {
                return result;
            }

            expect(',');
        }
    }

    private String parseString() {
        expect('"');

        StringBuilder result = new StringBuilder();

        while (hasNext()) {
            char ch = next();

            if (ch == '"') {
                return result.toString();
            }

            if (ch == '\\') {
                result.append(parseEscape());
            } else {
                if (ch < 0x20) {
                    throw error("Недопустимый управляющий символ");
                }

                result.append(ch);
            }
        }

        throw error("Незакрытая строка");
    }

    private char parseEscape() {
        char ch = next();

        return switch (ch) {
            case '"' -> '"';
            case '\\' -> '\\';
            case '/' -> '/';
            case 'n' -> '\n';
            case 'r' -> '\r';
            case 't' -> '\t';
            case 'b' -> '\b';
            case 'f' -> '\f';
            case 'u' -> parseUnicode();

            default -> throw error("Некорректная escape-последовательность: " + ch);
        };
    }

    private char parseUnicode() {
        int value = 0;

        for (int i = 0; i < 4; i++) {
            char ch = next();

            int digit;

            if (ch >= '0' && ch <= '9') {
                digit = ch - '0';
            } else if (ch >= 'a' && ch <= 'f') {
                digit = ch - 'a' + 10;
            } else if (ch >= 'A' && ch <= 'F') {
                digit = ch - 'A' + 10;
            } else {
                throw error("Некорректная Unicode-последовательность");
            }

            value = value * 16 + digit;
        }

        return (char) value;
    }

    private Number parseNumber() {
        int start = position;

        match('-');

        if (match('0')) {
            if (hasNext() && isDigit(peek())) {
                throw error("Число не может содержать ведущие нули");
            }
        } else {
            readDigits();
        }

        boolean decimal = false;

        if (match('.')) {
            decimal = true;

            readDigits();
        }

        if (match('e') || match('E')) {
            decimal = true;

            if (!match('+')) {
                match('-');
            }

            readDigits();
        }

        String number = json.substring(start, position);

        try {
            if (decimal) {
                return new BigDecimal(number);
            }

            return Long.parseLong(number);
        } catch (NumberFormatException e) {
            throw new JsonParseException(
                    "Некорректное число или число вне поддерживаемого диапазона: " + number,
                    e
            );
        }
    }

    private void readDigits() {
        int start = position;

        while (hasNext() && isDigit(json.charAt(position))) {
            position++;
        }

        if (position == start) {
            throw error("Ожидалась цифра");
        }
    }

    private Object parseLiteral(String literal, Object value) {
        if (!json.startsWith(literal, position)) {
            throw error("Ожидалось значение: " + literal);
        }

        position += literal.length();

        return value;
    }

    private void skipWhitespace() {
        while (hasNext()) {
            char ch = json.charAt(position);

            if (ch == ' ' || ch == '\n' || ch == '\r' || ch == '\t') {
                position++;
            } else {
                break;
            }
        }
    }

    private boolean hasNext() {
        return position < json.length();
    }

    private char peek() {
        if (!hasNext()) {
            throw error("Неожиданный конец JSON");
        }

        return json.charAt(position);
    }

    private char next() {
        char ch = peek();

        position++;

        return ch;
    }

    private boolean match(char expected) {
        if (hasNext() && json.charAt(position) == expected) {
            position++;

            return true;
        }

        return false;
    }

    private void expect(char expected) {
        if (!match(expected)) {
            throw error("Ожидался символ: " + expected);
        }
    }

    private static boolean isDigit(char ch) {
        return ch >= '0' && ch <= '9';
    }

    private JsonParseException error(String message) {
        return new JsonParseException(message + " (позиция: " + position + ")");
    }
}