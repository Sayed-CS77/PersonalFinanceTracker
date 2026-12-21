package com.finance.tracker;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

public class SettingsPage extends VBox {

    private final FinanceManager financeManager;
    private final Path databaseFile;
    private final Label transactionCountLabel;
    private final Label databaseStatusLabel;

    public SettingsPage(FinanceManager financeManager, Path databaseFile) {
        this.financeManager = financeManager;
        this.databaseFile = databaseFile;
        this.transactionCountLabel = new Label();
        this.databaseStatusLabel = new Label();
        buildPage();
        refreshInformation();
    }

    private void buildPage() {
        setSpacing(22);
        getStyleClass().add("main-content");

        Label title = new Label("Settings");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Application information, local data storage and backups."
        );
        subtitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(5, title, subtitle);

        // Application information.
        VBox applicationCard = new VBox(12);
        applicationCard.getStyleClass().add("card");

        Label applicationTitle = new Label("Application Information");
        applicationTitle.getStyleClass().add("section-title");

        applicationCard.getChildren().addAll(
                applicationTitle,
                createInformationRow("Application", "Personal Finance Tracker"),
                createInformationRow("Version", "1.0.0"),
                createInformationRow("Java runtime", System.getProperty("java.version")),
                createInformationRow("Operating system", System.getProperty("os.name")),
                transactionCountLabel
        );

        // Local database information.
        VBox storageCard = new VBox(12);
        storageCard.getStyleClass().add("card");

        Label storageTitle = new Label("Local Data Storage");
        storageTitle.getStyleClass().add("section-title");

        Label explanation = new Label(
                "Your transactions and monthly budgets are stored locally "
                + "on this computer. They are not stored in the project folder."
        );
        explanation.setWrapText(true);
        explanation.getStyleClass().add("card-note");

        Label pathHeading = new Label("Database location");
        pathHeading.getStyleClass().add("card-title");

        Label pathValue = new Label(databaseFile.toAbsolutePath().toString());
        pathValue.setWrapText(true);
        pathValue.setMaxWidth(850);

        Button backupButton = new Button("Create Database Backup");
        backupButton.getStyleClass().add("primary-button");
        backupButton.setOnAction(event -> createBackup());

        databaseStatusLabel.getStyleClass().add("card-note");

        storageCard.getChildren().addAll(
                storageTitle,
                explanation,
                pathHeading,
                pathValue,
                backupButton,
                databaseStatusLabel
        );

        // Important data note.
        VBox noteCard = new VBox(8);
        noteCard.getStyleClass().add("card");
        Label noteTitle = new Label("Important");
        noteTitle.getStyleClass().add("section-title");
        Label note = new Label(
                "Keep a backup of your finance.db file. Uninstalling the "
                + "application should not require deleting your personal "
                + "finance data, but a separate backup is recommended before "
                + "moving to another computer or reinstalling Windows."
        );
        note.setWrapText(true);
        noteCard.getChildren().addAll(noteTitle, note);

        getChildren().addAll(heading, applicationCard, storageCard, noteCard);
    }

    private HBox createInformationRow(String labelText, String valueText) {
        Label label = new Label(labelText + ":");
        label.getStyleClass().add("card-title");
        Label value = new Label(valueText);
        HBox row = new HBox(12, label, value);
        row.setPadding(new Insets(2, 0, 2, 0));
        return row;
    }

    private void refreshInformation() {
        transactionCountLabel.setText(
                "Transactions currently stored: "
                + financeManager.getTransactionCount()
        );

        if (Files.exists(databaseFile)) {
            try {
                long size = Files.size(databaseFile);
                databaseStatusLabel.setText(
                        "Database is available. File size: " + size + " bytes."
                );
            } catch (IOException exception) {
                databaseStatusLabel.setText(
                        "Database exists, but its file size could not be read."
                );
            }
        } else {
            databaseStatusLabel.setText(
                    "Database file was not found at the expected location."
            );
        }
    }

    private void createBackup() {
        if (!Files.exists(databaseFile)) {
            showMessage(
                    Alert.AlertType.ERROR,
                    "Backup Unavailable",
                    "The database file could not be found."
            );
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Personal Finance Tracker Backup");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("SQLite Database", "*.db")
        );
        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")
        );
        chooser.setInitialFileName("finance-backup-" + timestamp + ".db");

        File selectedFile = chooser.showSaveDialog(getScene().getWindow());
        if (selectedFile == null) {
            return;
        }

        Path destination = selectedFile.toPath();
        if (!destination.getFileName().toString().toLowerCase().endsWith(".db")) {
            destination = destination.resolveSibling(
                    destination.getFileName().toString() + ".db"
            );
        }

        try {
            Files.copy(
                    databaseFile,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );
            showMessage(
                    Alert.AlertType.INFORMATION,
                    "Backup Created",
                    "Your database backup has been saved to:\n\n"
                    + destination.toAbsolutePath()
            );
        } catch (IOException exception) {
            showMessage(
                    Alert.AlertType.ERROR,
                    "Backup Failed",
                    "The database backup could not be created.\n\n"
                    + exception.getMessage()
            );
        }
    }

    private void showMessage(
            Alert.AlertType type,
            String title,
            String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
