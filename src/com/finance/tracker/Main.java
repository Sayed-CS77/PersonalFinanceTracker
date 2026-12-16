
package com.finance.tracker;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        boolean running = true;

        while (running) {

            System.out.println("================================");
            System.out.println("   PERSONAL FINANCE TRACKER");
            System.out.println("================================");

            System.out.println("1. Add Income");
            System.out.println("2. Add Expense");
            System.out.println("3. View Transactions");
            System.out.println("4. Check Balance");
            System.out.println("5. Exit");

            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();

            switch (choice) {

                case 1:
                    System.out.println("You selected: Add Income");
                    break;

                case 2:
                    System.out.println("You selected: Add Expense");
                    break;

                case 3:
                    System.out.println("You selected: View Transactions");
                    break;

                case 4:
                    System.out.println("You selected: Check Balance");
                    break;

                case 5:
                    System.out.println("Thank you for using Personal Finance Tracker!");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice. Please select between 1 and 5.");

            }

            System.out.println();

        }

        scanner.close();

    }

}
