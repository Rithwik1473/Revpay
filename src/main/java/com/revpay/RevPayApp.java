package com.revpay;

import com.revpay.ui.ConsoleUI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RevPayApp {

    private static final Logger logger = LogManager.getLogger(RevPayApp.class);

    public static void main(String[] args) {
        try {
            logger.info("RevPay Application starting...");
            ConsoleUI consoleUI = new ConsoleUI();
            consoleUI.start();
        } catch (Exception e) {
            logger.fatal("Fatal error starting application: " + e.getMessage(), e);
            System.out.println("\n[FATAL ERROR] Application failed to start: " + e.getMessage());
            System.out.println("Please check the logs for more details.");
            System.exit(1);
        }
    }
}
