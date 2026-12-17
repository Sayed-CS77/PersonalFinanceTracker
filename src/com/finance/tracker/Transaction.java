
package com.finance.tracker;

import java.time.LocalDate;

public class Transaction {

    private String type;
    private double amount;
    private String category;
    private String description;
    private LocalDate date;

    // Constructor
    public Transaction(String type, double amount,
                       String category, String description) {

        this.type = type;
        this.amount = amount;
        this.category = category;
        this.description = description;

        // Automatically record today's date
        this.date = LocalDate.now();
    }

    // Get transaction type
    public String getType() {
        return type;
    }

    // Get transaction amount
    public double getAmount() {
        return amount;
    }

    // Get transaction category
    public String getCategory() {
        return category;
    }

    // Get transaction description
    public String getDescription() {
        return description;
    }

    // Get transaction date
    public LocalDate getDate() {
        return date;
    }
}
