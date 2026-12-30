package app.eightsix.extension.gboard.calculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The calculation at the end of a text, such as "12*8", and its result. */
final class Calculation {
    static final int LONGEST = 100;

    private static final MathContext PRECISION = new MathContext(12, RoundingMode.HALF_UP);
    private static final int MOST_DIGITS = 20;
    private static final int LARGEST_EXPONENT = 999;

    private static final Pattern AT_END = Pattern.compile("[0-9.,()+*/^%√ ×÷−x-]*[0-9)%] ?=? ?$");
    /** A date, a telephone number, a postal code and a number with a zero before it are not calculations. */
    private static final Pattern NOT_A_CALCULATION = Pattern.compile(
            "\\d+([-/])\\d+(\\1\\d+)+|0\\d+[-/].*|\\d+[-/]0\\d.*|\\d{4,5}-\\d{3,4}|0x.*");
    private static final Pattern NUMBER = Pattern.compile("[.,]?\\d[\\d.,]*");

    /** The part of the text that the calculation uses, without the spaces around it. */
    final String text;
    final String result;

    private Calculation(String text, String result) {
        this.text = text;
        this.result = result;
    }

    /** Returns null if the text does not end with a complete calculation. */
    static Calculation find(CharSequence before, char decimalSeparator) {
        String all = before.toString();
        Matcher matcher = AT_END.matcher(all);
        if (!matcher.find()) return null;

        int start = matcher.start();
        while (start < all.length() && " ,.%)=".indexOf(all.charAt(start)) >= 0) start++;
        // The start can be missing, or be a part of a word such as "v1-2".
        if (start == 0 && all.length() >= LONGEST) return null;
        if (start > 0 && start == matcher.start() && !Character.isWhitespace(all.charAt(start - 1))) return null;

        String text = all.substring(start);
        String expression = text.replaceFirst(" ?=? ?$", "");
        if (NOT_A_CALCULATION.matcher(expression).matches()) return null;
        try {
            Parser parser = new Parser(expression, decimalSeparator);
            BigDecimal value = parser.parse();
            if (!parser.hasOperator) return null;
            value = value.stripTrailingZeros();
            // A whole number keeps all of its digits.
            if (value.scale() > 0) value = value.round(PRECISION).stripTrailingZeros();
            String result = value.toPlainString();
            if (result.length() > MOST_DIGITS) return null;
            return new Calculation(text, result.replace('.', parser.decimalSeparator));
        } catch (ArithmeticException | NumberFormatException exception) {
            // The user is not at the end of the calculation, or divides by zero.
            return null;
        }
    }

    String withResult() {
        String expression = text.replaceFirst(" ?=? ?$", "");
        return expression + (expression.indexOf(' ') < 0 ? "=" : " = ") + result;
    }

    private static final class Parser {
        private final String text;
        private int position;
        private boolean isPercentage;
        boolean hasOperator;
        /** The one of the first number with decimals, or the one of the phone. */
        char decimalSeparator;

        Parser(String text, char decimalSeparator) {
            this.text = text;
            this.decimalSeparator = decimalSeparator;
        }

        BigDecimal parse() {
            BigDecimal value = sum();
            if (position < text.length()) throw new NumberFormatException("Text after the calculation");
            return value;
        }

        private BigDecimal sum() {
            BigDecimal left = product();
            while (true) {
                boolean isPlus = take("+");
                if (!isPlus && !take("-−")) return left;
                hasOperator = true;
                isPercentage = false;
                BigDecimal right = product();
                // 200 + 10% is 220.
                if (isPercentage) right = right.multiply(left);
                isPercentage = false;
                left = isPlus ? left.add(right) : left.subtract(right);
            }
        }

        private BigDecimal product() {
            BigDecimal left = power();
            while (true) {
                boolean isTimes = take("*×x");
                if (!isTimes && !take("/÷")) return left;
                hasOperator = true;
                BigDecimal right = power();
                isPercentage = false;
                left = isTimes ? left.multiply(right) : left.divide(right, MathContext.DECIMAL128);
            }
        }

        private BigDecimal power() {
            if (take("-−")) return power().negate();
            BigDecimal base = value();
            if (!take("^")) return base;
            hasOperator = true;
            BigDecimal exponent = power();
            isPercentage = false;
            if (exponent.abs().intValue() > LARGEST_EXPONENT) throw new ArithmeticException("The exponent is too large");
            try {
                return base.pow(exponent.intValueExact(), MathContext.DECIMAL128);
            } catch (ArithmeticException exception) {
                return rounded(Math.pow(base.doubleValue(), exponent.doubleValue()));
            }
        }

        private BigDecimal value() {
            BigDecimal value;
            if (take("√")) {
                hasOperator = true;
                value = rounded(Math.sqrt(value().doubleValue()));
            } else if (take("(")) {
                value = sum();
                if (!take(")")) throw new NumberFormatException("No closing parenthesis");
            } else {
                value = number();
            }
            isPercentage = take("%");
            return isPercentage ? value.movePointLeft(2) : value;
        }

        private BigDecimal number() {
            skipSpaces();
            Matcher matcher = NUMBER.matcher(text).region(position, text.length());
            if (!matcher.lookingAt()) throw new NumberFormatException("No number");
            position = matcher.end();
            String number = matcher.group();
            int decimals = decimals(number);
            if (decimals < 0) return new BigDecimal(number.replaceAll("[.,]", ""));
            decimalSeparator = number.charAt(decimals);
            return new BigDecimal(number.substring(0, decimals).replaceAll("[.,]", "")
                    + "." + number.substring(decimals + 1));
        }

        /** Returns the position of the decimal separator, or -1. "1.200" is a different number in each country. */
        private int decimals(String number) {
            int last = Math.max(number.lastIndexOf('.'), number.lastIndexOf(','));
            if (last < 0) return -1;
            char separator = number.charAt(last);
            char other = separator == '.' ? ',' : '.';
            boolean isGrouped = number.matches("[1-9]\\d{0,2}([.,]\\d{3})+");
            if (number.indexOf(separator) != last) {
                if (isGrouped && number.indexOf(other) < 0) return -1;
                throw new NumberFormatException("Two decimal separators");
            }
            return isGrouped && number.indexOf(other) < 0 && separator != decimalSeparator ? -1 : last;
        }

        /** Rounds away the error of the floating point. */
        private static BigDecimal rounded(double value) {
            return new BigDecimal(value, new MathContext(15));
        }

        private boolean take(String characters) {
            skipSpaces();
            if (position == text.length() || characters.indexOf(text.charAt(position)) < 0) return false;
            position++;
            return true;
        }

        private void skipSpaces() {
            while (position < text.length() && text.charAt(position) == ' ') position++;
        }
    }
}
