package com.chatbot.service;

import com.chatbot.exception.DatabaseUnavailableException;
import com.chatbot.model.CustomerRecord;
import com.chatbot.repository.CustomerRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LookupService {

    private final CustomerRepository customerRepository;

    public LookupService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Optional<CustomerRecord> lookupById(int customerId) {
        try {
            return customerRepository.findById(customerId);
        } catch (DataAccessException e) {
            throw new DatabaseUnavailableException("Failed to look up customer by ID: " + customerId, e);
        }
    }

    public Optional<CustomerRecord> lookupByEmail(String email) {
        try {
            return customerRepository.findByEmail(email);
        } catch (DataAccessException e) {
            throw new DatabaseUnavailableException("Failed to look up customer by email: " + email, e);
        }
    }

    public List<CustomerRecord> lookupByName(String name) {
        try {
            return customerRepository.findByNameContainingIgnoreCase(name);
        } catch (DataAccessException e) {
            throw new DatabaseUnavailableException("Failed to look up customer by name: " + name, e);
        }
    }
}
