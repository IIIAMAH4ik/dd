package com.example.app.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Утилита для работы с датой и временем
 */
public class DateTimeUtils {
    
    private static final String DATE_FORMAT = "yyyy-MM-dd";
    private static final String TIME_FORMAT = "HH:mm";
    private static final String DISPLAY_DATE_FORMAT = "dd.MM.yyyy";
    private static final String DISPLAY_TIME_FORMAT = "HH:mm:ss";
    
    /**
     * Получает текущую дату в формате yyyy-MM-dd
     */
    public static String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
        return sdf.format(new Date());
    }
    
    /**
     * Получает текущее время в формате HH:mm
     */
    public static String getCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat(TIME_FORMAT, Locale.getDefault());
        return sdf.format(new Date());
    }
    
    /**
     * Форматирует дату для отображения (dd.MM.yyyy)
     */
    public static String formatDateForDisplay(String date) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat(DISPLAY_DATE_FORMAT, Locale.getDefault());
            Date d = inputFormat.parse(date);
            return outputFormat.format(d);
        } catch (Exception e) {
            return date;
        }
    }
    
    /**
     * Форматирует время для отображения (HH:mm:ss)
     */
    public static String formatTimeForDisplay(String time) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat(TIME_FORMAT, Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat(DISPLAY_TIME_FORMAT, Locale.getDefault());
            Date d = inputFormat.parse(time);
            return outputFormat.format(d);
        } catch (Exception e) {
            return time;
        }
    }
    
    /**
     * Получает название месяца из строки даты
     */
    public static String getMonthName(String date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            Date d = sdf.parse(date);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(d);
            
            String[] monthNames = {
                "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
                "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
            };
            
            return monthNames[calendar.get(Calendar.MONTH)];
        } catch (Exception e) {
            return "Unknown";
        }
    }
    
    /**
     * Получает год из строки даты
     */
    public static String getYear(String date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            Date d = sdf.parse(date);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(d);
            return String.valueOf(calendar.get(Calendar.YEAR));
        } catch (Exception e) {
            return "Unknown";
        }
    }
    
    /**
     * Получает месяц из строки даты (как число, например "02")
     */
    public static String getMonthAsNumber(String date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            Date d = sdf.parse(date);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(d);
            int month = calendar.get(Calendar.MONTH) + 1;
            return String.format("%02d", month);
        } catch (Exception e) {
            return "01";
        }
    }
    
    /**
     * Проверяет, является ли дата сегодня
     */
    public static boolean isToday(String date) {
        return date.equals(getCurrentDate());
    }
    
    /**
     * Получает дату вчерашнего дня
     */
    public static String getYesterdayDate() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -1);
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
        return sdf.format(calendar.getTime());
    }
    
    /**
     * Получает дату N дней назад
     */
    public static String getDateDaysAgo(int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -days);
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
        return sdf.format(calendar.getTime());
    }
}
