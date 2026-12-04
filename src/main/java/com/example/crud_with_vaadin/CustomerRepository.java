package com.example.crud_with_vaadin;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA generates the SQL for these methods from their names.
 * JpaRepository already gives us findAll, findById, save, deleteById, existsById and count.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Used by the Vaadin GUI filter (unchanged from the original application)
    List<Customer> findByLastNameStartsWithIgnoreCase(String lastName);

    // Used by GET /api/customers?name=John
    // SQL: ... WHERE UPPER(first_name) LIKE UPPER('%John%') OR UPPER(last_name) LIKE UPPER('%John%')
    List<Customer> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName);
}
