package com.chatbot.repository;

import com.chatbot.model.CustomerRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<CustomerRecord, Integer> {

    Optional<CustomerRecord> findByEmail(String email);

    @Query("SELECT c FROM CustomerRecord c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<CustomerRecord> findByNameContainingIgnoreCase(@Param("name") String name);
}
