
package com.finance.tracker;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class ReportsPage extends VBox {

    private final FinanceManager financeManager;

    private final DatePicker monthPicker;

    private final Label incomeValueLabel;
    private final Label expenseValueLabel;
    private final Label balanceValueLabel;
    private final Label transactionCountLabel;

    private final Label categorySummaryLabel;
    private final Label transactionSummaryLabel;

    private final TableView<CategoryRow> categoryTable;
    private final TableView<ReportTransactionRow> transactionsTable;

    private final ObservableList<CategoryRow> categoryRows =
            FXCollections.observableArrayList();

    private final ObservableList<ReportTransactionRow> transactionRows =
            FXCollections.observableArrayList();

    public ReportsPage(FinanceManager financeManager) {

        this.financeManager = financeManager;

        monthPicker = new DatePicker(LocalDate.now());

        incomeValueLabel = new Label("£0.00");
        expenseValueLabel = new Label("£0.00");
        balanceValueLabel = new Label("£0.00");
        transactionCountLabel = new Label("0");

        categorySummaryLabel = new Label();
        transactionSummaryLabel = new Label();

        categoryTable = new TableView<>();
        transactionsTable = new TableView<>();

        buildPage();

        refreshReport();
    }

    // ==========================================
    // BUILD THE REPORTS PAGE
    // ==========================================

    private void buildPage() {

        setSpacing(22);

        getStyleClass().add("main-content");

        // Page heading.
        Label title = new Label("Financial Reports");

        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Review your monthly income, expenses and spending patterns."
        );

        subtitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(5, title, subtitle);

        // Month selection.
        Label monthLabel = new Label("Report month:");

        monthPicker.setEditable(false);

        monthPicker.setPrefWidth(180);

        monthPicker.valueProperty().addListener(
                (observable, oldValue, newValue) -> refreshReport()
        );

        HBox monthControls = new HBox(
                12,
                monthLabel,
                monthPicker
        );

        monthControls.setAlignment(Pos.CENTER_LEFT);

        // Summary cards.
        HBox summaryCards = new HBox(15);

        VBox incomeCard = createSummaryCard(
                "Total Income",
                incomeValueLabel,
                "Income recorded this month"
        );

        VBox expenseCard = createSummaryCard(
                "Total Expenses",
                expenseValueLabel,
                "Expenses recorded this month"
        );

        VBox balanceCard = createSummaryCard(
                "Net Balance",
                balanceValueLabel,
                "Income minus expenses"
        );

        VBox countCard = createSummaryCard(
                "Transactions",
                transactionCountLabel,
                "Transactions recorded this month"
        );

        summaryCards.getChildren().addAll(
                incomeCard,
                expenseCard,
                balanceCard,
                countCard
        );

        for (javafx.scene.Node card : summaryCards.getChildren()) {
            HBox.setHgrow(card, Priority.ALWAYS);
        }

        // Category spending section.
        VBox categoryCard = createCategoryCard();

        // Monthly transaction section.
        VBox transactionsCard = createTransactionsCard();

        getChildren().addAll(
                heading,
                monthControls,
                summaryCards,
                categoryCard,
                transactionsCard
        );
    }

    // ==========================================
    // SUMMARY CARDS
    // ==========================================

    private VBox createSummaryCard(
            String title,
            Label value,
            String note) {

        VBox card = new VBox(12);

        card.getStyleClass().add("card");

        Label cardTitle = new Label(title);

        cardTitle.getStyleClass().add("card-title");

        value.getStyleClass().add("card-value");

        Label cardNote = new Label(note);

        cardNote.getStyleClass().add("card-note");

        card.getChildren().addAll(
                cardTitle,
                value,
                cardNote
        );

        return card;
    }

    // ==========================================
    // CATEGORY SPENDING TABLE
    // ==========================================

    private VBox createCategoryCard() {

        VBox card = new VBox(15);

        card.getStyleClass().add("card");

        Label title = new Label("Spending by Category");

        title.getStyleClass().add("section-title");

        categorySummaryLabel.getStyleClass().add("card-note");

        categoryTable.setPlaceholder(
                new Label("No expenses recorded for this month.")
        );

        categoryTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        TableColumn<CategoryRow, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(
                new PropertyValueFactory<>("category")
        );

        TableColumn<CategoryRow, String> spendingColumn =
                new TableColumn<>("Total Spent");

        spendingColumn.setCellValueFactory(
                new PropertyValueFactory<>("amount")
        );

        categoryTable.getColumns().addAll(
                categoryColumn,
                spendingColumn
        );

        categoryTable.setItems(categoryRows);

        categoryTable.setPrefHeight(220);

        categoryTable.setMinHeight(150);

        card.getChildren().addAll(
                title,
                categorySummaryLabel,
                categoryTable
        );

        return card;
    }

    // ==========================================
    // MONTHLY TRANSACTIONS TABLE
    // ==========================================

    private VBox createTransactionsCard() {

        VBox card = new VBox(15);

        card.getStyleClass().add("card");

        Label title = new Label("Transactions for Selected Month");

        title.getStyleClass().add("section-title");

        transactionSummaryLabel.getStyleClass().add("card-note");

        transactionsTable.setPlaceholder(
                new Label("No transactions recorded for this month.")
        );

        transactionsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        TableColumn<ReportTransactionRow, String> dateColumn =
                new TableColumn<>("Date");

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("date")
        );

        TableColumn<ReportTransactionRow, String> descriptionColumn =
                new TableColumn<>("Description");

        descriptionColumn.setCellValueFactory(
                new PropertyValueFactory<>("description")
        );

        TableColumn<ReportTransactionRow, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(
                new PropertyValueFactory<>("category")
        );

        TableColumn<ReportTransactionRow, String> typeColumn =
                new TableColumn<>("Type");

        typeColumn.setCellValueFactory(
                new PropertyValueFactory<>("type")
        );

        TableColumn<ReportTransactionRow, String> amountColumn =
                new TableColumn<>("Amount");

        amountColumn.setCellValueFactory(
                new PropertyValueFactory<>("amount")
        );

        transactionsTable.getColumns().addAll(
                dateColumn,
                descriptionColumn,
                categoryColumn,
                typeColumn,
                amountColumn
        );

        transactionsTable.setItems(transactionRows);

        transactionsTable.setPrefHeight(350);

        transactionsTable.setMinHeight(250);

        VBox.setVgrow(transactionsTable, Priority.ALWAYS);

        card.getChildren().addAll(
                title,
                transactionSummaryLabel,
                transactionsTable
        );

        return card;
    }

    // ==========================================
    // REFRESH THE MONTHLY REPORT
    // ==========================================

    public void refreshReport() {

        categoryRows.clear();

        transactionRows.clear();

        if (monthPicker.getValue() == null) {

            categorySummaryLabel.setText(
                    "Please select a month."
            );

            transactionSummaryLabel.setText("");

            return;
        }

        YearMonth selectedMonth =
                YearMonth.from(monthPicker.getValue());

        // Calculate monthly totals using FinanceManager.
        BigDecimal income =
                financeManager.getMonthlyIncome(selectedMonth);

        BigDecimal expenses =
                financeManager.getMonthlyExpenses(selectedMonth);

        BigDecimal balance =
                financeManager.getMonthlyBalance(selectedMonth);

        int transactionCount =
                financeManager.getMonthlyTransactionCount(selectedMonth);

        // Update summary cards.
        incomeValueLabel.setText(formatCurrency(income));

        expenseValueLabel.setText(formatCurrency(expenses));

        balanceValueLabel.setText(formatCurrency(balance));

        transactionCountLabel.setText(
                String.valueOf(transactionCount)
        );

        // Retrieve transactions for the selected month.
        ArrayList<Transaction> monthlyTransactions =
                financeManager.getTransactionsForMonth(selectedMonth);

        monthlyTransactions.sort(
                Comparator.comparing(Transaction::getDate).reversed()
        );

        // Calculate expense totals by category.
        Map<String, CategoryTotal> categoryTotals =
                new HashMap<>();

        for (Transaction transaction : monthlyTransactions) {

            if (!transaction.getType().equals("Expense")) {
                continue;
            }

            String category = transaction.getCategory().trim();

            String categoryKey =
                    category.toLowerCase(Locale.ROOT);

            CategoryTotal categoryTotal =
                    categoryTotals.get(categoryKey);

            if (categoryTotal == null) {

                categoryTotal = new CategoryTotal(
                        category,
                        BigDecimal.ZERO
                );

                categoryTotals.put(
                        categoryKey,
                        categoryTotal
                );
            }

            categoryTotal.amount =
                    categoryTotal.amount.add(
                            transaction.getAmount()
                    );
        }

        // Sort categories by amount spent, highest first.
        List<CategoryTotal> sortedCategoryTotals =
                new ArrayList<>(categoryTotals.values());

        sortedCategoryTotals.sort(
                Comparator.comparing(
                        (CategoryTotal item) -> item.amount
                ).reversed()
        );

        // Populate category table.
        for (CategoryTotal item : sortedCategoryTotals) {

            categoryRows.add(
                    new CategoryRow(
                            item.category,
                            formatCurrency(item.amount)
                    )
            );
        }

        categorySummaryLabel.setText(
                categoryRows.size()
                + " spending categories found for "
                + selectedMonth.format(
                        DateTimeFormatter.ofPattern("MMMM yyyy")
                )
        );

        // Populate monthly transactions table.
        DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern("dd MMM yyyy");

        for (Transaction transaction : monthlyTransactions) {

            String amount =
                    formatCurrency(transaction.getAmount());

            if (transaction.getType().equals("Income")) {

                amount = "+" + amount;

            } else {

                amount = "-" + amount;
            }

            transactionRows.add(
                    new ReportTransactionRow(
                            transaction.getDate().format(dateFormatter),
                            transaction.getDescription(),
                            transaction.getCategory(),
                            transaction.getType(),
                            amount
                    )
            );
        }

        transactionSummaryLabel.setText(
                transactionRows.size()
                + " transactions recorded for "
                + selectedMonth.format(
                        DateTimeFormatter.ofPattern("MMMM yyyy")
                )
        );
    }

    // ==========================================
    // CURRENCY FORMATTING
    // ==========================================

    private String formatCurrency(BigDecimal amount) {

        NumberFormat formatter =
                NumberFormat.getCurrencyInstance(Locale.UK);

        return formatter.format(amount);
    }

    // ==========================================
    // CATEGORY TOTAL DATA
    // ==========================================

    private static class CategoryTotal {

        private final String category;

        private BigDecimal amount;

        private CategoryTotal(
                String category,
                BigDecimal amount) {

            this.category = category;

            this.amount = amount;
        }
    }

    // ==========================================
    // CATEGORY TABLE ROW
    // ==========================================

    public static class CategoryRow {

        private final String category;

        private final String amount;

        public CategoryRow(String category, String amount) {

            this.category = category;

            this.amount = amount;
        }

        public String getCategory() {
            return category;
        }

        public String getAmount() {
            return amount;
        }
    }

    // ==========================================
    // TRANSACTION TABLE ROW
    // ==========================================

    public static class ReportTransactionRow {

        private final String date;

        private final String description;

        private final String category;

        private final String type;

        private final String amount;

        public ReportTransactionRow(
                String date,
                String description,
                String category,
                String type,
                String amount) {

            this.date = date;

            this.description = description;

            this.category = category;

            this.type = type;

            this.amount = amount;
        }

        public String getDate() {
            return date;
        }

        public String getDescription() {
            return description;
        }

        public String getCategory() {
            return category;
        }

        public String getType() {
            return type;
        }

        public String getAmount() {
            return amount;
        }
    }
}
