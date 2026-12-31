package com.lethinhyennhi.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;

public class CalculatorEngineTest {
    private final CalculatorEngine engine = new CalculatorEngine();

    /** Presses keys: digits . + - * / = and n (+/-) % q (x²) i (1/x) r (sqrt) D (Del) E (CE) C */
    private String press(String keys) {
        for (char key : keys.toCharArray()) {
            switch (key) {
                case '.': engine.inputDecimalPoint(); break;
                case '+': engine.inputOperator(CalculatorEngine.PLUS); break;
                case '-': engine.inputOperator(CalculatorEngine.MINUS); break;
                case '*': engine.inputOperator(CalculatorEngine.MULTIPLY); break;
                case '/': engine.inputOperator(CalculatorEngine.DIVIDE); break;
                case '=': engine.calculate(); break;
                case 'n': engine.toggleSign(); break;
                case '%': engine.percent(); break;
                case 'q': engine.square(); break;
                case 'i': engine.reciprocal(); break;
                case 'r': engine.squareRoot(); break;
                case 'D': engine.backspace(); break;
                case 'E': engine.clearEntry(); break;
                case 'C': engine.clearAll(); break;
                default: engine.inputDigit(key);
            }
        }
        return engine.getDisplay();
    }

    private void check(String keys, String expected) {
        engine.clearAll();
        assertEquals(keys, expected, press(keys));
    }

    @Test
    public void fourOperationsAndPrecedence() {
        check("5+8=", "13");
        check("5-8=", "-3");
        check("2+3*4=", "14");
        check("20-6/3*2-1=", "15");
        check("0.1+0.2=", "0.3");
        check("1/3*3=", "1");
        check("1/3=*3=", "1");
        check("7+=", "7");
        check("7+*3=", "21");
        check("-5=", "-5");
    }

    @Test
    public void typing() {
        check("", "0");
        check("007", "7");
        check("1..5", "1.5");
        check(".5+.5=", "1");
        check("1234567.5", "1,234,567.5");
        check("5+3n", "5 + (-3)");
        check("5*3n=", "-15");
        check("5+8=2", "2");
        check("5+8=+2=", "15");
        check("0.n=", "0");
    }

    @Test
    public void deleting() {
        check("D", "0");
        check("DDD12D", "1");
        check("12+D", "12");
        check("5nD", "0");
        check("5+8=D", "1");
        check("5+12E", "5 +");
        check("5+12E3=", "8");
        check("5+8=E", "0");
        check("5+12C", "0");
    }

    @Test
    public void oneNumberKeys() {
        check("9r", "3");
        check("5q", "25");
        check("4i", "0.25");
        check("3ii", "3");
        check("2+9r=", "5");
        check("50%", "0.5");
        check("200+10%=", "220");
        check("200-10%=", "180");
        check("200*10%=", "20");
        check("9r5", "5");
    }

    @Test
    public void history() {
        check("7+3=", "10");
        assertEquals("7 + 3 =", engine.getHistory());
    }

    @Test
    public void errorsThenRecovers() {
        press("5/0=");
        assertEquals(CalculatorEngine.Error.DIVIDE_BY_ZERO, engine.getError());
        assertEquals("7", press("7"));
        assertEquals(CalculatorEngine.Error.NONE, engine.getError());
        press("C0i");
        assertEquals(CalculatorEngine.Error.DIVIDE_BY_ZERO, engine.getError());
        press("C4nr");
        assertEquals(CalculatorEngine.Error.NEGATIVE_ROOT, engine.getError());
        press("C999999999999999");
        for (int i = 0; i < 40; i++) press("q");
        press("C999999999999999qqqqq");
        assertEquals(CalculatorEngine.Error.OVERFLOW, engine.getError());
    }

    @Test
    public void largeNumbers() {
        check("999999999999999q", "1E+30");
        check("999999999999999qD", "0");
    }

    @Test
    public void memory() {
        press("5+3");
        engine.memoryStore();
        assertEquals("8", engine.getMemoryText());
        press("C2");
        engine.memoryAdd();
        assertEquals("10", engine.getMemoryText());
        press("C4");
        engine.memorySubtract();
        press("C7*");
        engine.memoryRecall();
        assertEquals("42", press("="));
        engine.memoryClear();
        assertFalse(engine.hasMemory());
    }
}
