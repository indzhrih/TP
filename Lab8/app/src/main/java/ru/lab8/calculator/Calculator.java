package ru.lab8.calculator;

public final class Calculator {
    private Calculator() { }

    public static double parse(String text, String name) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Введите число " + name + ".");
        }
        final double value;
        try {
            value = Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Поле " + name + ": введите корректное число.");
        }
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Поле " + name + ": число должно быть конечным.");
        }
        return value;
    }

    public static Result calculate(double a, double b, double c, double d,
                                   boolean positiveOnly) {
        if (!Double.isFinite(a) || !Double.isFinite(b)
                || !Double.isFinite(c) || !Double.isFinite(d)) {
            throw new IllegalArgumentException("Введите конечные числа.");
        }
        if (a == 0) throw new IllegalArgumentException("Деление на ноль: a = 0.");
        if (b == d) throw new IllegalArgumentException("Деление на ноль: b − d = 0.");
        if (c == 0 || d == 0) {
            throw new IllegalArgumentException("Деление на ноль: знаменатель равен 0 (c или d = 0).");
        }
        if (positiveOnly && (a <= 0 || b <= 0 || c <= 0 || d <= 0)) {
            throw new IllegalArgumentException("В этом режиме допустимы только положительные числа.");
        }

        double numerator = 3 * c + b / a;
        double difference = b - d;
        double product = c * d;
        if (!Double.isFinite(numerator) || !Double.isFinite(difference)
                || !Double.isFinite(product)) {
            throw new IllegalArgumentException("Слишком большие числа для вычисления.");
        }
        double denominator = product / difference;
        if (denominator == 0) {
            throw new IllegalArgumentException("Знаменатель округлился до нуля. Измените числа.");
        }
        double y = numerator / denominator;
        if (!Double.isFinite(denominator) || !Double.isFinite(y)) {
            throw new IllegalArgumentException("Результат выходит за диапазон типа double.");
        }
        return new Result(numerator, denominator, y);
    }

    public static final class Result {
        public final double numerator;
        public final double denominator;
        public final double y;

        private Result(double numerator, double denominator, double y) {
            this.numerator = numerator;
            this.denominator = denominator;
            this.y = y;
        }
    }
}
