
package com.finance.tracker;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class BudgetPage extends VBox {

    private final FinanceManager financeManager;

    private final DatePicker monthPicker;

    private final TableView<BudgetRow> budgetsTable;

    private final ObservableList<BudgetRow> budgetRows =
            FXCollections.observableArrayList();

    private final Label summaryLabel;

    public BudgetPage(FinanceManager financeManager) {

        this.financeManager = financeManager;

        monthPicker = new DatePicker(LocalDate.now());

        budgetsTable = new TableView<>();

        summaryLabel = new Label();

        buildPage();

        refreshBudgets();
    }

    // ==========================================
    // BUILD THE BUDGET PAGE
    // ==========================================

    private void buildPage() {

        setSpacing(22);

        getStyleClass().add("main-content");

        // Page heading.
        Label title = new Label("Monthly Budgets");

        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Create budgets and monitor your monthly spending."
        );

        subtitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(5, title, subtitle);

        // Month selection.
        Label monthLabel = new Label("Select month:");

        monthPicker.setEditable(false);

        monthPicker.setPrefWidth(180);

        monthPicker.valueProperty().addListener(
                (observable, oldValue, newValue) -> refreshBudgets()
        );

        // Create budget button.
        Button addBudgetButton = new Button("+ Create / Update Budget");

        addBudgetButton.getStyleClass().add("primary-button");

        addBudgetButton.setOnAction(
                event -> openBudgetDialog()
        );

        HBox controls = new HBox(
                12,
                monthLabel,
                monthPicker,
                addBudgetButton
        );

        controls.setAlignment(Pos.CENTER_LEFT);

        // Budget summary.
        summaryLabel.getStyleClass().add("section-title");

        // Budget table.
        createBudgetsTable();

        VBox tableCard = new VBox(15);

        tableCard.getStyleClass().add("card");

        Label tableTitle = new Label("Your Monthly Budgets");

        tableTitle.getStyleClass().add("section-title");

        tableCard.getChildren().addAll(
                tableTitle,
                summaryLabel,
                budgetsTable
        );

        getChildren().addAll(
                heading,
                controls,
                tableCard
        );
    }

    // ==========================================
    // CREATE THE BUDGET TABLE
    // ==========================================

    private void createBudgetsTable() {

        budgetsTable.setPlaceholder(
                new Label(
                        "No budgets found for this month. "
                        + "Select Create / Update Budget to begin."
                )
        );

        budgetsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        // Category column.
        TableColumn<BudgetRow, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(
                new PropertyValueFactory<>("category")
        );

        // Budget amount column.
        TableColumn<BudgetRow, String> budgetColumn =
                new TableColumn<>("Monthly Budget");

        budgetColumn.setCellValueFactory(
                new PropertyValueFactory<>("budgetAmount")
        );

        // Actual spending column.
        TableColumn<BudgetRow, String> spendingColumn =
                new TableColumn<>("Spent");

        spendingColumn.setCellValueFactory(
                new PropertyValueFactory<>("spent")
        );

        // Remaining amount column.
        TableColumn<BudgetRow, String> remainingColumn =
                new TableColumn<>("Remaining");

        remainingColumn.setCellValueFactory(
                new PropertyValueFactory<>("remaining")
        );

        // Budget status column.
        TableColumn<BudgetRow, String> statusColumn =
                new TableColumn<>("Status");

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );

        budgetsTable.getColumns().addAll(
                categoryColumn,
                budgetColumn,
                spendingColumn,
                remainingColumn,
                statusColumn
        );

        budgetsTable.setItems(budgetRows);

        budgetsTable.setPrefHeight(450);

        budgetsTable.setMinHeight(300);
    }

    // ==========================================
    // OPEN THE CREATE / UPDATE BUDGET FORM
    // ==========================================

    private void openBudgetDialog() {

        if (monthPicker.getValue() == null) {

            showError(
                    "Month Required",
                    "Please select a month first."
            );

            return;
        }

        YearMonth selectedMonth =
                YearMonth.from(monthPicker.getValue());

        Dialog<Budget> dialog = new Dialog<>();

        dialog.setTitle("Monthly Budget");

        dialog.setHeaderText(
                "Create or update a budget for "
                + selectedMonth.format(
                        DateTimeFormatter.ofPattern("MMMM yyyy")
                )
        );

        ButtonType saveButtonType = new ButtonType(
                "Save Budget",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButtonType,
                ButtonType.CANCEL
        );

        // Category field.
        TextField categoryField = new TextField();

        categoryField.setPromptText("e.g. Groceries");

        // Amount field.
        TextField amountField = new TextField();

        amountField.setPromptText("e.g. 300.00");

        // Arrange form fields.
        GridPane form = new GridPane();

        form.setHgap(12);

        form.setVgap(15);

        form.setPadding(new Insets(20));

        form.add(new Label("Category:"), 0, 0);

        form.add(categoryField, 1, 0);

        form.add(new Label("Monthly amount (£):"), 0, 1);

        form.add(amountField, 1, 1);

        Label monthValue = new Label(
                selectedMonth.format(
                        DateTimeFormatter.ofPattern("MMMM yyyy")
                )
        );

        form.add(new Label("Budget month:"), 0, 2);

        form.add(monthValue, 1, 2);

        dialog.getDialogPane().setContent(form);

        // Set a useful dialog width.
        dialog.getDialogPane().setPrefWidth(430);

        // Validate the fields before allowing the dialog to close.
        Node saveButtonNode =
                dialog.getDialogPane().lookupButton(saveButtonType);

        Button saveButton = (Button) saveButtonNode;

        saveButton.addEventFilter(
                ActionEvent.ACTION,
                event -> {

                    String category =
                            categoryField.getText().trim();

                    String amountText =
                            amountField.getText().trim();

                    if (category.isEmpty()) {

                        showError(
                                "Category Required",
                                "Please enter a budget category."
                        );

                        event.consume();

                        return;
                    }

                    if (amountText.isEmpty()) {

                        showError(
                                "Amount Required",
                                "Please enter a monthly budget amount."
                        );

                        event.consume();

                        return;
                    }

                    try {

                        BigDecimal amount =
                                new BigDecimal(amountText);

                        if (amount.compareTo(BigDecimal.ZERO) <= 0) {

                            showError(
                                    "Invalid Amount",
                                    "The budget amount must be greater than zero."
                            );

                            event.consume();

                            return;
                        }

                        if (amount.scale() > 2) {

                            showError(
                                    "Invalid Amount",
                                    "Please enter no more than two decimal places."
                            );

                            event.consume();
                        }

                    } catch (NumberFormatException exception) {

                        showError(
                                "Invalid Amount",
                                "Please enter a valid number, such as 300 or 300.50."
                        );

                        event.consume();
                    }
                }
        );

        // Create the Budget object when Save is clicked.
        dialog.setResultConverter(
                dialogButton -> {

                    if (dialogButton == saveButtonType) {

                        String category =
                                categoryField.getText().trim();

                        BigDecimal amount =
                                new BigDecimal(
                                        amountField.getText().trim()
                                );

                        return new Budget(
                                category,
                                amount,
                                selectedMonth
                        );
                    }

                    return null;
                }
        );

        // Display the dialog.
        Optional<Budget> result = dialog.showAndWait();

        // Save the budget using FinanceManager.
        result.ifPresent(budget -> {

            try {

                financeManager.addOrUpdateBudget(budget);

                refreshBudgets();

            } catch (IllegalStateException exception) {

                showError(
                        "Budget Saving Error",
                        exception.getMessage()
                );
            }
        });
    }

    // ==========================================
    // REFRESH THE BUDGET TABLE
    // ==========================================

    public void refreshBudgets() {

        budgetRows.clear();

        if (monthPicker.getValue() == null) {

            summaryLabel.setText("Please select a month.");

            return;
        }

        YearMonth selectedMonth =
                YearMonth.from(monthPicker.getValue());

        BigDecimal totalBudget = BigDecimal.ZERO;

        BigDecimal totalSpending = BigDecimal.ZERO;

        // Retrieve budgets for the selected month.
        for (Budget budget :
                financeManager.getBudgetsForMonth(selectedMonth)) {

            BigDecimal remaining =
                    financeManager.getBudgetRemaining(budget);

            BigDecimal spending =
                    budget.getAmount().subtract(remaining);

            String status;

            if (financeManager.isBudgetExceeded(budget)) {

                status = "Over budget";

            } else {

                status = "Within budget";
            }

            // Format amounts in GBP.
            String formattedBudget =
                    formatCurrency(budget.getAmount());

            String formattedSpending =
                    formatCurrency(spending);

            String formattedRemaining =
                    formatCurrency(remaining);

            BudgetRow row = new BudgetRow(
                    budget.getCategory(),
                    formattedBudget,
                    formattedSpending,
                    formattedRemaining,
                    status
            );

            budgetRows.add(row);

            totalBudget = totalBudget.add(
                    budget.getAmount()
            );

            totalSpending = totalSpending.add(spending);
        }

        BigDecimal totalRemaining =
                totalBudget.subtract(totalSpending);

        summaryLabel.setText(
                "Budgets: " + budgetRows.size()
                + "     |     Total budget: "
                + formatCurrency(totalBudget)
                + "     |     Total spent: "
                + formatCurrency(totalSpending)
                + "     |     Remaining: "
                + formatCurrency(totalRemaining)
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
    // DISPLAY ERROR MESSAGES
    // ==========================================

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);

        alert.setHeaderText(title);

        alert.setContentText(message);

        alert.showAndWait();
    }

    // ==========================================
    // TABLE ROW DATA CLASS
    // ==========================================

    public static class BudgetRow {

        private final String category;

        private final String budgetAmount;

        private final String spent;

        private final String remaining;

        private final String status;

        public BudgetRow(
                String category,
                String budgetAmount,
                String spent,
                String remaining,
                String status) {

            this.category = category;

            this.budgetAmount = budgetAmount;

            this.spent = spent;

            this.remaining = remaining;

            this.status = status;
        }

        public String getCategory() {
            return category;
        }

        public String getBudgetAmount() {
            return budgetAmount;
        }

        public String getSpent() {
            return spent;
        }

        public String getRemaining() {
            return remaining;
        }

        public String getStatus() {
            return status;
        }
    }
}
