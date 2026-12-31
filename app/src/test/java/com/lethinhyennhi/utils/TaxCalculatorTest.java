package com.lethinhyennhi.utils;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TaxCalculatorTest {

    private static long simple(long salary) {
        return TaxCalculator.calculateSimple(salary).tax;
    }

    @Test
    public void shortInputIsMillions() {
        assertEquals(80_000_000, TaxCalculator.toVnd(80));
        assertEquals(999_000_000, TaxCalculator.toVnd(999));
        assertEquals(1000, TaxCalculator.toVnd(1000));
        assertEquals(0, TaxCalculator.toVnd(0));
    }

    @Test
    public void bracketEdges() {
        assertEquals(0, simple(0));
        assertEquals(500_000, simple(10_000_000));
        assertEquals(2_500_000, simple(30_000_000));
        assertEquals(8_500_000, simple(60_000_000));
        assertEquals(20_500_000, simple(100_000_000));
        assertEquals(55_500_000, simple(200_000_000));
    }

    @Test
    public void fullTaxWithOneDependant() {
        // 30,000,000 - 10.5% insurance - 15,500,000 - 6,200,000 = 5,150,000 taxable
        TaxCalculator.Result r = TaxCalculator.calculateFull(30_000_000, 1, true);
        assertEquals(2_400_000, r.socialInsurance);
        assertEquals(450_000, r.healthInsurance);
        assertEquals(300_000, r.unemploymentInsurance);
        assertEquals(5_150_000, r.taxableIncome);
        assertEquals(257_500, r.tax);
        assertEquals(26_592_500, r.netSalary);
    }

    @Test
    public void insuranceIsCapped() {
        TaxCalculator.Result r = TaxCalculator.calculateFull(200_000_000, 0, true);
        assertEquals(4_048_000, r.socialInsurance);
        assertEquals(759_000, r.healthInsurance);
        assertEquals(1_062_000, r.unemploymentInsurance);
        assertEquals(178_631_000, r.taxableIncome);
        assertEquals(48_020_850, r.tax);
    }

    @Test
    public void bracketTaxesAddUp() {
        TaxCalculator.Result r = TaxCalculator.calculateFull(80_000_000, 0, false);
        assertEquals(64_500_000, r.taxableIncome);
        assertArrayEquals(new long[]{500_000, 2_000_000, 6_000_000, 1_350_000, 0}, r.bracketTaxes);
        assertEquals(9_850_000, r.tax);
        assertEquals(70_150_000, r.netSalary);
    }

    @Test
    public void lowSalaryPaysNoTax() {
        TaxCalculator.Result r = TaxCalculator.calculateFull(15_000_000, 3, true);
        assertEquals(0, r.taxableIncome);
        assertEquals(0, r.tax);
        assertEquals(13_425_000, r.netSalary);
    }
}
