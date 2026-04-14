package com.chatbot.dto;

import com.chatbot.model.CustomerRecord;

public record CustomerDto(
    int customerId,
    String name,
    String email,
    String phone,
    String address
) {
    public static CustomerDto from(CustomerRecord record) {
        return new CustomerDto(
            record.getCustomerId(),
            record.getName(),
            record.getEmail(),
            record.getPhone(),
            record.getAddress()
        );
    }
}
