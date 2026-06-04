package com.example.app_despesas.ui.home;

public class CategoryData {
    private String categoryName;
    private String categoryValue;
    private int dotColor;
    private double rawValue;

    public CategoryData(String categoryName, String categoryValue, int dotColor) {
        this.categoryName = categoryName;
        this.categoryValue = categoryValue;
        this.dotColor = dotColor;
        this.rawValue = 0.0;
    }

    public CategoryData(String categoryName, String categoryValue, int dotColor, double rawValue) {
        this.categoryName = categoryName;
        this.categoryValue = categoryValue;
        this.dotColor = dotColor;
        this.rawValue = rawValue;
    }

    public String getName() {
        return categoryName;
    }

    public String getValue() {
        return categoryValue;
    }

    public int getColor() {
        return dotColor;
    }

    public double getRawValue() {
        return rawValue;
    }
}
