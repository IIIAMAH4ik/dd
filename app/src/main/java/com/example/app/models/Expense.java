package com.example.app.models;

import java.io.Serializable;

/**
 * Модель данных для расхода
 */
public class Expense implements Serializable {
    
    private int id;
    private double amount;              // Сумма расхода
    private int categoryId;             // ID категории
    private String categoryName;        // Название категории
    private String description;         // Описание расхода
    private String date;                // Дата (формат: yyyy-MM-dd)
    private String time;                // Время (формат: HH:mm)
    private String receiptPath;         // Путь к фото чека (опционально)
    private long timestamp;             // Временная метка в миллисекундах
    
    // Конструктор по умолчанию
    public Expense() {
    }
    
    // Конструктор для создания новой траты
    public Expense(double amount, int categoryId, String categoryName, 
                   String description, String date, String time) {
        this.amount = amount;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
        this.date = date;
        this.time = time;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Полный конструктор
    public Expense(int id, double amount, int categoryId, String categoryName,
                   String description, String date, String time, String receiptPath, long timestamp) {
        this.id = id;
        this.amount = amount;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
        this.date = date;
        this.time = time;
        this.receiptPath = receiptPath;
        this.timestamp = timestamp;
    }
    
    // Геттеры и сеттеры
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public double getAmount() {
        return amount;
    }
    
    public void setAmount(double amount) {
        this.amount = amount;
    }
    
    public int getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }
    
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getDate() {
        return date;
    }
    
    public void setDate(String date) {
        this.date = date;
    }
    
    public String getTime() {
        return time;
    }
    
    public void setTime(String time) {
        this.time = time;
    }
    
    public String getReceiptPath() {
        return receiptPath;
    }
    
    public void setReceiptPath(String receiptPath) {
        this.receiptPath = receiptPath;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    @Override
    public String toString() {
        return "Expense{" +
                "id=" + id +
                ", amount=" + amount +
                ", categoryId=" + categoryId +
                ", categoryName='" + categoryName + '\'' +
                ", description='" + description + '\'' +
                ", date='" + date + '\'' +
                ", time='" + time + '\'' +
                ", receiptPath='" + receiptPath + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
