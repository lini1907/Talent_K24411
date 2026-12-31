package com.lethinhyennhi.utils;

/**
 * Vietnamese personal income tax on a monthly salary, 2026 tax period.
 * - Tax brackets: Law 109/2025/QH15
 * - Personal and dependant deductions: Resolution 110/2025/UBTVQH15
 * - Insurance paid by the employee: 8% + 1.5% + 1%, each on a capped salary
 * All amounts are in VND.
 */
public class TaxCalculator {

    public static final long PERSONAL_DEDUCTION = 15_500_000;
    public static final long DEPENDANT_DEDUCTION = 6_200_000;

    /** 20 x base salary (2,530,000 from 01/07/2026): cap for social and health insurance. */
    public static final long SOCIAL_INSURANCE_CAP = 20 * 2_530_000L;
    /** 20 x region I minimum wage in 2026 (5,310,000): cap for unemployment insurance. */
    public static final long UNEMPLOYMENT_INSURANCE_CAP = 20 * 5_310_000L;

    /** Upper limit of each bracket and its rate in percent. */
    private static final long[] BRACKET_LIMITS = {10_000_000, 30_000_000, 60_000_000, 100_000_000, Long.MAX_VALUE};
    private static final int[] BRACKET_RATES = {5, 10, 20, 30, 35};

    public static class Result {
        public long salary;
        public long socialInsurance;
        public long healthInsurance;
        public long unemploymentInsurance;
        public long personalDeduction;
        public long dependantDeduction;
        public long taxableIncome;
        /** Tax of each bracket; the sum is the tax amount. */
        public long[] bracketTaxes = new long[BRACKET_RATES.length];
        public long tax;
        public long netSalary;
    }

    /** Numbers below 1000 are read as millions: 80 means 80,000,000. */
    public static long toVnd(long input) {
        return input > 0 && input < 1000 ? input * 1_000_000 : input;
    }

    /** Simple tax: brackets applied to the whole salary, without insurance or deductions. */
    public static Result calculateSimple(long salary) {
        Result result = new Result();
        result.salary = salary;
        finish(result, salary);
        return result;
    }

    /** Full tax: insurance, personal and dependant deductions are taken off before applying the brackets. */
    public static Result calculateFull(long salary, int dependants, boolean hasInsurance) {
        Result result = new Result();
        result.salary = salary;
        if (hasInsurance) {
            long capped = Math.min(salary, SOCIAL_INSURANCE_CAP);
            result.socialInsurance = Math.round(capped * 0.08);
            result.healthInsurance = Math.round(capped * 0.015);
            result.unemploymentInsurance = Math.round(Math.min(salary, UNEMPLOYMENT_INSURANCE_CAP) * 0.01);
        }
        result.personalDeduction = PERSONAL_DEDUCTION;
        result.dependantDeduction = dependants * DEPENDANT_DEDUCTION;
        finish(result, salary - insurance(result) - result.personalDeduction - result.dependantDeduction);
        return result;
    }

    private static void finish(Result result, long taxableIncome) {
        result.taxableIncome = Math.max(0, taxableIncome);
        long lower = 0;
        for (int i = 0; i < BRACKET_RATES.length && result.taxableIncome > lower; i++) {
            long part = Math.min(result.taxableIncome, BRACKET_LIMITS[i]) - lower;
            result.bracketTaxes[i] = Math.round(part * BRACKET_RATES[i] / 100.0);
            result.tax += result.bracketTaxes[i];
            lower = BRACKET_LIMITS[i];
        }
        result.netSalary = result.salary - insurance(result) - result.tax;
    }

    private static long insurance(Result result) {
        return result.socialInsurance + result.healthInsurance + result.unemploymentInsurance;
    }

    public static int getBracketRate(int index) {
        return BRACKET_RATES[index];
    }
}
