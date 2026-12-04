package com.example.crud_with_vaadin;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JPA entity = one row in the CUSTOMER table (H2 in-memory database).
 * The same object is used by the Vaadin GUI and is converted to/from JSON by the REST API.
 *
 * The validation annotations below are checked:
 *  - by the REST API, because the controller uses @Valid  -> invalid JSON body = 400 Bad Request
 *  - by the GUI, because CustomerEditor uses a BeanValidationBinder -> error shown next to the field
 */
@Entity
public class Customer {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must have at most 50 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name must have at most 50 characters")
    private String lastName;

    // Optional field, but if it is filled in it must look like an e-mail address.
    @Email(message = "Email must be a valid e-mail address")
    private String email;

    // JPA needs a no-argument constructor
    protected Customer() {
    }

    public Customer(String firstName, String lastName) {
        this(firstName, lastName, null);
    }

    public Customer(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return String.format("Customer[id=%d, firstName='%s', lastName='%s', email='%s']",
                id, firstName, lastName, email);
    }
}
