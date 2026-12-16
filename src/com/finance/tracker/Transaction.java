
package com.finance.tracker;

public class Transaction {

    // Instance variables
    private String type;
    private double amount;
    private String category;
    private String description;

    // Constructor
    public Transaction(String type, double amount,
                       String category, String description) {

        this.type = type;
        this.amount = amount;
        this.category = category;
        this.description = description;

    }

    // Getter methods
    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

}
