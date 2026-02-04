package com.revpay.service;

import com.revpay.dao.MoneyRequestDAO;
import com.revpay.dao.UserDAO;
import com.revpay.model.MoneyRequest;
import com.revpay.model.User;
import com.revpay.util.Constants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.List;

public class MoneyRequestService {

    private static final Logger logger = LogManager.getLogger(MoneyRequestService.class);
    private MoneyRequestDAO requestDAO;
    private UserDAO userDAO;
    private WalletService walletService;
    private NotificationService notificationService;
    private TransactionService transactionService;

    public MoneyRequestService() {
        this.requestDAO = new MoneyRequestDAO();
        this.userDAO = new UserDAO();
        this.walletService = new WalletService();
        this.notificationService = new NotificationService();
        this.transactionService = new TransactionService();
    }

    public MoneyRequest createRequest(int requesterId, String targetIdentifier, double amount, String note) {
        try {
            if (amount <= 0) {
                logger.warn("Invalid request amount: " + amount);
                return null;
            }
            User target = userDAO.findByIdentifier(targetIdentifier);
            if (target == null) {
                logger.warn("Target user not found: " + targetIdentifier);
                return null;
            }
            if (target.getUserId() == requesterId) {
                logger.warn("Cannot request money from self");
                return null;
            }
            User requester = userDAO.findById(requesterId);
            MoneyRequest request = new MoneyRequest(requesterId, target.getUserId(), amount, note);
            MoneyRequest createdRequest = requestDAO.createRequest(request);
            notificationService.notifyMoneyRequested(requesterId, target.getUserId(), amount, requester.getFullName());
            logger.info(String.format("Money request created: $%.2f from %d to %d", amount, requesterId,
                    target.getUserId()));
            return createdRequest;
        } catch (Exception e) {
            logger.error("Error creating money request: " + e.getMessage());
            throw e;
        }
    }

    public boolean acceptRequest(int requestId, int targetId) {
        try {
            MoneyRequest request = requestDAO.findById(requestId);
            if (request == null || request.getTargetId() != targetId) {
                logger.warn("Request not found or unauthorized: " + requestId);
                return false;
            }
            if (!request.isPending()) {
                logger.warn("Request is no longer pending: " + requestId);
                return false;
            }
            if (!walletService.hasSufficientBalance(targetId, request.getAmount())) {
                logger.warn("Insufficient balance to accept request");
                return false;
            }
            User target = userDAO.findById(targetId);
            User requester = userDAO.findById(request.getRequesterId());
            boolean transferred = walletService.transfer(targetId, request.getRequesterId(), request.getAmount());
            if (!transferred) {
                return false;
            }
            requestDAO.updateStatus(requestId, Constants.REQUEST_ACCEPTED);
            notificationService.notifyRequestAccepted(request.getRequesterId(), request.getAmount(),
                    target.getFullName());
            logger.info("Request accepted: " + requestId);
            return true;
        } catch (Exception e) {
            logger.error("Error accepting request: " + e.getMessage());
            throw e;
        }
    }

    public boolean declineRequest(int requestId, int targetId) {
        try {
            MoneyRequest request = requestDAO.findById(requestId);
            if (request == null || request.getTargetId() != targetId) {
                logger.warn("Request not found or unauthorized: " + requestId);
                return false;
            }
            if (!request.isPending()) {
                logger.warn("Request is no longer pending: " + requestId);
                return false;
            }
            User target = userDAO.findById(targetId);
            requestDAO.updateStatus(requestId, Constants.REQUEST_DECLINED);
            notificationService.notifyRequestDeclined(request.getRequesterId(), request.getAmount(),
                    target.getFullName());
            logger.info("Request declined: " + requestId);
            return true;
        } catch (Exception e) {
            logger.error("Error declining request: " + e.getMessage());
            throw e;
        }
    }

    public boolean cancelRequest(int requestId, int requesterId) {
        try {
            MoneyRequest request = requestDAO.findById(requestId);
            if (request == null || request.getRequesterId() != requesterId) {
                logger.warn("Request not found or unauthorized: " + requestId);
                return false;
            }
            if (!request.isPending()) {
                logger.warn("Request is no longer pending: " + requestId);
                return false;
            }
            requestDAO.updateStatus(requestId, Constants.REQUEST_CANCELLED);
            logger.info("Request cancelled: " + requestId);
            return true;
        } catch (Exception e) {
            logger.error("Error canceling request: " + e.getMessage());
            throw e;
        }
    }

    public List<MoneyRequest> getIncomingRequests(int userId) {
        return requestDAO.findIncomingRequests(userId);
    }

    public List<MoneyRequest> getOutgoingRequests(int userId) {
        return requestDAO.findOutgoingRequests(userId);
    }

    public List<MoneyRequest> getAllRequests(int userId) {
        return requestDAO.findAllByUserId(userId);
    }

    public MoneyRequest getRequest(int requestId) {
        return requestDAO.findById(requestId);
    }
}
