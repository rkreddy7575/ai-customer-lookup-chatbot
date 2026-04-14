package com.chatbot.config;

import com.chatbot.model.CustomerRecord;
import com.chatbot.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CustomerRepository customerRepository;

    public DataSeeder(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public void run(String... args) {
        if (customerRepository.count() > 0) {
            log.info("Database already seeded, skipping.");
            return;
        }

        List<CustomerRecord> customers = List.of(
                new CustomerRecord(null, "John Smith", "john.smith@example.com", "555-0100", "123 Main St, Springfield, IL"),
                new CustomerRecord(null, "Jane Doe", "jane.doe@example.com", "555-0101", "456 Oak Ave, Portland, OR"),
                new CustomerRecord(null, "Alice Johnson", "alice.johnson@example.com", "555-0102", "789 Pine Rd, Austin, TX"),
                new CustomerRecord(null, "Bob Williams", "bob.williams@example.com", "555-0103", "321 Elm St, Denver, CO"),
                new CustomerRecord(null, "Charlie Brown", "charlie.brown@example.com", "555-0104", "654 Maple Dr, Seattle, WA"),
                new CustomerRecord(null, "Diana Prince", "diana.prince@example.com", "555-0105", "987 Cedar Ln, Boston, MA"),
                new CustomerRecord(null, "Edward Norton", "edward.norton@example.com", "555-0106", "147 Birch Blvd, Miami, FL"),
                new CustomerRecord(null, "Fiona Green", "fiona.green@example.com", "555-0107", "258 Walnut Way, Chicago, IL"),
                new CustomerRecord(null, "George Martin", "george.martin@example.com", "555-0108", "369 Spruce Ct, San Francisco, CA"),
                new CustomerRecord(null, "Hannah Lee", "hannah.lee@example.com", "555-0109", "480 Willow Pl, New York, NY")
        );

        customerRepository.saveAll(customers);
        log.info("Seeded database with {} sample customer records.", customers.size());
    }
}
