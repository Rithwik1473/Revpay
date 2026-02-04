package com.revpay.service;

import com.revpay.dao.InvoiceDAO;
import com.revpay.dao.BusinessAccountDAO;
import com.revpay.dao.UserDAO;
import com.revpay.model.Invoice;
import com.revpay.model.InvoiceItem;
import com.revpay.model.BusinessAccount;
import com.revpay.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("Invoice Service Tests")
@ExtendWith(MockitoExtension.class)
public class InvoiceServiceTest {

    @Mock
    private InvoiceDAO invoiceDAO;

    @Mock
    private BusinessAccountDAO businessAccountDAO;

    @Mock
    private UserDAO userDAO;

    @InjectMocks
    private InvoiceService invoiceService;

    @Test
    @DisplayName("Create invoice should fail for non-existent customer")
    void testCreateInvoiceCustomerNotFound() {
        when(userDAO.findByIdentifier("unknown@email.com")).thenReturn(null);

        List<InvoiceItem> items = new ArrayList<>();
        items.add(new InvoiceItem("Test Item", 1, 100.00));

        Invoice result = invoiceService.createInvoice(1, "unknown@email.com", LocalDate.now().plusDays(30), items);
        assertNull(result);
        verify(userDAO).findByIdentifier("unknown@email.com");
    }

    @Test
    @DisplayName("Create invoice should fail for non-existent business")
    void testCreateInvoiceBusinessNotFound() {
        User customer = new User();
        customer.setUserId(2);
        customer.setEmail("customer@email.com");

        when(userDAO.findByIdentifier("customer@email.com")).thenReturn(customer);
        when(businessAccountDAO.findById(999)).thenReturn(null);

        List<InvoiceItem> items = new ArrayList<>();
        items.add(new InvoiceItem("Test Item", 1, 100.00));

        Invoice result = invoiceService.createInvoice(999, "customer@email.com", LocalDate.now().plusDays(30), items);
        assertNull(result);
    }

    @Test
    @DisplayName("Get business invoices should return list")
    void testGetBusinessInvoices() {
        List<Invoice> invoices = new ArrayList<>();
        Invoice inv = new Invoice();
        inv.setInvoiceId(1);
        inv.setTotalAmount(500.00);
        inv.setStatus("PENDING");
        invoices.add(inv);

        when(invoiceDAO.findByBusinessId(1)).thenReturn(invoices);

        List<Invoice> result = invoiceService.getBusinessInvoices(1);
        assertEquals(1, result.size());
        assertEquals(500.00, result.get(0).getTotalAmount());
        verify(invoiceDAO).findByBusinessId(1);
    }

    @Test
    @DisplayName("Get customer invoices should return list")
    void testGetCustomerInvoices() {
        List<Invoice> invoices = new ArrayList<>();
        Invoice inv = new Invoice();
        inv.setInvoiceId(1);
        inv.setTotalAmount(250.00);
        inv.setStatus("PENDING");
        invoices.add(inv);

        when(invoiceDAO.findByCustomerId(1)).thenReturn(invoices);

        List<Invoice> result = invoiceService.getCustomerInvoices(1);
        assertEquals(1, result.size());
        assertEquals(250.00, result.get(0).getTotalAmount());
        verify(invoiceDAO).findByCustomerId(1);
    }

    @Test
    @DisplayName("Get invoice should return invoice by ID")
    void testGetInvoice() {
        Invoice invoice = new Invoice();
        invoice.setInvoiceId(1);
        invoice.setInvoiceNumber("INV-1-123456");
        invoice.setTotalAmount(1000.00);

        when(invoiceDAO.findById(1)).thenReturn(invoice);

        Invoice result = invoiceService.getInvoice(1);
        assertNotNull(result);
        assertEquals("INV-1-123456", result.getInvoiceNumber());
        assertEquals(1000.00, result.getTotalAmount());
        verify(invoiceDAO).findById(1);
    }

    @Test
    @DisplayName("Cancel invoice should fail for non-existent invoice")
    void testCancelNonExistentInvoice() {
        when(invoiceDAO.findById(999)).thenReturn(null);

        boolean result = invoiceService.cancelInvoice(999, 1);
        assertFalse(result);
        verify(invoiceDAO).findById(999);
    }

    @Test
    @DisplayName("Cancel invoice should fail for paid invoice")
    void testCancelPaidInvoice() {
        Invoice invoice = new Invoice();
        invoice.setInvoiceId(1);
        invoice.setBusinessId(1);
        invoice.setStatus("PAID");

        when(invoiceDAO.findById(1)).thenReturn(invoice);

        boolean result = invoiceService.cancelInvoice(1, 1);
        assertFalse(result);
        verify(invoiceDAO).findById(1);
    }

    @Test
    @DisplayName("Pay invoice should fail for non-existent invoice")
    void testPayNonExistentInvoice() {
        when(invoiceDAO.findById(999)).thenReturn(null);

        boolean result = invoiceService.payInvoice(999, 1);
        assertFalse(result);
        verify(invoiceDAO).findById(999);
    }
}
