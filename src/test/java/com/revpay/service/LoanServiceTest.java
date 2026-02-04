package com.revpay.service;

import com.revpay.dao.LoanDAO;
import com.revpay.dao.BusinessAccountDAO;
import com.revpay.model.Loan;
import com.revpay.model.BusinessAccount;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("Loan Service Tests")
@ExtendWith(MockitoExtension.class)
public class LoanServiceTest {

    @Mock
    private LoanDAO loanDAO;

    @Mock
    private BusinessAccountDAO businessAccountDAO;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private LoanService loanService;

    @Test
    @DisplayName("Apply for loan should fail for invalid amount")
    void testApplyLoanInvalidAmount() {
        BusinessAccount business = new BusinessAccount();
        business.setBusinessId(1);
        business.setVerified(true);

        when(businessAccountDAO.findById(1)).thenReturn(business);

        Loan result = loanService.applyForLoan(1, -1000.00, "Business expansion", 12);
        assertNull(result);
    }

    @Test
    @DisplayName("Apply for loan should fail for non-existent business")
    void testApplyLoanBusinessNotFound() {
        when(businessAccountDAO.findById(999)).thenReturn(null);

        Loan result = loanService.applyForLoan(999, 5000.00, "Business expansion", 12);
        assertNull(result);
    }

    @Test
    @DisplayName("Apply for loan should fail for invalid term")
    void testApplyLoanInvalidTerm() {
        BusinessAccount business = new BusinessAccount();
        business.setBusinessId(1);
        business.setVerified(true);

        when(businessAccountDAO.findById(1)).thenReturn(business);

        Loan result = loanService.applyForLoan(1, 5000.00, "Business expansion", 0);
        assertNull(result);
    }

    @Test
    @DisplayName("Apply for loan should succeed for valid request")
    void testApplyLoanSuccess() {
        BusinessAccount business = new BusinessAccount();
        business.setBusinessId(1);
        business.setVerified(true);

        when(businessAccountDAO.findById(1)).thenReturn(business);
        when(loanDAO.createLoan(any(Loan.class))).thenAnswer(invocation -> {
            Loan loan = invocation.getArgument(0);
            loan.setLoanId(1);
            return loan;
        });

        Loan result = loanService.applyForLoan(1, 5000.00, "Business expansion", 12);

        assertNotNull(result);
        assertEquals(5000.00, result.getAmount());
        assertEquals("Business expansion", result.getPurpose());
        assertEquals(12, result.getTermMonths());
        verify(loanDAO).createLoan(any(Loan.class));
    }

    @Test
    @DisplayName("Get loans should return list for business")
    void testGetLoans() {
        List<Loan> loans = new ArrayList<>();
        Loan loan = new Loan();
        loan.setLoanId(1);
        loan.setAmount(5000.00);
        loan.setStatus("ACTIVE");
        loans.add(loan);

        when(loanDAO.findByBusinessId(1)).thenReturn(loans);

        List<Loan> result = loanService.getLoans(1);
        assertEquals(1, result.size());
        assertEquals(5000.00, result.get(0).getAmount());
        verify(loanDAO).findByBusinessId(1);
    }

    @Test
    @DisplayName("Get total outstanding balance should calculate correctly")
    void testGetTotalOutstandingBalance() {
        List<Loan> loans = new ArrayList<>();

        Loan loan1 = new Loan();
        loan1.setLoanId(1);
        loan1.setRemainingBalance(3000.00);
        loan1.setStatus("ACTIVE");
        loans.add(loan1);

        Loan loan2 = new Loan();
        loan2.setLoanId(2);
        loan2.setRemainingBalance(2000.00);
        loan2.setStatus("ACTIVE");
        loans.add(loan2);

        when(loanDAO.findByBusinessId(1)).thenReturn(loans);

        double total = loanService.getTotalOutstandingBalance(1);
        assertEquals(5000.00, total);
        verify(loanDAO).findByBusinessId(1);
    }

    @Test
    @DisplayName("Get loan should return loan by ID")
    void testGetLoan() {
        Loan loan = new Loan();
        loan.setLoanId(1);
        loan.setAmount(10000.00);
        loan.setPurpose("Equipment purchase");

        when(loanDAO.findById(1)).thenReturn(loan);

        Loan result = loanService.getLoan(1);
        assertNotNull(result);
        assertEquals(10000.00, result.getAmount());
        assertEquals("Equipment purchase", result.getPurpose());
        verify(loanDAO).findById(1);
    }

    @Test
    @DisplayName("Make payment should fail for non-existent loan")
    void testMakePaymentNonExistentLoan() {
        when(loanDAO.findById(999)).thenReturn(null);

        boolean result = loanService.makePayment(999, 1, 500.00);
        assertFalse(result);
        verify(loanDAO).findById(999);
    }
}
