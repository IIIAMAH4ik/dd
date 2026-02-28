package com.example.app.utils;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Утилита для работы с денежными суммами
 */
public class CurrencyUtils {
    
    private static final String CURRENCY_SYMBOL = "₽"; // Рубль
    private static final Locale RUSSIAN_LOCALE = new Locale("ru", "RU");
    
    /**
     * Форматирует число как денежную сумму
     * Пример: 1234.56 -> "1 234,56 ₽"
     */
    public static String formatCurrency(double amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(RUSSIAN_LOCALE);
        symbols.setGroupingSeparator(' ');
        symbols.setDecimalSeparator(',');
        
        DecimalFormat df = new DecimalFormat("#,##0.##", symbols);
        return df.format(amount) + " " + CURRENCY_SYMBOL;
    }
    
    /**
     * Форматирует число как денежную сумму без символа валюты
     * Пример: 1234.56 -> "1 234,56"
     */
    public static String formatCurrencyWithoutSymbol(double amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(RUSSIAN_LOCALE);
        symbols.setGroupingSeparator(' ');
        symbols.setDecimalSeparator(',');
        
        DecimalFormat df = new DecimalFormat("#,##0.##", symbols);
        return df.format(amount);
    }
    
    /**
     * Проверяет, является ли строка валидной денежной суммой
     */
    public static boolean isValidAmount(String amountStr) {
        try {
            double amount = Double.parseDouble(amountStr.replace(",", "."));
            return amount > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Преобразует строку в денежную сумму
     */
    public static double parseAmount(String amountStr) {
        try {
            return Double.parseDouble(amountStr.replace(",", ".").replace(" ", ""));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
