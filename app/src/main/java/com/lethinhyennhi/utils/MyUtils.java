package com.lethinhyennhi.utils;

public class MyUtils {
    /**
     * This function used to calculate simple math +,-,*,/
     * @param a
     * @param b
     * @param op
     * @return
     */
    public static double  doSimpleMath(double a,double b,String op)
    {
        if(op.equals("+"))
            return a+b;
        else if(op.equals("-"))
            return a-b;
        else if(op.equals("*"))
            return a*b;
        else{
            return a/b;//b!=0
        }
    }
}
