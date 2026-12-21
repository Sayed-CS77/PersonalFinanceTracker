package com.finance.tracker;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.YearMonth;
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
import javafx.scene.image.Image;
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

    private FinanceManager financeManager;
    private DatabaseManager databaseManager;

    private Label balanceValueLabel;
    private Label incomeValueLabel;
    private Label expenseValueLabel;

    private XYChart.Series<String, Number> dashboardIncomeSeries;
    private XYChart.Series<String, Number> dashboardExpenseSeries;

    private TableView<TransactionRow> transactionsTable;

    private final ObservableList<TransactionRow> transactionRows =
            FXCollections.observableArrayList();

    @Override
    public void start(Stage primaryStage) {
        // Initialise the local database and repositories.
        try {
            databaseManager = new DatabaseManager();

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
            alert.setHeaderText("Personal Finance Tracker could not start");
            alert.setContentText(
                    "The database could not be initialised.\n\n"
                    + exception.getMessage()
            );
            alert.showAndWait();
            return;
        }

        BorderPane root = new BorderPane();
        root.setLeft(createSidebar(root));
        showPage(root, createDashboard());

        Scene scene = new Scene(root, 1200, 800);
        var stylesheet = getClass().getResource("/css/dashboard.css");
        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        } else {
            System.out.println("Warning: dashboard.css could not be found.");
        }

        primaryStage.setTitle("Personal Finance Tracker");
        var appIcon = getClass().getResource("/images/PersonalFinanceTracker-icon.png");
        if (appIcon != null) {
            primaryStage.getIcons().add(new Image(appIcon.toExternalForm()));
        }
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(950);
        primaryStage.setMinHeight(650);
        primaryStage.show();
    }

    // ==========================================
    // NAVIGATION
    // ==========================================

    private VBox createSidebar(BorderPane root) {
        VBox sidebar = new VBox(12);
        sidebar.getStyleClass().add("sidebar");

        Label appName = new Label("Finance Tracker");
        appName.getStyleClass().add("app-name");

        Button dashboardButton = createNavigationButton("Dashboard", true);
        Button transactionsButton = createNavigationButton("Transactions", false);
        Button budgetsButton = createNavigationButton("Budgets", false);
        Button reportsButton = createNavigationButton("Reports", false);
        Button settingsButton = createNavigationButton("Settings", false);

        dashboardButton.setOnAction(event -> {
            setActiveNavigation(dashboardButton,
                    dashboardButton, transactionsButton, budgetsButton,
                    reportsButton, settingsButton);
            showPage(root, createDashboard());
        });

        transactionsButton.setOnAction(event -> {
            setActiveNavigation(transactionsButton,
                    dashboardButton, transactionsButton, budgetsButton,
                    reportsButton, settingsButton);
            showPage(root, new TransactionsPage(financeManager));
        });

        budgetsButton.setOnAction(event -> {
            setActiveNavigation(budgetsButton,
                    dashboardButton, transactionsButton, budgetsButton,
                    reportsButton, settingsButton);
            showPage(root, new BudgetPage(financeManager));
        });

        reportsButton.setOnAction(event -> {
            setActiveNavigation(reportsButton,
                    dashboardButton, transactionsButton, budgetsButton,
                    reportsButton, settingsButton);
            showPage(root, new ReportsPage(financeManager));
        });

        settingsButton.setOnAction(event -> {
            setActiveNavigation(settingsButton,
                    dashboardButton, transactionsButton, budgetsButton,
                    reportsButton, settingsButton);
            showPage(root, new SettingsPage(
                    financeManager,
                    databaseManager.getDatabaseFile()
            ));
        });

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

    private Button createNavigationButton(String text, boolean active) {
        Button button = new Button(text);
        button.getStyleClass().add("nav-button");
        if (active) {
            button.getStyleClass().add("nav-button-active");
        }
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private void setActiveNavigation(
            Button selectedButton,
            Button... navigationButtons) {
        for (Button button : navigationButtons) {
            button.getStyleClass().remove("nav-button-active");
        }
        selectedButton.getStyleClass().add("nav-button-active");
    }

    private void showPage(BorderPane root, VBox page) {
        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setCenter(scrollPane);
    }

    // ==========================================
    // DASHBOARD
    // ==========================================

    private VBox createDashboard() {
        VBox content = new VBox(22);
        content.getStyleClass().add("main-content");

        Label title = new Label("Financial Overview");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Welcome to your personal finance dashboard."
        );
        subtitle.getStyleClass().add("subtitle");
        VBox heading = new VBox(5, title, subtitle);

        balanceValueLabel = new Label("£0.00");
        incomeValueLabel = new Label("£0.00");
        expenseValueLabel = new Label("£0.00");

        HBox summaryCards = new HBox(15);
        VBox balanceCard = createSummaryCard(
                "Total Balance", balanceValueLabel, "All recorded transactions");
        VBox incomeCard = createSummaryCard(
                "Total Income", incomeValueLabel, "All recorded income");
        VBox expenseCard = createSummaryCard(
                "Total Expenses", expenseValueLabel, "All recorded expenses");

        summaryCards.getChildren().addAll(balanceCard, incomeCard, expenseCard);
        for (Node card : summaryCards.getChildren()) {
            HBox.setHgrow(card, Priority.ALWAYS);
        }

        VBox chartCard = createChartCard();
        VBox transactionsCard = createTransactionsCard();

        content.getChildren().addAll(
                heading, summaryCards, chartCard, transactionsCard);

        refreshDashboard();
        return content;
    }

    private VBox createSummaryCard(String title, Label value, String note) {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");

        Label cardTitle = new Label(title);
        cardTitle.getStyleClass().add("card-title");
        value.getStyleClass().add("card-value");

        Label cardNote = new Label(note);
        cardNote.getStyleClass().add("card-note");

        card.getChildren().addAll(cardTitle, value, cardNote);
        return card;
    }

    // The chart now uses real transactions for the most recent six months.
    private VBox createChartCard() {
        VBox card = new VBox(15);
        card.getStyleClass().add("card");

        Label title = new Label("Income vs Expenses — Last 6 Months");
        title.getStyleClass().add("section-title");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Month");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Amount (£)");
        yAxis.setForceZeroInRange(true);

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setLegendVisible(true);
        chart.setAnimated(false);
        chart.setPrefHeight(300);
        chart.setCategoryGap(24);
        chart.setBarGap(5);

        dashboardIncomeSeries = new XYChart.Series<>();
        dashboardIncomeSeries.setName("Income");

        dashboardExpenseSeries = new XYChart.Series<>();
        dashboardExpenseSeries.setName("Expenses");

        YearMonth currentMonth = YearMonth.now();
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMM yy");

        for (int offset = 5; offset >= 0; offset--) {
            YearMonth month = currentMonth.minusMonths(offset);
            String monthLabel = month.format(monthFormatter);

            BigDecimal monthlyIncome = financeManager.getMonthlyIncome(month);
            BigDecimal monthlyExpenses = financeManager.getMonthlyExpenses(month);

            dashboardIncomeSeries.getData().add(
                    new XYChart.Data<>(monthLabel, monthlyIncome.doubleValue()));
            dashboardExpenseSeries.getData().add(
                    new XYChart.Data<>(monthLabel, monthlyExpenses.doubleValue()));
        }

        chart.getData().addAll(dashboardIncomeSeries, dashboardExpenseSeries);

        Label chartNote = new Label(
                "Based on your saved transactions. Months without transactions show £0.00."
        );
        chartNote.getStyleClass().add("card-note");

        card.getChildren().addAll(title, chart, chartNote);
        return card;
    }

    // ==========================================
    // RECENT TRANSACTIONS
    // ==========================================

    private VBox createTransactionsCard() {
        VBox card = new VBox(15);
        card.getStyleClass().add("card");

        Label title = new Label("Recent Transactions");
        title.getStyleClass().add("section-title");

        transactionsTable = new TableView<>();
        transactionsTable.setPlaceholder(
                new Label("No transactions yet. Select + Add Transaction to begin."));
        transactionsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<TransactionRow, String> dateColumn =
                new TableColumn<>("Date");
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<TransactionRow, String> descriptionColumn =
                new TableColumn<>("Description");
        descriptionColumn.setCellValueFactory(
                new PropertyValueFactory<>("description"));

        TableColumn<TransactionRow, String> categoryColumn =
                new TableColumn<>("Category");
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<TransactionRow, String> typeColumn =
                new TableColumn<>("Type");
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<TransactionRow, String> amountColumn =
                new TableColumn<>("Amount");
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));

        transactionsTable.getColumns().addAll(
                dateColumn, descriptionColumn, categoryColumn, typeColumn, amountColumn);
        transactionsTable.setItems(transactionRows);

        Button addButton = new Button("+ Add Transaction");
        addButton.getStyleClass().add("primary-button");
        addButton.setOnAction(event -> openAddTransactionDialog(card));

        HBox headingRow = new HBox(15, title, addButton);
        headingRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(title, Priority.ALWAYS);
        VBox.setVgrow(transactionsTable, Priority.ALWAYS);

        card.getChildren().addAll(headingRow, transactionsTable);
        return card;
    }

    private void openAddTransactionDialog(VBox parent) {
        AddTransactionDialog transactionDialog = new AddTransactionDialog();
        Optional<Transaction> result = transactionDialog.showDialog(
                parent.getScene().getWindow());

        result.ifPresent(transaction -> {
            try {
                financeManager.addTransaction(transaction);
                refreshDashboard();
            } catch (IllegalStateException exception) {
                exception.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Transaction Error");
                alert.setHeaderText("Could not save the transaction");
                alert.setContentText(exception.getMessage());
                alert.showAndWait();
            }
        });
    }

    private void refreshDashboard() {
        balanceValueLabel.setText(formatCurrency(financeManager.getBalance()));
        incomeValueLabel.setText(formatCurrency(financeManager.getTotalIncome()));
        expenseValueLabel.setText(formatCurrency(financeManager.getTotalExpenses()));

        financeManager.sortTransactionsByDate();
        transactionRows.clear();
        refreshDashboardChart();

        DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern("dd MMM yyyy");

        for (Transaction transaction : financeManager.getTransactions()) {
            String formattedAmount = formatCurrency(transaction.getAmount());
            if (transaction.getType().equals("Income")) {
                formattedAmount = "+" + formattedAmount;
            } else {
                formattedAmount = "-" + formattedAmount;
            }

            transactionRows.add(new TransactionRow(
                    transaction.getDate().format(dateFormatter),
                    transaction.getDescription(),
                    transaction.getCategory(),
                    transaction.getType(),
                    formattedAmount
            ));
        }
    }

    // Refresh the live six-month chart whenever dashboard data changes.
    private void refreshDashboardChart() {
        if (dashboardIncomeSeries == null || dashboardExpenseSeries == null) {
            return;
        }

        dashboardIncomeSeries.getData().clear();
        dashboardExpenseSeries.getData().clear();

        YearMonth currentMonth = YearMonth.now();
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMM yy");

        for (int offset = 5; offset >= 0; offset--) {
            YearMonth month = currentMonth.minusMonths(offset);
            String monthLabel = month.format(monthFormatter);

            BigDecimal monthlyIncome = financeManager.getMonthlyIncome(month);
            BigDecimal monthlyExpenses = financeManager.getMonthlyExpenses(month);

            dashboardIncomeSeries.getData().add(
                    new XYChart.Data<>(monthLabel, monthlyIncome.doubleValue()));
            dashboardExpenseSeries.getData().add(
                    new XYChart.Data<>(monthLabel, monthlyExpenses.doubleValue()));
        }
    }

    private String formatCurrency(BigDecimal amount) {
        return NumberFormat.getCurrencyInstance(Locale.UK).format(amount);
    }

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

        public String getDate() { return date; }
        public String getDescription() { return description; }
        public String getCategory() { return category; }
        public String getType() { return type; }
        public String getAmount() { return amount; }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
