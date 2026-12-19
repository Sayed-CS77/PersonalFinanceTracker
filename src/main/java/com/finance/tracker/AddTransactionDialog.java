
package com.finance.tracker;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Window;

public class AddTransactionDialog {

    public Optional<Transaction> showDialog(Window owner) {

        Dialog<Transaction> dialog = new Dialog<>();

        dialog.setTitle("Add Transaction");
        dialog.setHeaderText("Enter your transaction details");

        if (owner != null) {
            dialog.initOwner(owner);
        }

        // Dialog buttons
        ButtonType saveButtonType = new ButtonType(
                "Save Transaction",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButtonType,
                ButtonType.CANCEL
        );

        // Transaction type
        ComboBox<String> typeField = new ComboBox<>();

        typeField.getItems().addAll("Income", "Expense");
        typeField.setValue("Expense");
        typeField.setMaxWidth(Double.MAX_VALUE);

        // Transaction amount
        TextField amountField = new TextField();
        amountField.setPromptText("Example: 125.50");

        // Category
        TextField categoryField = new TextField();
        categoryField.setPromptText("Example: Groceries");

        // Description
        TextField descriptionField = new TextField();
        descriptionField.setPromptText("Example: Weekly shopping");

        // Transaction date
        DatePicker dateField = new DatePicker();
        dateField.setValue(LocalDate.now());
        dateField.setMaxWidth(Double.MAX_VALUE);

        // Validation message
        Label errorLabel = new Label();

        errorLabel.setStyle("-fx-text-fill: #B42318;");
        errorLabel.setWrapText(true);

        // Form layout
        GridPane grid = new GridPane();

        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Transaction Type:"), 0, 0);
        grid.add(typeField, 1, 0);

        grid.add(new Label("Amount (£):"), 0, 1);
        grid.add(amountField, 1, 1);

        grid.add(new Label("Category:"), 0, 2);
        grid.add(categoryField, 1, 2);

        grid.add(new Label("Description:"), 0, 3);
        grid.add(descriptionField, 1, 3);

        grid.add(new Label("Transaction Date:"), 0, 4);
        grid.add(dateField, 1, 4);

        grid.add(errorLabel, 0, 5, 2, 1);

        GridPane.setHgrow(amountField, Priority.ALWAYS);
        GridPane.setHgrow(categoryField, Priority.ALWAYS);
        GridPane.setHgrow(descriptionField, Priority.ALWAYS);
        GridPane.setHgrow(typeField, Priority.ALWAYS);

        amountField.setMaxWidth(Double.MAX_VALUE);
        categoryField.setMaxWidth(Double.MAX_VALUE);
        descriptionField.setMaxWidth(Double.MAX_VALUE);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(480);

        AtomicReference<Transaction> pendingTransaction =
                new AtomicReference<>();

        // Convert the result when the Save button is pressed
        dialog.setResultConverter(button -> {

            if (button == saveButtonType) {
                return pendingTransaction.get();
            }

            return null;
        });

        Button saveButton = (Button) dialog.getDialogPane()
                .lookupButton(saveButtonType);

        // Validate the form before allowing it to close
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {

            errorLabel.setText("");

            // Validate amount
            BigDecimal amount;

            try {

                String enteredAmount = amountField.getText().trim();

                if (enteredAmount.isEmpty()) {
                    throw new NumberFormatException();
                }

                amount = new BigDecimal(enteredAmount);

            } catch (NumberFormatException exception) {

                errorLabel.setText(
                        "Enter a valid amount, for example 25.50."
                );

                event.consume();
                return;
            }

            // Amount must be positive
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {

                errorLabel.setText(
                        "The amount must be greater than zero."
                );

                event.consume();
                return;
            }

            // Maximum two decimal places
            if (amount.stripTrailingZeros().scale() > 2) {

                errorLabel.setText(
                        "Use no more than two decimal places."
                );

                event.consume();
                return;
            }

            amount = amount.setScale(
                    2,
                    RoundingMode.UNNECESSARY
            );

            // Validate category
            String category = categoryField.getText().trim();

            if (category.isEmpty()) {

                errorLabel.setText(
                        "Please enter a category."
                );

                event.consume();
                return;
            }

            // Validate description
            String description = descriptionField.getText().trim();

            if (description.isEmpty()) {

                errorLabel.setText(
                        "Please enter a description."
                );

                event.consume();
                return;
            }

            // Validate date
            LocalDate transactionDate = dateField.getValue();

            if (transactionDate == null) {

                errorLabel.setText(
                        "Please select a transaction date."
                );

                event.consume();
                return;
            }

            // Create the transaction using your existing class
            Transaction transaction = new Transaction(
                    typeField.getValue(),
                    amount,
                    category,
                    description,
                    transactionDate
            );

            pendingTransaction.set(transaction);
        });

        return dialog.showAndWait();
    }
}
