
package com.finance.tracker;

import javafx.application.Application;

public final class AppLauncher {

    private AppLauncher() {
        // Prevent this launcher class from being instantiated.
    }

    public static void main(String[] args) {
        Application.launch(FinanceTrackerApp.class, args);
    }
}
