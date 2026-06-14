package com.example.electricitybillapp.utils;

import java.text.DecimalFormat;

public class BillCalculator {

    public static double calculateCharges(int units) {
        double total = 0.0;

        if (units <= 200) {
            total = units * 0.218;
        } else if (units <= 300) {
            total = 200 * 0.218 + (units - 200) * 0.334;
        } else if (units <= 600) {
            total = 200 * 0.218 + 100 * 0.334 + (units - 300) * 0.516;
        } else {
            total = 200 * 0.218 + 100 * 0.334 + 300 * 0.516 + (units - 600) * 0.546;
        }

        return total;
    }

    public static double calculateFinalCost(double totalCharges, double rebatePercent) {
        double rebateAmount = totalCharges * (rebatePercent / 100);
        return totalCharges - rebateAmount;
    }

    public static String formatCurrency(double amount) {
        DecimalFormat df = new DecimalFormat("#.00");
        return "RM " + df.format(amount);
    }
}