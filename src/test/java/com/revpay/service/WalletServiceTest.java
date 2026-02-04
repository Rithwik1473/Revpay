package com.revpay.service;

import com.revpay.dao.UserDAO;
import com.revpay.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Wallet Service Tests")
@ExtendWith(MockitoExtension.class)
public class WalletServiceTest {

    @Mock
    private UserDAO userDAO;

    @InjectMocks
    private WalletService walletService;

    @Test
    @DisplayName("Get Balance should return user's balance")
    void testGetBalance() {
        User user = new User();
        user.setUserId(1);
        user.setWalletBalance(150.00);

        when(userDAO.findById(1)).thenReturn(user);

        double balance = walletService.getBalance(1);
        assertEquals(150.00, balance);
        verify(userDAO).findById(1);
    }

    @Test
    @DisplayName("Add Money should increase balance")
    void testAddMoney() {
        User user = new User();
        user.setUserId(1);
        user.setWalletBalance(100.00);

        when(userDAO.findById(1)).thenReturn(user);
        when(userDAO.updateWalletBalance(1, 150.00)).thenReturn(true);

        boolean result = walletService.addMoney(1, 50.00);

        assertTrue(result);
        verify(userDAO).findById(1);
        verify(userDAO).updateWalletBalance(1, 150.00);
    }

    @Test
    @DisplayName("Add Money should fail for invalid amounts")
    void testAddInvalidMoney() {
        boolean result = walletService.addMoney(1, -50.00);
        assertFalse(result);
        verifyNoInteractions(userDAO);
    }

    @Test
    @DisplayName("Withdraw Money should decrease balance")
    void testWithdrawMoney() {
        User user = new User();
        user.setUserId(1);
        user.setWalletBalance(100.00);

        when(userDAO.findById(1)).thenReturn(user);
        when(userDAO.updateWalletBalance(1, 60.00)).thenReturn(true);

        boolean result = walletService.withdrawMoney(1, 40.00);

        assertTrue(result);
        verify(userDAO).findById(1);
        verify(userDAO).updateWalletBalance(1, 60.00);
    }

    @Test
    @DisplayName("Withdraw Money should fail if funds insufficient")
    void testWithdrawInsufficientFunds() {
        User user = new User();
        user.setUserId(1);
        user.setWalletBalance(20.00);

        when(userDAO.findById(1)).thenReturn(user);

        boolean result = walletService.withdrawMoney(1, 50.00);

        assertFalse(result);
        verify(userDAO).findById(1);
        verify(userDAO, never()).updateWalletBalance(anyInt(), anyDouble());
    }

    @Test
    @DisplayName("Formatted balance should be correct")
    void testFormattedBalance() {
        User user = new User();
        user.setUserId(1);
        user.setWalletBalance(1234.50);

        when(userDAO.findById(1)).thenReturn(user);

        String formatted = walletService.getFormattedBalance(1);
        assertTrue(formatted.contains("1,234.50") || formatted.contains("1.234,50"));
        assertTrue(formatted.contains("$"));
    }
}
