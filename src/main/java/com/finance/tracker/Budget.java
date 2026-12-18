
package com.finance.tracker;

import java.math.BigDecimal;
import java.time.YearMonth;

public class Budget {

    // Budget information
    private String category;
    private BigDecimal amount;
    private YearMonth month;

    // Constructor
    public Budget(String category, BigDecimal amount, YearMonth month) {

        this.category = category;
        this.amount = amount;
        this.month = month;
    }

    // Get budget category
    public String getCategory() {
        return category;
    }

    // Get budget amount
    public BigDecimal getAmount() {
        return amount;
    }

    // Get budget month
    public YearMonth getMonth() {
        return month;
    }

    // Update budget amount
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
