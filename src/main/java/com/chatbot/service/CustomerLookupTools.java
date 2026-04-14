package com.chatbot.service;

import com.chatbot.model.CustomerRecord;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

import java.util.List;

public class CustomerLookupTools {

    private final LookupService lookupService;

    public CustomerLookupTools(LookupService lookupService) {
        this.lookupService = lookupService;
    }

    @Tool("Look up a customer by their unique customer ID")
    public CustomerRecord lookupById(@P("The customer ID") int customerId) {
        return lookupService.lookupById(customerId).orElse(null);
    }

    @Tool("Look up a customer by their email address")
    public CustomerRecord lookupByEmail(@P("The customer email address") String email) {
        return lookupService.lookupByEmail(email).orElse(null);
    }

    @Tool("Look up customers by name (partial match supported)")
    public List<CustomerRecord> lookupByName(@P("The customer name to search for") String name) {
        return lookupService.lookupByName(name);
    }
}
