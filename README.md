
# Personal Finance Tracker

A Java desktop application for managing personal income, expenses, monthly budgets and financial reports.

**Latest release:** [Personal Finance Tracker 1.0.0](https://github.com/Sayed-CS77/PersonalFinanceTracker/releases/tag/v1.0.0)

## Features

- Financial dashboard with balance, income and expense summaries.
- Add, view, search, filter and delete transactions.
- Create and manage monthly budgets.
- Monthly financial reports and category spending summaries.
- Export reports to CSV and PDF.
- SQLite database for persistent local storage.
- Settings page with database information and backup functionality.
- Custom application icon.
- Standalone Windows installer with a bundled Java runtime.

## Download and Installation

1. Visit the [GitHub Releases page](https://github.com/Sayed-CS77/PersonalFinanceTracker/releases).
2. Download `Personal.Finance.Tracker-1.0.0.exe`.
3. Double-click the installer and follow the instructions.
4. Launch the application from the Desktop or Start Menu.

A separate Java installation is not required.

## Database and Backups

The application stores financial records locally.

Default Windows database location:

`%LOCALAPPDATA%\PersonalFinanceTracker\finance.db`

To create a backup:

1. Open Personal Finance Tracker.
2. Go to Settings.
3. Select Create Database Backup.
4. Choose a safe location and save the `.db` file.

Keep backups separate from the application installation folder. Never upload personal financial records to this public repository.

## Technologies

- Java 25
- JavaFX 25.0.1
- Maven
- SQLite JDBC 3.50.3.0
- Apache PDFBox 3.0.8

## Development Setup

### Requirements

- JDK 25
- Eclipse IDE or another Java IDE
- Maven

### Import into Eclipse

1. Select File → Import.
2. Choose Maven → Existing Maven Projects.
3. Select the folder containing `pom.xml`.
4. Finish the import.
5. Right-click the project and select Maven → Update Project.

### Build the application

Run:

`mvn package`

### Run the JavaFX application

Run the Maven goal:

`javafx:run`

The graphical application entry point is `com.finance.tracker.FinanceTrackerApp`.

## Repository Structure

```text
PersonalFinanceTracker/
├── pom.xml
├── PersonalFinanceTracker.ico
├── PersonalFinanceTracker-icon.png
└── src/
    └── main/
        ├── java/com/finance/tracker/
        └── resources/
            ├── css/
            └── images/
```

## Releases

Visit the [GitHub Releases page](https://github.com/Sayed-CS77/PersonalFinanceTracker/releases) to download the latest Windows installer.
