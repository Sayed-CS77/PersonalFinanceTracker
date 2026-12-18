
package com.finance.tracker;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Transaction {

    // Generate a unique ID for each transaction
    private static long nextId = 1;

    private long id;
    private String type;
    private BigDecimal amount;
    private String category;
    private String description;
    private LocalDate date;

    // Constructor
    public Transaction(String type, BigDecimal amount,
                       String category, String description,
                       LocalDate date) {

        this.id = nextId++;

        this.type = type;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.date = date;
    }

    public long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDate() {
        return date;
    }
}
