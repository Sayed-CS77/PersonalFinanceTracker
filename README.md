# Personal Finance Tracker

A Java 25 Maven project. The original console application source files have been preserved and placed in Maven's standard source directory. JavaFX and SQLite dependencies are declared for the next development stages.

## Import into Eclipse
1. Extract this ZIP file to a normal development folder.
2. In Eclipse, choose **File → Import → Maven → Existing Maven Projects**.
3. Browse to the extracted `PersonalFinanceTracker` folder.
4. Ensure `pom.xml` is detected, then select **Finish**.
5. Right-click the project → **Maven → Update Project**.

Use a JDK 25 installation for the project.

## Current state
The existing console application classes are retained. JavaFX dependencies are configured but the graphical interface has not yet been implemented. SQLite dependency is configured but database persistence has not yet been implemented.

The previous `module-info.java` was intentionally not carried over. We will introduce Java module configuration only if needed after the first JavaFX build, to avoid module-path complications during migration.
