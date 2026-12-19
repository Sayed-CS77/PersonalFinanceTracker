
package com.finance.tracker;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FinanceTrackerApp extends Application {

    // ==========================================
    // APPLICATION FIELDS
    // ==========================================

    private FinanceManager financeManager;

    // Dashboard summary labels.
    private Label balanceValueLabel;

    private Label incomeValueLabel;

    private Label expenseValueLabel;

    // Transactions table.
    private TableView<TransactionRow> transactionsTable;

    private final ObservableList<TransactionRow> transactionRows =
            FXCollections.observableArrayList();


    // ==========================================
    // START THE APPLICATION
    // ==========================================

    @Override
    public void start(Stage primaryStage) {

        // Initialise SQLite and repositories.
        try {

            DatabaseManager databaseManager =
                    new DatabaseManager();

            TransactionRepository transactionRepository =
                    new TransactionRepository(databaseManager);

            BudgetRepository budgetRepository =
                    new BudgetRepository(databaseManager);

            financeManager = new FinanceManager(
                    transactionRepository,
                    budgetRepository
            );

        } catch (Exception exception) {

            exception.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);

            alert.setTitle("Database Error");

            alert.setHeaderText(
                    "Personal Finance Tracker could not start"
            );

            alert.setContentText(
                    "The database could not be initialised.\n\n"
                    + exception.getMessage()
            );

            alert.showAndWait();

            return;
        }

        // Main application layout.
        BorderPane root = new BorderPane();

        // Create sidebar.
        VBox sidebar = createSidebar(root);

        root.setLeft(sidebar);

        // Display dashboard initially.
        showPage(root, createDashboard());

        // Create scene.
        Scene scene = new Scene(root, 1200, 800);

        // Load dashboard CSS.
        var stylesheet =
                getClass().getResource("/css/dashboard.css");

        if (stylesheet != null) {

            scene.getStylesheets().add(
                    stylesheet.toExternalForm()
            );

        } else {

            System.out.println(
                    "Error: dashboard.css could not be found."
            );
        }

        // Configure application window.
        primaryStage.setTitle("Personal Finance Tracker");

        primaryStage.setScene(scene);

        primaryStage.setMinWidth(950);

        primaryStage.setMinHeight(650);

        primaryStage.show();
    }


    // ==========================================
    // NAVIGATION SIDEBAR
    // ==========================================

    private VBox createSidebar(BorderPane root) {

        VBox sidebar = new VBox(12);

        sidebar.getStyleClass().add("sidebar");

        Label appName = new Label("Finance Tracker");

        appName.getStyleClass().add("app-name");

        // Navigation buttons.
        Button dashboardButton =
                createNavigationButton("Dashboard", true);

        Button transactionsButton =
                createNavigationButton("Transactions", false);

        Button budgetsButton =
                createNavigationButton("Budgets", false);

        Button reportsButton =
                createNavigationButton("Reports", false);

        Button settingsButton =
                createNavigationButton("Settings", false);


        // ==========================================
        // DASHBOARD NAVIGATION
        // ==========================================

        dashboardButton.setOnAction(event -> {

            setActiveNavigation(
                    dashboardButton,
                    dashboardButton,
                    transactionsButton,
                    budgetsButton,
                    reportsButton,
                    settingsButton
            );

            showPage(root, createDashboard());
        });


        // ==========================================
        // TRANSACTIONS NAVIGATION
        // ==========================================

        transactionsButton.setOnAction(event -> {

            setActiveNavigation(
                    transactionsButton,
                    dashboardButton,
                    transactionsButton,
                    budgetsButton,
                    reportsButton,
                    settingsButton
            );

            TransactionsPage transactionsPage =
                    new TransactionsPage(financeManager);

            showPage(root, transactionsPage);
        });


        // ==========================================
        // BUDGETS NAVIGATION
        // ==========================================

        budgetsButton.setOnAction(event -> {

            setActiveNavigation(
                    budgetsButton,
                    dashboardButton,
                    transactionsButton,
                    budgetsButton,
                    reportsButton,
                    settingsButton
            );

            BudgetPage budgetPage =
                    new BudgetPage(financeManager);

            showPage(root, budgetPage);
        });


        // ==========================================
        // REPORTS NAVIGATION
        // ==========================================

        reportsButton.setOnAction(event -> {

            setActiveNavigation(
                    reportsButton,
                    dashboardButton,
                    transactionsButton,
                    budgetsButton,
                    reportsButton,
                    settingsButton
            );

            ReportsPage reportsPage =
                    new ReportsPage(financeManager);

            showPage(root, reportsPage);
        });


        // Add navigation buttons to the sidebar.
        sidebar.getChildren().addAll(
                appName,
                dashboardButton,
                transactionsButton,
                budgetsButton,
                reportsButton,
                settingsButton
        );

        return sidebar;
    }


    // ==========================================
    // CREATE A NAVIGATION BUTTON
    // ==========================================

    private Button createNavigationButton(
            String text,
            boolean active) {

        Button button = new Button(text);

        button.getStyleClass().add("nav-button");

        if (active) {

            button.getStyleClass().add("nav-button-active");
        }

        button.setMaxWidth(Double.MAX_VALUE);

        return button;
    }


    // ==========================================
    // HIGHLIGHT THE SELECTED NAVIGATION BUTTON
    // ==========================================

    private void setActiveNavigation(
            Button selectedButton,
            Button... navigationButtons) {

        for (Button button : navigationButtons) {

            button.getStyleClass().remove(
                    "nav-button-active"
            );
        }

        selectedButton.getStyleClass().add(
                "nav-button-active"
        );
    }


    // ==========================================
    // DISPLAY A PAGE INSIDE A SCROLLABLE AREA
    // ==========================================

    private void showPage(BorderPane root, VBox page) {

        ScrollPane scrollPane = new ScrollPane(page);

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        root.setCenter(scrollPane);
    }


    // ==========================================
    // DASHBOARD
    // ==========================================

    private VBox createDashboard() {

        VBox content = new VBox(22);

        content.getStyleClass().add("main-content");

        // Dashboard heading.
        Label title = new Label("Financial Overview");

        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Welcome to your personal finance dashboard."
        );

        subtitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(5, title, subtitle);


        // Summary values.
        balanceValueLabel = new Label("£0.00");

        incomeValueLabel = new Label("£0.00");

        expenseValueLabel = new Label("£0.00");


        // Summary cards.
        HBox summaryCards = new HBox(15);

        VBox balanceCard = createSummaryCard(
                "Total Balance",
                balanceValueLabel,
                "All recorded transactions"
        );

        VBox incomeCard = createSummaryCard(
                "Total Income",
                incomeValueLabel,
                "All recorded income"
        );

        VBox expenseCard = createSummaryCard(
                "Total Expenses",
                expenseValueLabel,
                "All recorded expenses"
        );

        summaryCards.getChildren().addAll(
                balanceCard,
                incomeCard,
                expenseCard
        );

        for (Node card : summaryCards.getChildren()) {

            HBox.setHgrow(card, Priority.ALWAYS);
        }


        // Chart.
        VBox chartCard = createChartCard();

        // Recent transactions.
        VBox transactionsCard = createTransactionsCard();

        content.getChildren().addAll(
                heading,
                summaryCards,
                chartCard,
                transactionsCard
        );

        // Load current financial information.
        refreshDashboard();

        return content;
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
    // INCOME AND EXPENSES CHART
    // ==========================================

    private VBox createChartCard() {

        VBox card = new VBox(15);

        card.getStyleClass().add("card");

        Label title = new Label(
                "Income vs Expenses (illustrative data)"
        );

        title.getStyleClass().add("section-title");

        CategoryAxis xAxis = new CategoryAxis();

        xAxis.setLabel("Month");

        NumberAxis yAxis = new NumberAxis();

        yAxis.setLabel("Amount (£)");

        BarChart<String, Number> chart =
                new BarChart<>(xAxis, yAxis);

        chart.setLegendVisible(true);

        chart.setAnimated(false);

        chart.setPrefHeight(280);

        chart.setCategoryGap(30);


        // Illustrative income data.
        XYChart.Series<String, Number> incomeSeries =
                new XYChart.Series<>();

        incomeSeries.setName("Income");

        incomeSeries.getData().add(
                new XYChart.Data<>("September", 3500)
        );

        incomeSeries.getData().add(
                new XYChart.Data<>("October", 4200)
        );

        incomeSeries.getData().add(
                new XYChart.Data<>("November", 3900)
        );

        incomeSeries.getData().add(
                new XYChart.Data<>("December", 5500)
        );


        // Illustrative expense data.
        XYChart.Series<String, Number> expenseSeries =
                new XYChart.Series<>();

        expenseSeries.setName("Expenses");

        expenseSeries.getData().add(
                new XYChart.Data<>("September", 1800)
        );

        expenseSeries.getData().add(
                new XYChart.Data<>("October", 2200)
        );

        expenseSeries.getData().add(
                new XYChart.Data<>("November", 1600)
        );

        expenseSeries.getData().add(
                new XYChart.Data<>("December", 1250)
        );

        chart.getData().add(incomeSeries);

        chart.getData().add(expenseSeries);

        card.getChildren().addAll(title, chart);

        return card;
    }


    // ==========================================
    // RECENT TRANSACTIONS TABLE
    // ==========================================

    private VBox createTransactionsCard() {

        VBox card = new VBox(15);

        card.getStyleClass().add("card");

        Label title = new Label("Recent Transactions");

        title.getStyleClass().add("section-title");

        transactionsTable = new TableView<>();

        transactionsTable.setPlaceholder(
                new Label(
                        "No transactions yet. "
                        + "Select + Add Transaction to begin."
                )
        );

        transactionsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );


        // Date column.
        TableColumn<TransactionRow, String> dateColumn =
                new TableColumn<>("Date");

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("date")
        );


        // Description column.
        TableColumn<TransactionRow, String> descriptionColumn =
                new TableColumn<>("Description");

        descriptionColumn.setCellValueFactory(
                new PropertyValueFactory<>("description")
        );


        // Category column.
        TableColumn<TransactionRow, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(
                new PropertyValueFactory<>("category")
        );


        // Type column.
        TableColumn<TransactionRow, String> typeColumn =
                new TableColumn<>("Type");

        typeColumn.setCellValueFactory(
                new PropertyValueFactory<>("type")
        );


        // Amount column.
        TableColumn<TransactionRow, String> amountColumn =
                new TableColumn<>("Amount");

        amountColumn.setCellValueFactory(
                new PropertyValueFactory<>("amount")
        );


        // Add table columns.
        transactionsTable.getColumns().addAll(
                dateColumn,
                descriptionColumn,
                categoryColumn,
                typeColumn,
                amountColumn
        );

        transactionsTable.setItems(transactionRows);


        // Add transaction button.
        Button addButton = new Button("+ Add Transaction");

        addButton.getStyleClass().add("primary-button");

        addButton.setOnAction(
                event -> openAddTransactionDialog(card)
        );


        HBox headingRow = new HBox(
                15,
                title,
                addButton
        );

        headingRow.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(title, Priority.ALWAYS);

        VBox.setVgrow(transactionsTable, Priority.ALWAYS);

        card.getChildren().addAll(
                headingRow,
                transactionsTable
        );

        return card;
    }


    // ==========================================
    // ADD TRANSACTION DIALOG
    // ==========================================

    private void openAddTransactionDialog(VBox parent) {

        AddTransactionDialog transactionDialog =
                new AddTransactionDialog();

        Optional<Transaction> result =
                transactionDialog.showDialog(
                        parent.getScene().getWindow()
                );


        // Save the transaction and refresh the dashboard.
        result.ifPresent(transaction -> {

            try {

                financeManager.addTransaction(transaction);

                refreshDashboard();

            } catch (IllegalStateException exception) {

                exception.printStackTrace();

                Alert alert = new Alert(Alert.AlertType.ERROR);

                alert.setTitle("Transaction Error");

                alert.setHeaderText(
                        "Could not save the transaction"
                );

                alert.setContentText(
                        exception.getMessage()
                );

                alert.showAndWait();
            }
        });
    }


    // ==========================================
    // REFRESH DASHBOARD
    // ==========================================

    private void refreshDashboard() {

        // Update financial summaries.
        balanceValueLabel.setText(
                formatCurrency(financeManager.getBalance())
        );

        incomeValueLabel.setText(
                formatCurrency(financeManager.getTotalIncome())
        );

        expenseValueLabel.setText(
                formatCurrency(financeManager.getTotalExpenses())
        );


        // Sort transactions newest first.
        financeManager.sortTransactionsByDate();

        // Clear the previous table contents.
        transactionRows.clear();

        DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern("dd MMM yyyy");


        // Populate the table using actual transactions.
        for (Transaction transaction :
                financeManager.getTransactions()) {

            String formattedAmount =
                    formatCurrency(transaction.getAmount());

            if (transaction.getType().equals("Income")) {

                formattedAmount = "+" + formattedAmount;

            } else {

                formattedAmount = "-" + formattedAmount;
            }


            TransactionRow row = new TransactionRow(
                    transaction.getDate().format(dateFormatter),
                    transaction.getDescription(),
                    transaction.getCategory(),
                    transaction.getType(),
                    formattedAmount
            );

            transactionRows.add(row);
        }
    }


    // ==========================================
    // CURRENCY FORMATTING
    // ==========================================

    private String formatCurrency(BigDecimal amount) {

        NumberFormat currencyFormatter =
                NumberFormat.getCurrencyInstance(Locale.UK);

        return currencyFormatter.format(amount);
    }


    // ==========================================
    // TRANSACTION TABLE ROW DATA CLASS
    // ==========================================

    public static class TransactionRow {

        private final String date;

        private final String description;

        private final String category;

        private final String type;

        private final String amount;


        public TransactionRow(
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


    // ==========================================
    // APPLICATION ENTRY POINT
    // ==========================================

    public static void main(String[] args) {

        launch(args);
    }
}
