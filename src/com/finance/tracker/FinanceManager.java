
package com.finance.tracker;

import java.util.ArrayList;
import java.util.Comparator;

public class FinanceManager {

    // Store all transactions
    private ArrayList<Transaction> transactions;

    // Constructor
    public FinanceManager() {
        transactions = new ArrayList<>();
    }

    // Add a new transaction
    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    // Retrieve all transactions
    public ArrayList<Transaction> getTransactions() {
        return transactions;
    }

    // Calculate total income
    public double getTotalIncome() {

        double totalIncome = 0;

        for (Transaction transaction : transactions) {

            if (transaction.getType().equals("Income")) {
                totalIncome += transaction.getAmount();
            }
        }

        return totalIncome;
    }

    // Calculate total expenses
    public double getTotalExpenses() {

        double totalExpenses = 0;

        for (Transaction transaction : transactions) {

            if (transaction.getType().equals("Expense")) {
                totalExpenses += transaction.getAmount();
            }
        }

        return totalExpenses;
    }

    // Calculate current balance
    public double getBalance() {

        return getTotalIncome() - getTotalExpenses();
    }

    // Get number of transactions
    public int getTransactionCount() {

        return transactions.size();
    }
    
 // Sort transactions by date, newest first
    public void sortTransactionsByDate() {

        transactions.sort(
                Comparator.comparing(Transaction::getDate).reversed()
        );
    }
}
