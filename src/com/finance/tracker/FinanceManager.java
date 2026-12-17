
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
    
 // Search transactions by category or description
    public ArrayList<Transaction> searchTransactions(String keyword) {

        ArrayList<Transaction> matchingTransactions = new ArrayList<>();

        // Convert keyword to lowercase for case-insensitive searching
        String searchKeyword = keyword.toLowerCase().trim();

        for (Transaction transaction : transactions) {

            String category = transaction.getCategory().toLowerCase();
            String description = transaction.getDescription().toLowerCase();

            if (category.contains(searchKeyword)
                    || description.contains(searchKeyword)) {

                matchingTransactions.add(transaction);
            }
        }

        return matchingTransactions;
    }
    

 // Delete a transaction using its ID
    public boolean deleteTransaction(long id) {

        for (int i = 0; i < transactions.size(); i++) {

            if (transactions.get(i).getId() == id) {

                transactions.remove(i);

                return true;
            }
        }

        return false;
    }
}
