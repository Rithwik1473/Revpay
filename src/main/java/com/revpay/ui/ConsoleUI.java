package com.revpay.ui;

import com.revpay.model.User;
import com.revpay.config.DatabaseConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConsoleUI {

    private static final Logger logger = LogManager.getLogger(ConsoleUI.class);

    private AuthMenu authMenu;
    private PersonalMenu personalMenu;
    private BusinessMenu businessMenu;

    public ConsoleUI() {
        this.authMenu = new AuthMenu();
        this.personalMenu = new PersonalMenu();
        this.businessMenu = new BusinessMenu();
    }

    public void start() {
        printWelcomeBanner();

        if (!testDatabaseConnection()) {
            System.out.println("\n[ERROR] Could not connect to database.");
            System.out.println("Please make sure MySQL is running and the database is set up.");
            System.out.println("Run the sql/schema.sql script to create the database.");
            return;
        }

        logger.info("RevPay application started");

        while (true) {
            try {
                User user = authMenu.showAuthMenu();

                if (user == null) {
                    printGoodbyeBanner();
                    break;
                }

                if (user.isBusinessAccount()) {
                    businessMenu.showMenu(user);
                } else {
                    personalMenu.showMenu(user);
                }

            } catch (Exception e) {
                logger.error("Application error: " + e.getMessage(), e);
                System.out.println("\n[ERROR] An unexpected error occurred. Please try again.");
            }
        }

        logger.info("RevPay application terminated");
    }

    private boolean testDatabaseConnection() {
        try {
            System.out.println("\nConnecting to database...");
            DatabaseConfig.initialize();
            boolean connected = DatabaseConfig.testConnection();

            if (connected) {
                System.out.println("[OK] Database connected successfully!");
            }

            return connected;

        } catch (Exception e) {
            logger.error("Database connection failed: " + e.getMessage());
            return false;
        }
    }

    private void printWelcomeBanner() {
        System.out.println("Welcome to RevPay");
    }

    private void printGoodbyeBanner() {
        System.out.println();
        System.out.println("Thank you for using RevPay!");
        System.out.println();
    }
}
