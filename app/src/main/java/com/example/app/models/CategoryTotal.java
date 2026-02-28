package com.example.app.models;

/**
 * Модель для хранения суммы расходов по категории
 */
public class CategoryTotal {
    private int categoryId;
    private String categoryName;
    private double totalAmount;

    public CategoryTotal(int categoryId, String categoryName, double totalAmount) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.totalAmount = totalAmount;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    @Override
    public String toString() {
        return categoryName + ": " + totalAmount;
    }
}
