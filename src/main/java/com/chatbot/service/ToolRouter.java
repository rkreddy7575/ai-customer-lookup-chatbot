package com.chatbot.service;

import com.chatbot.exception.ToolExecutionException;
import com.chatbot.model.CustomerRecord;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class ToolRouter {

    private final LookupService lookupService;

    public ToolRouter(LookupService lookupService) {
        this.lookupService = lookupService;
    }

    public List<CustomerRecord> execute(String toolName, Map<String, Object> arguments) {
        return switch (toolName) {
            case "lookupById" -> executeLookupById(arguments);
            case "lookupByEmail" -> executeLookupByEmail(arguments);
            case "lookupByName" -> executeLookupByName(arguments);
            default -> throw new ToolExecutionException("Unknown tool: " + toolName);
        };
    }

    private List<CustomerRecord> executeLookupById(Map<String, Object> arguments) {
        Object rawId = arguments.get("customerId");
        if (rawId == null) {
            throw new ToolExecutionException("Missing required argument 'customerId' for lookupById");
        }
        int customerId;
        try {
            customerId = rawId instanceof Number n ? n.intValue() : Integer.parseInt(rawId.toString());
        } catch (NumberFormatException e) {
            throw new ToolExecutionException("Invalid argument 'customerId': expected an integer, got '" + rawId + "'");
        }
        Optional<CustomerRecord> result = lookupService.lookupById(customerId);
        return result.map(List::of).orElseGet(List::of);
    }

    private List<CustomerRecord> executeLookupByEmail(Map<String, Object> arguments) {
        Object rawEmail = arguments.get("email");
        if (rawEmail == null) {
            throw new ToolExecutionException("Missing required argument 'email' for lookupByEmail");
        }
        if (!(rawEmail instanceof String email)) {
            throw new ToolExecutionException("Invalid argument 'email': expected a string, got '" + rawEmail + "'");
        }
        Optional<CustomerRecord> result = lookupService.lookupByEmail(email);
        return result.map(List::of).orElseGet(List::of);
    }

    private List<CustomerRecord> executeLookupByName(Map<String, Object> arguments) {
        Object rawName = arguments.get("name");
        if (rawName == null) {
            throw new ToolExecutionException("Missing required argument 'name' for lookupByName");
        }
        if (!(rawName instanceof String name)) {
            throw new ToolExecutionException("Invalid argument 'name': expected a string, got '" + rawName + "'");
        }
        return lookupService.lookupByName(name);
    }
}
