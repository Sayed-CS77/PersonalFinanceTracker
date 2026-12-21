# Personal Finance Tracker

A Java 25 desktop application for recording income and expenses, managing monthly budgets, and reviewing personal financial reports. The application uses JavaFX for its graphical interface and SQLite for local data storage.

**Current release:** [1.0.0 — Windows](https://github.com/Sayed-CS77/PersonalFinanceTracker/releases/tag/v1.0.0)

## Features

- **Financial dashboard** — view total balance, recorded income and expenses, recent transactions, and an income-versus-expenses chart based on saved transactions.
- **Transaction management** — add income and expenses, view records, search and filter transactions, and delete records.
- **Monthly budgets** — create or update category budgets and review spending against the budget.
- **Financial reports** — review monthly financial summaries and category spending breakdowns.
- **Report exports** — export report data to CSV and PDF.
- **Local data storage** — save transactions and budgets in an SQLite database on the user's computer.
- **Settings and backups** — view application and database information and create a database backup.
- **Windows desktop integration** — installer with a custom application icon, Desktop shortcut, Start Menu shortcut, and bundled Java runtime.

## Download and install (Windows)

1. Open the [Personal Finance Tracker 1.0.0 release](https://github.com/Sayed-CS77/PersonalFinanceTracker/releases/tag/v1.0.0).
2. Under **Assets**, download **Personal.Finance.Tracker-1.0.0.exe**.
3. Double-click the downloaded installer and follow the installation prompts.
4. Start Personal Finance Tracker from the Desktop shortcut or Windows Start Menu.

The Windows installer includes the Java runtime used by the application. A separate Java installation is not required to run the released installer.

## Personal data and backups

The application stores its database locally. On Windows, the default database file is:

`%LOCALAPPDATA%\PersonalFinanceTracker\finance.db`

The database contains the application's saved transactions and monthly budgets.

To make a backup:

1. Open Personal Finance Tracker.
2. Select **Settings**.
3. Under **Local Data Storage**, select **Create Database Backup**.
4. Choose a safe location and save the `.db` backup file.

Keep backups somewhere separate from the application installation folder. Do not upload a personal database or backup to the public GitHub repository. Make a backup before moving to another computer or making significant system changes.

## Development setup

### Requirements

- JDK 25.
- Eclipse IDE with Maven integration, or another Java IDE with Maven support.
- Internet access for Maven to download project dependencies on the first build.

### Import into Eclipse

1. Clone or download this repository.
2. In Eclipse, select **File → Import → Maven → Existing Maven Projects**.
3. Select the project folder containing `pom.xml`.
4. Finish the import.
5. Right-click the project and choose **Maven → Update Project**.

### Build

From a terminal with Maven installed:

`mvn package`

In Eclipse, the equivalent is **Right-click project → Run As → Maven build...**, then enter `package` in the **Goals** field.

### Run from Eclipse

The JavaFX Maven plugin is configured in `pom.xml`. In Eclipse, choose **Run As → Maven build...** and use:

`javafx:run`

The desktop UI entry point is `com.finance.tracker.FinanceTrackerApp`. `com.finance.tracker.AppLauncher` is the dedicated launcher used when packaging the standalone desktop application.

## Technology

- Java 25
- JavaFX 25.0.1
- Maven
- SQLite JDBC 3.50.3.0
- Apache PDFBox 3.0.8

## Repository structure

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

Generated build output and local application data are not source files and should not be committed to the repository.

## Release notes

See the [GitHub Releases page](https://github.com/Sayed-CS77/PersonalFinanceTracker/releases) for published versions and downloadable installers.
