package com.revpay.service;

import com.revpay.dao.UserDAO;
import com.revpay.model.User;
import com.revpay.util.Constants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WalletService {

    private static final Logger logger = LogManager.getLogger(WalletService.class);
    private UserDAO userDAO;
    private NotificationService notificationService;

    public WalletService() {
        this.userDAO = new UserDAO();
        this.notificationService = new NotificationService();
    }

    public double getBalance(int userId) {
        User user = userDAO.findById(userId);
        return user != null ? user.getWalletBalance() : 0.0;
    }

    public boolean addMoney(int userId, double amount) {
        if (amount <= 0) {
            logger.warn("Invalid amount to add: " + amount);
            return false;
        }
        try {
            User user = userDAO.findById(userId);
            if (user == null) {
                return false;
            }
            double newBalance = user.getWalletBalance() + amount;
            user.setWalletBalance(newBalance);
            boolean updated = userDAO.updateWalletBalance(userId, newBalance);
            if (updated) {
                logger.info(String.format("Added $%.2f to wallet for user %d. New balance: $%.2f", amount, userId,
                        newBalance));
            }
            return updated;
        } catch (Exception e) {
            logger.error("Error adding money to wallet: " + e.getMessage());
            throw e;
        }
    }

    public boolean withdrawMoney(int userId, double amount) {
        if (amount <= 0) {
            logger.warn("Invalid amount to withdraw: " + amount);
            return false;
        }
        try {
            User user = userDAO.findById(userId);
            if (user == null) {
                return false;
            }
            if (user.getWalletBalance() < amount) {
                logger.warn("Insufficient balance for withdrawal. Balance: " + user.getWalletBalance() + ", Requested: "
                        + amount);
                return false;
            }
            double newBalance = user.getWalletBalance() - amount;
            user.setWalletBalance(newBalance);
            boolean updated = userDAO.updateWalletBalance(userId, newBalance);
            if (updated) {
                logger.info(String.format("Withdrew $%.2f from wallet for user %d. New balance: $%.2f", amount, userId,
                        newBalance));
                checkLowBalance(userId, newBalance);
            }
            return updated;
        } catch (Exception e) {
            logger.error("Error withdrawing money from wallet: " + e.getMessage());
            throw e;
        }
    }

    public boolean transfer(int senderId, int receiverId, double amount) {
        if (amount <= 0) {
            logger.warn("Invalid transfer amount: " + amount);
            return false;
        }
        try {
            User sender = userDAO.findById(senderId);
            User receiver = userDAO.findById(receiverId);
            if (sender == null || receiver == null) {
                return false;
            }
            if (sender.getWalletBalance() < amount) {
                logger.warn("Insufficient balance for transfer. Balance: " + sender.getWalletBalance() + ", Requested: "
                        + amount);
                return false;
            }
            double senderNewBalance = sender.getWalletBalance() - amount;
            userDAO.updateWalletBalance(senderId, senderNewBalance);
            double receiverNewBalance = receiver.getWalletBalance() + amount;
            userDAO.updateWalletBalance(receiverId, receiverNewBalance);
            logger.info(String.format("Transferred $%.2f from user %d to user %d", amount, senderId, receiverId));
            checkLowBalance(senderId, senderNewBalance);
            return true;
        } catch (Exception e) {
            logger.error("Error transferring money: " + e.getMessage());
            throw e;
        }
    }

    public boolean hasSufficientBalance(int userId, double amount) {
        User user = userDAO.findById(userId);
        return user != null && user.getWalletBalance() >= amount;
    }

    private void checkLowBalance(int userId, double balance) {
        if (balance < Constants.LOW_BALANCE_THRESHOLD && balance > 0) {
            notificationService.notifyLowBalance(userId, balance);
        }
    }

    public String getFormattedBalance(int userId) {
        double balance = getBalance(userId);
        return String.format("$%,.2f", balance);
    }

    public boolean debit(int userId, double amount, String description) {
        if (amount <= 0)
            return false;
        try {
            User user = userDAO.findById(userId);
            if (user == null || user.getWalletBalance() < amount) {
                return false;
            }
            double newBalance = user.getWalletBalance() - amount;
            boolean updated = userDAO.updateWalletBalance(userId, newBalance);
            if (updated) {
                logger.info("Debited $" + amount + " from user " + userId + ": " + description);
                checkLowBalance(userId, newBalance);
            }
            return updated;
        } catch (Exception e) {
            logger.error("Error debiting wallet: " + e.getMessage());
            return false;
        }
    }
}
