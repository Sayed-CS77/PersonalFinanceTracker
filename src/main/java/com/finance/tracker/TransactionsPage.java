
package com.finance.tracker;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

public class TransactionsPage extends VBox {

    private final FinanceManager financeManager;

    private final TextField searchField;

    private final ComboBox<String> typeFilter;

    private final DatePicker monthFilter;

    private final TableView<Transaction> transactionsTable;

    private final ObservableList<Transaction> transactionRows =
            FXCollections.observableArrayList();

    private final Label resultsLabel;

    public TransactionsPage(FinanceManager financeManager) {

        this.financeManager = financeManager;

        searchField = new TextField();

        typeFilter = new ComboBox<>();

        monthFilter = new DatePicker();

        transactionsTable = new TableView<>();

        resultsLabel = new Label();

        buildPage();

        refreshTransactions();
    }

    // ==========================================
    // BUILD THE TRANSACTIONS PAGE
    // ==========================================

    private void buildPage() {

        setSpacing(22);

        getStyleClass().add("main-content");

        // Page heading.
        Label title = new Label("Transactions");

        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Search, filter and manage your income and expenses."
        );

        subtitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(5, title, subtitle);

        // Search field.
        searchField.setPromptText(
                "Search by category or description..."
        );

        searchField.setPrefWidth(300);

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        refreshTransactions()
        );

        // Transaction type filter.
        typeFilter.setItems(
                FXCollections.observableArrayList(
                        "All Types",
                        "Income",
                        "Expense"
                )
        );

        typeFilter.setValue("All Types");

        typeFilter.setPrefWidth(150);

        typeFilter.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        refreshTransactions()
        );

        // Month filter.
        monthFilter.setPromptText("Filter by month");

        monthFilter.setPrefWidth(170);

        monthFilter.setEditable(false);

        monthFilter.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        refreshTransactions()
        );

        // Clear filter button.
        Button clearFiltersButton = new Button("Clear Filters");

        clearFiltersButton.setOnAction(event -> {

            searchField.clear();

            typeFilter.setValue("All Types");

            monthFilter.setValue(null);
        });

        HBox filters = new HBox(
                12,
                searchField,
                typeFilter,
                monthFilter,
                clearFiltersButton
        );

        filters.setAlignment(Pos.CENTER_LEFT);

        // Action buttons.
        Button addButton = new Button("+ Add Transaction");

        addButton.getStyleClass().add("primary-button");

        addButton.setOnAction(
                event -> openAddTransactionDialog()
        );

        Button deleteButton = new Button("Delete Selected");

        deleteButton.setOnAction(
                event -> deleteSelectedTransaction()
        );

        // Disable delete until a row is selected.
        deleteButton.disableProperty().bind(
                transactionsTable.getSelectionModel()
                        .selectedItemProperty().isNull()
        );

        HBox actionButtons = new HBox(
                12,
                addButton,
                deleteButton
        );

        actionButtons.setAlignment(Pos.CENTER_LEFT);

        // Results count.
        resultsLabel.getStyleClass().add("card-note");

        // Transactions table.
        createTransactionsTable();

        // Table card.
        VBox tableCard = new VBox(15);

        tableCard.getStyleClass().add("card");

        Label tableTitle = new Label("Transaction Records");

        tableTitle.getStyleClass().add("section-title");

        tableCard.getChildren().addAll(
                tableTitle,
                resultsLabel,
                transactionsTable
        );

        VBox.setVgrow(tableCard, Priority.ALWAYS);

        VBox.setVgrow(transactionsTable, Priority.ALWAYS);

        getChildren().addAll(
                heading,
                filters,
                actionButtons,
                tableCard
        );
    }

    // ==========================================
    // CREATE THE TRANSACTIONS TABLE
    // ==========================================

    private void createTransactionsTable() {

        transactionsTable.setPlaceholder(
                new Label("No transactions match your filters.")
        );

        transactionsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        // Transaction ID column.
        TableColumn<Transaction, Long> idColumn =
                new TableColumn<>("ID");

        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("id")
        );

        // Date column.
        TableColumn<Transaction, String> dateColumn =
                new TableColumn<>("Date");

        dateColumn.setCellValueFactory(cellData -> {

            String date = cellData.getValue()
                    .getDate()
                    .format(
                            DateTimeFormatter.ofPattern("dd MMM yyyy")
                    );

            return new javafx.beans.property.SimpleStringProperty(date);
        });

        // Description column.
        TableColumn<Transaction, String> descriptionColumn =
                new TableColumn<>("Description");

        descriptionColumn.setCellValueFactory(
                new PropertyValueFactory<>("description")
        );

        // Category column.
        TableColumn<Transaction, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(
                new PropertyValueFactory<>("category")
        );

        // Type column.
        TableColumn<Transaction, String> typeColumn =
                new TableColumn<>("Type");

        typeColumn.setCellValueFactory(
                new PropertyValueFactory<>("type")
        );

        // Amount column.
        TableColumn<Transaction, String> amountColumn =
                new TableColumn<>("Amount");

        amountColumn.setCellValueFactory(cellData -> {

            Transaction transaction = cellData.getValue();

            String amount = formatCurrency(
                    transaction.getAmount()
            );

            if (transaction.getType().equals("Income")) {
                amount = "+" + amount;
            } else {
                amount = "-" + amount;
            }

            return new javafx.beans.property.SimpleStringProperty(
                    amount
            );
        });

        transactionsTable.getColumns().addAll(
                idColumn,
                dateColumn,
                descriptionColumn,
                categoryColumn,
                typeColumn,
                amountColumn
        );

        transactionsTable.setItems(transactionRows);

        transactionsTable.setPrefHeight(500);

        transactionsTable.setMinHeight(350);
    }

    // ==========================================
    // REFRESH AND FILTER TRANSACTIONS
    // ==========================================

    public void refreshTransactions() {

        transactionRows.clear();

        String keyword = searchField.getText();

        if (keyword == null) {
            keyword = "";
        }

        keyword = keyword.trim();

        String selectedType = typeFilter.getValue();

        YearMonth selectedMonth = null;

        if (monthFilter.getValue() != null) {

            selectedMonth = YearMonth.from(
                    monthFilter.getValue()
            );
        }

        // Start with matching search results.
        List<Transaction> candidates;

        if (keyword.isEmpty()) {

            candidates = financeManager.getTransactions();

        } else {

            candidates = financeManager.searchTransactions(keyword);
        }

        ArrayList<Transaction> filteredTransactions =
                new ArrayList<>();

        // Apply type and month filters.
        for (Transaction transaction : candidates) {

            boolean matchesType =
                    selectedType == null
                    || selectedType.equals("All Types")
                    || transaction.getType().equals(selectedType);

            boolean matchesMonth =
                    selectedMonth == null
                    || YearMonth.from(transaction.getDate())
                            .equals(selectedMonth);

            if (matchesType && matchesMonth) {

                filteredTransactions.add(transaction);
            }
        }

        // Display newest transactions first.
        filteredTransactions.sort(
                Comparator.comparing(Transaction::getDate)
                        .reversed()
        );

        transactionRows.setAll(filteredTransactions);

        resultsLabel.setText(
                "Showing " + filteredTransactions.size()
                + " of " + financeManager.getTransactionCount()
                + " transactions"
        );
    }

    // ==========================================
    // ADD A TRANSACTION
    // ==========================================

    private void openAddTransactionDialog() {

        AddTransactionDialog transactionDialog =
                new AddTransactionDialog();

        Window owner = getScene().getWindow();

        Optional<Transaction> result =
                transactionDialog.showDialog(owner);

        result.ifPresent(transaction -> {

            try {

                financeManager.addTransaction(transaction);

                refreshTransactions();

            } catch (IllegalStateException exception) {

                showError(
                        "Transaction Error",
                        "Could not save the transaction.\n\n"
                        + exception.getMessage()
                );
            }
        });
    }

    // ==========================================
    // DELETE A TRANSACTION
    // ==========================================

    private void deleteSelectedTransaction() {

        Transaction selectedTransaction =
                transactionsTable.getSelectionModel()
                        .getSelectedItem();

        if (selectedTransaction == null) {
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Confirm Deletion");

        confirmation.setHeaderText(
                "Delete this transaction?"
        );

        confirmation.setContentText(
                "Transaction ID: "
                + selectedTransaction.getId()
                + "\nDescription: "
                + selectedTransaction.getDescription()
                + "\nAmount: "
                + formatCurrency(selectedTransaction.getAmount())
                + "\n\nThis action cannot be undone."
        );

        Optional<ButtonType> result =
                confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            try {

                boolean deleted = financeManager.deleteTransaction(
                        selectedTransaction.getId()
                );

                if (deleted) {

                    refreshTransactions();

                } else {

                    showError(
                            "Deletion Error",
                            "The selected transaction could not be found."
                    );
                }

            } catch (IllegalStateException exception) {

                showError(
                        "Deletion Error",
                        "Could not delete the transaction.\n\n"
                        + exception.getMessage()
                );
            }
        }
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
    // ERROR MESSAGES
    // ==========================================

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);

        alert.setHeaderText(title);

        alert.setContentText(message);

        alert.showAndWait();
    }
}
