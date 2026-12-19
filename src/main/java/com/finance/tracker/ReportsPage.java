
package com.finance.tracker;

import java.io.File;
import java.io.IOException;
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
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

public class ReportsPage extends VBox {

    // ==========================================
    // APPLICATION FIELDS
    // ==========================================

    private final FinanceManager financeManager;

    private final DatePicker monthPicker;

    // Summary labels.
    private final Label incomeValueLabel;

    private final Label expenseValueLabel;

    private final Label balanceValueLabel;

    private final Label transactionCountLabel;

    // Report summary labels.
    private final Label categorySummaryLabel;

    private final Label transactionSummaryLabel;

    // Tables.
    private final TableView<CategoryRow> categoryTable;

    private final TableView<ReportTransactionRow> transactionsTable;

    // Table data.
    private final ObservableList<CategoryRow> categoryRows =
            FXCollections.observableArrayList();

    private final ObservableList<ReportTransactionRow> transactionRows =
            FXCollections.observableArrayList();


    // ==========================================
    // CONSTRUCTOR
    // ==========================================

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


        // ==========================================
        // MONTH SELECTION
        // ==========================================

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


        // ==========================================
        // EXPORT BUTTONS
        // ==========================================

        Button exportCsvButton = new Button("Export CSV");

        Button exportPdfButton = new Button("Export PDF");

        exportCsvButton.getStyleClass().add("primary-button");

        exportPdfButton.getStyleClass().add("primary-button");

        exportCsvButton.setOnAction(
                event -> exportReport(false)
        );

        exportPdfButton.setOnAction(
                event -> exportReport(true)
        );

        HBox exportControls = new HBox(
                12,
                exportCsvButton,
                exportPdfButton
        );

        exportControls.setAlignment(Pos.CENTER_LEFT);


        // ==========================================
        // SUMMARY CARDS
        // ==========================================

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

        for (Node card : summaryCards.getChildren()) {

            HBox.setHgrow(card, Priority.ALWAYS);
        }


        // ==========================================
        // CATEGORY SPENDING SECTION
        // ==========================================

        VBox categoryCard = createCategoryCard();


        // ==========================================
        // MONTHLY TRANSACTIONS SECTION
        // ==========================================

        VBox transactionsCard = createTransactionsCard();


        // Add everything to the page.
        getChildren().addAll(
                heading,
                monthControls,
                exportControls,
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


        // Category column.
        TableColumn<CategoryRow, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(
                new PropertyValueFactory<>("category")
        );


        // Spending column.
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

        Label title = new Label(
                "Transactions for Selected Month"
        );

        title.getStyleClass().add("section-title");

        transactionSummaryLabel.getStyleClass().add("card-note");

        transactionsTable.setPlaceholder(
                new Label("No transactions recorded for this month.")
        );

        transactionsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );


        // Date column.
        TableColumn<ReportTransactionRow, String> dateColumn =
                new TableColumn<>("Date");

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("date")
        );


        // Description column.
        TableColumn<ReportTransactionRow, String> descriptionColumn =
                new TableColumn<>("Description");

        descriptionColumn.setCellValueFactory(
                new PropertyValueFactory<>("description")
        );


        // Category column.
        TableColumn<ReportTransactionRow, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(
                new PropertyValueFactory<>("category")
        );


        // Type column.
        TableColumn<ReportTransactionRow, String> typeColumn =
                new TableColumn<>("Type");

        typeColumn.setCellValueFactory(
                new PropertyValueFactory<>("type")
        );


        // Amount column.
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


        // Calculate monthly totals.
        BigDecimal income =
                financeManager.getMonthlyIncome(selectedMonth);

        BigDecimal expenses =
                financeManager.getMonthlyExpenses(selectedMonth);

        BigDecimal balance =
                financeManager.getMonthlyBalance(selectedMonth);

        int transactionCount =
                financeManager.getMonthlyTransactionCount(selectedMonth);


        // Update summary cards.
        incomeValueLabel.setText(
                formatCurrency(income)
        );

        expenseValueLabel.setText(
                formatCurrency(expenses)
        );

        balanceValueLabel.setText(
                formatCurrency(balance)
        );

        transactionCountLabel.setText(
                String.valueOf(transactionCount)
        );


        // Retrieve monthly transactions.
        ArrayList<Transaction> monthlyTransactions =
                financeManager.getTransactionsForMonth(selectedMonth);

        monthlyTransactions.sort(
                Comparator.comparing(Transaction::getDate).reversed()
        );


        // ==========================================
        // CALCULATE SPENDING BY CATEGORY
        // ==========================================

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


        // Sort categories by spending, highest first.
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


        // ==========================================
        // POPULATE MONTHLY TRANSACTIONS TABLE
        // ==========================================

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
    // EXPORT MONTHLY REPORT
    // ==========================================

    private void exportReport(boolean pdf) {

        if (monthPicker.getValue() == null) {

            showExportMessage(
                    Alert.AlertType.ERROR,
                    "Month Required",
                    "Please select a report month."
            );

            return;
        }

        YearMonth selectedMonth =
                YearMonth.from(monthPicker.getValue());

        String extension = pdf ? ".pdf" : ".csv";

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle(
                pdf
                ? "Export Financial Report as PDF"
                : "Export Financial Report as CSV"
        );

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        pdf ? "PDF Files" : "CSV Files",
                        "*" + extension
                )
        );

        fileChooser.setInitialFileName(
                "finance-report-" + selectedMonth + extension
        );

        File selectedFile =
                fileChooser.showSaveDialog(getScene().getWindow());


        // User cancelled the save dialog.
        if (selectedFile == null) {

            return;
        }


        // Add the extension if the user omitted it.
        String fileName = selectedFile.getName()
                .toLowerCase(Locale.ROOT);

        if (!fileName.endsWith(extension)) {

            selectedFile = new File(
                    selectedFile.getParentFile(),
                    selectedFile.getName() + extension
            );
        }


        // Export selected format.
        try {

            if (pdf) {

                ReportExportService.exportPdf(
                        selectedFile.toPath(),
                        financeManager,
                        selectedMonth
                );

            } else {

                ReportExportService.exportCsv(
                        selectedFile.toPath(),
                        financeManager,
                        selectedMonth
                );
            }

            showExportMessage(
                    Alert.AlertType.INFORMATION,
                    "Export Successful",
                    "Your report has been saved successfully:\n\n"
                    + selectedFile.getAbsolutePath()
            );

        } catch (IOException exception) {

            exception.printStackTrace();

            showExportMessage(
                    Alert.AlertType.ERROR,
                    "Export Failed",
                    "The report could not be saved.\n\n"
                    + exception.getMessage()
            );
        }
    }


    // ==========================================
    // EXPORT NOTIFICATION
    // ==========================================

    private void showExportMessage(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);

        alert.setHeaderText(title);

        alert.setContentText(message);

        alert.showAndWait();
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

        public CategoryRow(
                String category,
                String amount) {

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
