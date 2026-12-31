package com.lethinhyennhi.utils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Logic of the pocket calculator, kept apart from the Activity so it can be unit tested.
 * The expression is stored as numbers and operators: numbers.get(0) operators.get(0) numbers.get(1) ...
 * Multiplication and division are done before addition and subtraction.
 */
public class CalculatorEngine implements Serializable {

    public static final char PLUS = '+';
    public static final char MINUS = '-';
    public static final char MULTIPLY = '×';
    public static final char DIVIDE = '÷';

    public enum Error { NONE, DIVIDE_BY_ZERO, NEGATIVE_ROOT, OVERFLOW }

    private static final int MAX_DIGITS = 15;
    private static final int MAX_EXPONENT = 300;
    private static final MathContext PRECISION = MathContext.DECIMAL64;
    private static final MathContext DISPLAY_PRECISION = new MathContext(12, RoundingMode.HALF_UP);

    /** One number: typed digit by digit (value == null) or produced by a calculation. */
    private static class Entry implements Serializable {
        final String text;
        final BigDecimal value;

        Entry(String text) {
            this.text = text;
            this.value = null;
        }

        Entry(BigDecimal value) {
            this.text = format(value);
            this.value = value;
        }

        BigDecimal toNumber() {
            if (value != null) return value;
            return text.equals("-") || text.equals("-0.") ? BigDecimal.ZERO : new BigDecimal(text);
        }
    }

    private static class CalculatorException extends RuntimeException {
        final Error error;

        CalculatorException(Error error) {
            this.error = error;
        }
    }

    private final ArrayList<Entry> numbers = new ArrayList<>();
    private final ArrayList<Character> operators = new ArrayList<>();
    private String history = "";
    private boolean showingResult = false;
    private Error error = Error.NONE;
    private BigDecimal memory = null;

    // ---------------------------------------------------------------- typing

    public void inputDigit(char digit) {
        startNewIfFinished();
        Entry current = current();
        if (current == null || current.value != null) {
            setCurrent(new Entry(String.valueOf(digit)));
            return;
        }
        String text = current.text;
        if (text.equals("0")) text = "";
        else if (text.equals("-0")) text = "-";
        if (text.replaceAll("[^0-9]", "").length() >= MAX_DIGITS) return;
        setCurrent(new Entry(text + digit));
    }

    public void inputDecimalPoint() {
        startNewIfFinished();
        Entry current = current();
        if (current == null || current.value != null) {
            setCurrent(new Entry("0."));
        } else if (!current.text.contains(".")) {
            setCurrent(new Entry(current.text + "."));
        }
    }

    public void inputOperator(char operator) {
        clearIfError();
        showingResult = false;
        history = "";
        if (numbers.isEmpty()) numbers.add(new Entry("0"));
        if (current() == null) {
            // two operators in a row: keep the last one
            operators.set(operators.size() - 1, operator);
        } else {
            operators.add(operator);
        }
    }

    // --------------------------------------------------------------- editing

    /** C: clears the whole expression. The memory is kept. */
    public void clearAll() {
        numbers.clear();
        operators.clear();
        history = "";
        showingResult = false;
        error = Error.NONE;
    }

    /** CE: clears only the number being typed. */
    public void clearEntry() {
        if (error != Error.NONE || showingResult) {
            clearAll();
        } else if (current() != null) {
            numbers.remove(numbers.size() - 1);
        }
    }

    /** Del: removes the last digit or the last operator. Does nothing when there is nothing left. */
    public void backspace() {
        clearIfError();
        history = "";
        showingResult = false;
        if (numbers.isEmpty()) return;
        Entry current = current();
        if (current == null) {
            operators.remove(operators.size() - 1);
            return;
        }
        String text = current.text;
        String shorter = text.contains("E") ? "" : text.substring(0, text.length() - 1);
        if (shorter.isEmpty() || shorter.equals("-")) {
            numbers.remove(numbers.size() - 1);
        } else {
            setCurrent(new Entry(shorter));
        }
    }

    // ------------------------------------------------------- one-number keys

    public void toggleSign() {
        clearIfError();
        Entry current = current();
        if (current == null) return;
        history = "";
        if (current.value != null) {
            setCurrent(new Entry(current.value.negate()));
        } else {
            setCurrent(new Entry(current.text.startsWith("-")
                    ? current.text.substring(1) : "-" + current.text));
        }
    }

    public void square() {
        applyToCurrent(x -> x.multiply(x, PRECISION));
    }

    public void reciprocal() {
        applyToCurrent(x -> divide(BigDecimal.ONE, x));
    }

    public void squareRoot() {
        applyToCurrent(x -> {
            if (x.signum() < 0) throw new CalculatorException(Error.NEGATIVE_ROOT);
            return BigDecimal.valueOf(Math.sqrt(x.doubleValue()));
        });
    }

    /** After + or -, a percentage is taken from the left side: 200 + 10% = 220. Otherwise it is x / 100. */
    public void percent() {
        applyToCurrent(x -> {
            BigDecimal ratio = x.movePointLeft(2);
            if (operators.isEmpty()) return ratio;
            int last = operators.size() - 1;
            char operator = operators.get(last);
            if (operator != PLUS && operator != MINUS) return ratio;
            return evaluate(numbers.subList(0, last + 1), operators.subList(0, last))
                    .multiply(ratio, PRECISION);
        });
    }

    private interface Operation {
        BigDecimal apply(BigDecimal x);
    }

    private void applyToCurrent(Operation operation) {
        clearIfError();
        Entry current = current();
        if (current == null) return;
        try {
            setCurrent(new Entry(checkRange(operation.apply(current.toNumber()))));
            history = "";
        } catch (CalculatorException e) {
            fail(e.error);
        }
    }

