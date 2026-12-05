package com.example.crud_with_vaadin;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/customers/statistics -> {"totalCustomers":5,"contributorStudentId":"74169"}
 *
 * totalCustomers is counted from the database on every request (SQL: SELECT COUNT(*) FROM customer),
 * so it changes when customers are added or deleted through the GUI or the REST API.
 *
 * Spring prefers the literal path "/api/customers/statistics" over the pattern "/api/customers/{id}",
 * so this request is not treated as a customer ID.
 */
@RestController
public class CustomerStatisticsController {

    // Student ID of the partner who implemented this endpoint
    static final String CONTRIBUTOR_STUDENT_ID = "74169";

    public record CustomerStatistics(long totalCustomers, String contributorStudentId) {
    }

    private final CustomerRepository repository;

    public CustomerStatisticsController(CustomerRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/customers/statistics")
    public CustomerStatistics statistics() {
        return new CustomerStatistics(repository.count(), CONTRIBUTOR_STUDENT_ID);
    }
}
