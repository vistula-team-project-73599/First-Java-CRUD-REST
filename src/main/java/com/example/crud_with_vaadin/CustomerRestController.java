package com.example.crud_with_vaadin;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * REST API for customers. Every method returns JSON.
 * It uses the same CustomerRepository as the Vaadin GUI, so both work on the same data.
 *
 *  GET    /api/customers             -> 200 + list of all customers
 *  GET    /api/customers?name=John   -> 200 + customers whose first OR last name contains "John"
 *  GET    /api/customers/{id}        -> 200 + one customer, or 404 if it does not exist
 *  POST   /api/customers             -> 201 + the created customer (400 if the body is invalid)
 *  PUT    /api/customers/{id}        -> 200 + the updated customer (400 invalid body, 404 not found)
 *  DELETE /api/customers/{id}        -> 204 No Content, or 404 if it does not exist
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerRestController {

    private final CustomerRepository repository;

    // Constructor injection: Spring passes in the repository bean
    public CustomerRestController(CustomerRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Customer> getAll(@RequestParam(required = false) String name) {
        if (name != null && !name.isBlank()) {
            return repository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name);
        }
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)                       // found     -> 200 OK
                .orElse(ResponseEntity.notFound().build());    // not found -> 404 Not Found
    }

    @PostMapping
    public ResponseEntity<Customer> create(@Valid @RequestBody Customer body) {
        // We build a new object so that an "id" sent by the client is ignored
        // (the database always generates the id).
        Customer saved = repository.save(new Customer(body.getFirstName(), body.getLastName(), body.getEmail()));
        URI location = URI.create("/api/customers/" + saved.getId());
        return ResponseEntity.created(location).body(saved);   // 201 Created + Location header
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> update(@PathVariable Long id, @Valid @RequestBody Customer body) {
        return repository.findById(id)
                .map(existing -> {
                    existing.setFirstName(body.getFirstName());
                    existing.setLastName(body.getLastName());
                    existing.setEmail(body.getEmail());
                    return ResponseEntity.ok(repository.save(existing));   // 200 OK
                })
                .orElse(ResponseEntity.notFound().build());                // 404 Not Found
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();      // 404 Not Found
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();         // 204 No Content
    }
}