    // ---------------------------------------------------------------- result

    public void calculate() {
        if (error != Error.NONE || numbers.isEmpty() || showingResult) return;
        dropTrailingOperator();
        String expression = expressionText();
        try {
            BigDecimal result = evaluate(numbers, operators);
            clearAll();
            numbers.add(new Entry(result));
            history = expression + " =";
            showingResult = true;
        } catch (CalculatorException e) {
            fail(e.error);
            history = expression + " =";
        }
    }

    private static BigDecimal evaluate(List<Entry> numbers, List<Character> operators) {
        // sum holds the finished terms, term is the product still being built
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal term = numbers.get(0).toNumber();
        for (int i = 0; i < operators.size(); i++) {
            BigDecimal next = numbers.get(i + 1).toNumber();
            switch (operators.get(i)) {
                case MULTIPLY:
                    term = checkRange(term.multiply(next, PRECISION));
                    break;
                case DIVIDE:
                    term = checkRange(divide(term, next));
                    break;
                case PLUS:
                    sum = sum.add(term, PRECISION);
                    term = next;
                    break;
                default:
                    sum = sum.add(term, PRECISION);
                    term = next.negate();
                    break;
            }
        }
        return checkRange(sum.add(term, PRECISION));
    }

    private static BigDecimal divide(BigDecimal a, BigDecimal b) {
        if (b.signum() == 0) throw new CalculatorException(Error.DIVIDE_BY_ZERO);
        return a.divide(b, PRECISION);
    }

    private static BigDecimal checkRange(BigDecimal x) {
        if (x.signum() == 0) return BigDecimal.ZERO;
        int exponent = x.precision() - x.scale() - 1;
        if (exponent > MAX_EXPONENT) throw new CalculatorException(Error.OVERFLOW);
        return exponent < -MAX_EXPONENT ? BigDecimal.ZERO : x;
    }

    // ---------------------------------------------------------------- memory

    public void memoryClear() {
        memory = null;
    }

    public void memoryStore() {
        BigDecimal value = valueForMemory();
        if (value != null) memory = value;
    }

    public void memoryAdd() {
        addToMemory(false);
    }

    public void memorySubtract() {
        addToMemory(true);
    }

    /** MR: puts the remembered number into the expression. */
    public void memoryRecall() {
        if (memory == null) return;
        startNewIfFinished();
        setCurrent(new Entry(memory));
    }

    public boolean hasMemory() {
        return memory != null;
    }

    public String getMemoryText() {
        return memory == null ? "0" : group(format(memory));
    }

    private void addToMemory(boolean negative) {
        BigDecimal value = valueForMemory();
        if (value == null) return;
        BigDecimal old = memory == null ? BigDecimal.ZERO : memory;
        memory = old.add(negative ? value.negate() : value, PRECISION);
    }

    /** Memory keys use the value of the whole expression, as "=" would give it. */
    private BigDecimal valueForMemory() {
        if (error != Error.NONE || numbers.isEmpty()) return null;
        try {
            return evaluate(numbers, operators.subList(0, numbers.size() - 1));
        } catch (CalculatorException e) {
            fail(e.error);
            return null;
        }
    }

    // --------------------------------------------------------------- display

    public Error getError() {
        return error;
    }

    /** Small line above the main one, for example "7 + 3 =" after pressing "=". */
    public String getHistory() {
        return history;
    }

    public String getDisplay() {
        return numbers.isEmpty() ? "0" : expressionText();
    }

    private String expressionText() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < numbers.size(); i++) {
            String text = group(numbers.get(i).text);
            if (i > 0 && text.startsWith("-")) text = "(" + text + ")";
            builder.append(text);
            if (i < operators.size()) {
                builder.append(' ').append(operators.get(i)).append(' ');
            }
        }
        return builder.toString().trim();
    }

    private static String format(BigDecimal value) {
        BigDecimal rounded = value.round(DISPLAY_PRECISION);
        if (rounded.signum() == 0) return "0";
        rounded = rounded.stripTrailingZeros();
        int exponent = rounded.precision() - rounded.scale() - 1;
        if (exponent < MAX_DIGITS && exponent >= -9) return rounded.toPlainString();
        String digits = rounded.unscaledValue().abs().toString();
        return (rounded.signum() < 0 ? "-" : "") + digits.charAt(0)
                + (digits.length() > 1 ? "." + digits.substring(1) : "")
                + "E" + (exponent > 0 ? "+" : "") + exponent;
    }

    /** 1234567.5 becomes 1,234,567.5 */
    private static String group(String number) {
        if (number.contains("E")) return number;
        int point = number.indexOf('.');
        String whole = point < 0 ? number : number.substring(0, point);
        String rest = point < 0 ? "" : number.substring(point);
        return whole.replaceAll("(?<=\\d)(?=(\\d{3})+$)", ",") + rest;
    }

    // --------------------------------------------------------------- helpers

    /** The number being typed, or null right after an operator. */
    private Entry current() {
        return numbers.size() > operators.size() ? numbers.get(numbers.size() - 1) : null;
    }

    private void setCurrent(Entry entry) {
        if (current() == null) numbers.add(entry);
        else numbers.set(numbers.size() - 1, entry);
    }

    private void dropTrailingOperator() {
        if (current() == null) operators.remove(operators.size() - 1);
    }

    private void clearIfError() {
        if (error != Error.NONE) clearAll();
    }

    /** A digit typed after "=" starts a new calculation. */
    private void startNewIfFinished() {
        if (error != Error.NONE || showingResult) clearAll();
    }

    private void fail(Error reason) {
        clearAll();
        error = reason;
    }
}
