
package com.finance.tracker;

import javafx.application.Application;
import javafx.collections.FXCollections;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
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

    @Override
    public void start(Stage primaryStage) {

        // Main application layout
        BorderPane root = new BorderPane();

        // Create the sidebar and dashboard
        VBox sidebar = createSidebar();
        VBox dashboard = createDashboard();

        // Make dashboard scrollable
        ScrollPane scrollPane = new ScrollPane(dashboard);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        // Place sections in the main window
        root.setLeft(sidebar);
        root.setCenter(scrollPane);

        // Create the scene
        Scene scene = new Scene(root, 1200, 800);

        // Load the dashboard stylesheet
        var stylesheet = getClass().getResource("/css/dashboard.css");

        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        } else {
            System.out.println("Error: dashboard.css could not be found.");
        }

        // Configure application window
        primaryStage.setTitle("Personal Finance Tracker");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(950);
        primaryStage.setMinHeight(650);
        primaryStage.show();
    }

    // Create navigation sidebar
    private VBox createSidebar() {

        VBox sidebar = new VBox(12);
        sidebar.getStyleClass().add("sidebar");

        Label appName = new Label("Finance Tracker");
        appName.getStyleClass().add("app-name");

        Button dashboardButton = createNavigationButton("Dashboard", true);
        Button transactionsButton = createNavigationButton("Transactions", false);
        Button budgetsButton = createNavigationButton("Budgets", false);
        Button reportsButton = createNavigationButton("Reports", false);
        Button settingsButton = createNavigationButton("Settings", false);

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

    // Create navigation button
    private Button createNavigationButton(String text, boolean active) {

        Button button = new Button(text);
        button.getStyleClass().add("nav-button");

        if (active) {
            button.getStyleClass().add("nav-button-active");
        }

        button.setMaxWidth(Double.MAX_VALUE);

        return button;
    }

    // Create main dashboard
    private VBox createDashboard() {

        VBox content = new VBox(22);
        content.getStyleClass().add("main-content");

        // Dashboard heading
        Label title = new Label("Financial Overview");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Welcome to your personal finance dashboard."
        );
        subtitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(5, title, subtitle);

        // Financial summary cards
        HBox summaryCards = new HBox(15);

        VBox balanceCard = createSummaryCard(
                "Total Balance", "£4,250.00", "Your current balance"
        );

        VBox incomeCard = createSummaryCard(
                "Total Income", "£5,500.00", "This month"
        );

        VBox expenseCard = createSummaryCard(
                "Total Expenses", "£1,250.00", "This month"
        );

        summaryCards.getChildren().addAll(
                balanceCard, incomeCard, expenseCard
        );

        for (Node card : summaryCards.getChildren()) {
            HBox.setHgrow(card, Priority.ALWAYS);
        }

        // Chart
        VBox chartCard = createChartCard();

        // Transactions table
        VBox transactionsCard = createTransactionsCard();

        content.getChildren().addAll(
                heading,
                summaryCards,
                chartCard,
                transactionsCard
        );

        return content;
    }

    // Create financial summary card
    private VBox createSummaryCard(
            String title, String value, String note) {

        VBox card = new VBox(12);
        card.getStyleClass().add("card");

        Label cardTitle = new Label(title);
        cardTitle.getStyleClass().add("card-title");

        Label cardValue = new Label(value);
        cardValue.getStyleClass().add("card-value");

        Label cardNote = new Label(note);
        cardNote.getStyleClass().add("card-note");

        card.getChildren().addAll(
                cardTitle, cardValue, cardNote
        );

        return card;
    }

    // Create income and expenses chart
    private VBox createChartCard() {

        VBox card = new VBox(15);
        card.getStyleClass().add("card");

        Label title = new Label("Income vs Expenses");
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

        // Income data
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

        // Expenses data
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

    // Create recent transactions table
    private VBox createTransactionsCard() {

        VBox card = new VBox(15);
        card.getStyleClass().add("card");

        Label title = new Label("Recent Transactions");
        title.getStyleClass().add("section-title");

        TableView<TransactionRow> table = new TableView<>();

        table.setPlaceholder(
                new Label("No transactions available.")
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        // Date column
        TableColumn<TransactionRow, String> dateColumn =
                new TableColumn<>("Date");

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("date")
        );

        // Description column
        TableColumn<TransactionRow, String> descriptionColumn =
                new TableColumn<>("Description");

        descriptionColumn.setCellValueFactory(
                new PropertyValueFactory<>("description")
        );

        // Category column
        TableColumn<TransactionRow, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(
                new PropertyValueFactory<>("category")
        );

        // Type column
        TableColumn<TransactionRow, String> typeColumn =
                new TableColumn<>("Type");

        typeColumn.setCellValueFactory(
                new PropertyValueFactory<>("type")
        );

        // Amount column
        TableColumn<TransactionRow, String> amountColumn =
                new TableColumn<>("Amount");

        amountColumn.setCellValueFactory(
                new PropertyValueFactory<>("amount")
        );

        table.getColumns().add(dateColumn);
        table.getColumns().add(descriptionColumn);
        table.getColumns().add(categoryColumn);
        table.getColumns().add(typeColumn);
        table.getColumns().add(amountColumn);

        // Temporary demonstration transactions
        table.setItems(
                FXCollections.observableArrayList(
                        new TransactionRow(
                                "18 Dec 2026",
                                "Part-time salary",
                                "Salary",
                                "Income",
                                "+£1,500.00"
                        ),
                        new TransactionRow(
                                "17 Dec 2026",
                                "Supermarket shopping",
                                "Groceries",
                                "Expense",
                                "-£75.00"
                        ),
                        new TransactionRow(
                                "15 Dec 2026",
                                "Monthly rent",
                                "Housing",
                                "Expense",
                                "-£650.00"
                        ),
                        new TransactionRow(
                                "12 Dec 2026",
                                "Freelance work",
                                "Other income",
                                "Income",
                                "+£400.00"
                        )
                )
        );

        // Add transaction button
        Button addButton = new Button("+ Add Transaction");
        addButton.getStyleClass().add("primary-button");

        HBox headingRow = new HBox(15, title, addButton);
        headingRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(title, Priority.ALWAYS);

        VBox.setVgrow(table, Priority.ALWAYS);

        card.getChildren().addAll(headingRow, table);

        return card;
    }

    // Data class for demonstration transactions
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

    public static void main(String[] args) {
        launch(args);
    }
}
