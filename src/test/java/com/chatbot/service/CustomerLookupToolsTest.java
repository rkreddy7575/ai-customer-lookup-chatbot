package com.chatbot.service;

import com.chatbot.model.CustomerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomerLookupToolsTest {

    private LookupService lookupService;
    private CustomerLookupTools tools;

    @BeforeEach
    void setUp() {
        lookupService = mock(LookupService.class);
        tools = new CustomerLookupTools(lookupService);
    }

    @Test
    void lookupById_returnsCustomer_whenFound() {
        CustomerRecord customer = new CustomerRecord(1, "John Smith", "john@example.com", "555-0100", "123 Main St");
        when(lookupService.lookupById(1)).thenReturn(Optional.of(customer));

        CustomerRecord result = tools.lookupById(1);

        assertNotNull(result);
        assertEquals("John Smith", result.getName());
    }

    @Test
    void lookupById_returnsNull_whenNotFound() {
        when(lookupService.lookupById(999)).thenReturn(Optional.empty());

        CustomerRecord result = tools.lookupById(999);

        assertNull(result);
    }

    @Test
    void lookupByEmail_returnsCustomer_whenFound() {
        CustomerRecord customer = new CustomerRecord(1, "John Smith", "john@example.com", "555-0100", "123 Main St");
        when(lookupService.lookupByEmail("john@example.com")).thenReturn(Optional.of(customer));

        CustomerRecord result = tools.lookupByEmail("john@example.com");

        assertNotNull(result);
        assertEquals("john@example.com", result.getEmail());
    }

    @Test
    void lookupByEmail_returnsNull_whenNotFound() {
        when(lookupService.lookupByEmail("unknown@example.com")).thenReturn(Optional.empty());

        CustomerRecord result = tools.lookupByEmail("unknown@example.com");

        assertNull(result);
    }

    @Test
    void lookupByName_returnsMatchingCustomers() {
        List<CustomerRecord> customers = List.of(
                new CustomerRecord(1, "John Smith", "john@example.com", "555-0100", "123 Main St"),
                new CustomerRecord(2, "John Doe", "johnd@example.com", "555-0200", "456 Oak Ave")
        );
        when(lookupService.lookupByName("John")).thenReturn(customers);

        List<CustomerRecord> result = tools.lookupByName("John");

        assertEquals(2, result.size());
    }

    @Test
    void lookupByName_returnsEmptyList_whenNoMatches() {
        when(lookupService.lookupByName("Nobody")).thenReturn(List.of());

        List<CustomerRecord> result = tools.lookupByName("Nobody");

        assertTrue(result.isEmpty());
    }
}
