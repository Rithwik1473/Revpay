package com.revpay.service;

import com.revpay.dao.MoneyRequestDAO;
import com.revpay.dao.UserDAO;
import com.revpay.model.MoneyRequest;
import com.revpay.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Money Request Service Tests")
@ExtendWith(MockitoExtension.class)
public class MoneyRequestServiceTest {

    @Mock
    private UserDAO userDAO;

    @Mock
    private MoneyRequestDAO requestDAO;

    @InjectMocks
    private MoneyRequestService requestService;

    @Test
    @DisplayName("Create request should fail for invalid amount")
    void testCreateRequestInvalidAmount() {
        MoneyRequest result = requestService.createRequest(1, "test@email.com", -50.00, "Test");
        assertNull(result);
        verifyNoInteractions(userDAO);
    }

    @Test
    @DisplayName("Create request should fail if target user not found")
    void testCreateRequestTargetNotFound() {
        when(userDAO.findByIdentifier("unknown@email.com")).thenReturn(null);

        MoneyRequest result = requestService.createRequest(1, "unknown@email.com", 50.00, "Test");
        assertNull(result);
        verify(userDAO).findByIdentifier("unknown@email.com");
    }

    @Test
    @DisplayName("Create request should fail if requesting from self")
    void testCreateRequestFromSelf() {
        User user = new User();
        user.setUserId(1);
        user.setEmail("test@email.com");

        when(userDAO.findByIdentifier("test@email.com")).thenReturn(user);

        MoneyRequest result = requestService.createRequest(1, "test@email.com", 50.00, "Test");
        assertNull(result);
        verify(userDAO).findByIdentifier("test@email.com");
    }

    @Test
    @DisplayName("Decline request should fail for non-existent request")
    void testDeclineNonExistentRequest() {
        when(requestDAO.findById(999)).thenReturn(null);

        boolean result = requestService.declineRequest(999, 1);
        assertFalse(result);
        verify(requestDAO).findById(999);
    }

    @Test
    @DisplayName("Cancel request should fail for non-existent request")
    void testCancelNonExistentRequest() {
        when(requestDAO.findById(999)).thenReturn(null);

        boolean result = requestService.cancelRequest(999, 1);
        assertFalse(result);
        verify(requestDAO).findById(999);
    }

    @Test
    @DisplayName("Get incoming requests should return list")
    void testGetIncomingRequests() {
        List<MoneyRequest> requests = new ArrayList<>();
        requests.add(new MoneyRequest(2, 1, 50.00, "Test request"));

        when(requestDAO.findIncomingRequests(1)).thenReturn(requests);

        List<MoneyRequest> result = requestService.getIncomingRequests(1);
        assertEquals(1, result.size());
        assertEquals(50.00, result.get(0).getAmount());
        verify(requestDAO).findIncomingRequests(1);
    }

    @Test
    @DisplayName("Get outgoing requests should return list")
    void testGetOutgoingRequests() {
        List<MoneyRequest> requests = new ArrayList<>();
        requests.add(new MoneyRequest(1, 2, 75.00, "Outgoing request"));

        when(requestDAO.findOutgoingRequests(1)).thenReturn(requests);

        List<MoneyRequest> result = requestService.getOutgoingRequests(1);
        assertEquals(1, result.size());
        assertEquals(75.00, result.get(0).getAmount());
        verify(requestDAO).findOutgoingRequests(1);
    }
}
