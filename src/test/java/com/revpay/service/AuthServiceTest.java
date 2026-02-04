package com.revpay.service;

import com.revpay.dao.BusinessAccountDAO;
import com.revpay.dao.UserDAO;
import com.revpay.model.User;
import com.revpay.security.PasswordUtils;
import com.revpay.security.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserDAO userDAO;

    @Mock
    private BusinessAccountDAO businessAccountDAO;


    @InjectMocks
    private AuthService authService;

    private void injectSessionManager() throws Exception {
        SessionManager mockSession = mock(SessionManager.class);
        Field field = AuthService.class.getDeclaredField("sessionManager");
        field.setAccessible(true);
        field.set(authService, mockSession);
    }

    @BeforeEach
    void setUp() throws Exception {
        injectSessionManager();
    }

    @Test
    void testLoginSuccess() {
        String email = "test@example.com";
        String password = "Password123";
        String hash = PasswordUtils.hashPassword(password);

        User user = new User();
        user.setUserId(1);
        user.setEmail(email);
        user.setPasswordHash(hash);
        user.setFailedLoginAttempts(0);

        when(userDAO.findByIdentifier(email)).thenReturn(user);

        User loggedInUser = authService.login(email, password);

        assertNotNull(loggedInUser);
        assertEquals(email, loggedInUser.getEmail());
        verify(userDAO).updateLastLogin(1);
    }

    @Test
    void testLoginFailureWrongPassword() {
        String email = "test@example.com";
        String password = "Password123";
        String hash = PasswordUtils.hashPassword(password);

        User user = new User();
        user.setUserId(1);
        user.setEmail(email);
        user.setPasswordHash(hash);

        when(userDAO.findByIdentifier(email)).thenReturn(user);

        User loggedInUser = authService.login(email, "WrongPass");

        assertNull(loggedInUser);
        verify(userDAO).updateFailedAttempts(eq(1), anyInt());
    }

    @Test
    void testLoginLockout() {
        String email = "locked@example.com";
        User user = new User();
        user.setUserId(2);
        user.setLockoutUntil(java.time.LocalDateTime.now().plusMinutes(10));

        when(userDAO.findByIdentifier(email)).thenReturn(user);

        User loggedInUser = authService.login(email, "AnyPass");

        assertNull(loggedInUser);
    }
}
