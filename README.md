# First Java CRUD – REST API Extension

**Student ID: 73599**
**Partner's student ID: 74169**

A Spring Boot customer manager. It has a Vaadin GUI and a JSON REST API that both work on the same H2 database.
This repository extends my earlier [First Java CRUD](https://github.com/73599Damilare/javacrudtask) assignment. That original repository has not been changed.

## Technologies

- Java 21+, Spring Boot 4, Spring Web MVC (REST controllers)
- Spring Data JPA with an H2 in-memory database
- Bean Validation (`@NotBlank`, `@Email`, `@Valid`)
- Vaadin 25 for the graphical interface

## How to run

You need JDK 21 or newer. Maven doesn't need to be installed because the wrapper is included.

```bash
# macOS / Linux
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

- GUI: http://localhost:8080/
- REST API: http://localhost:8080/api/customers

The database runs in memory. Every time the application starts it is filled with 5 demo customers (IDs 1–5), and any changes are lost when the application stops.

## Architecture

```
Browser (Vaadin GUI) ──► MainView / CustomerEditor ──┐
                                                     ├──► CustomerRepository (Spring Data JPA) ──► H2 database
HTTP client (JSON)   ──► CustomerRestController ─────┘
                         InfoController
                         CustomerStatisticsController (partner's contribution)
                         ApiErrorHandler (turns errors into 400 JSON responses)
```

## API endpoints

| Method | Endpoint | Description | Success | Errors |
|---|---|---|---|---|
| GET | `/api/customers` | Return all customers | 200 | – |
| GET | `/api/customers/{id}` | Return one customer by ID | 200 | 404, 400 (if the ID isn't a number) |
| GET | `/api/customers?name=John` | Filter by first or last name (contains, case-insensitive) | 200 | – |
| POST | `/api/customers` | Create a customer | 201 + `Location` header | 400 |
| PUT | `/api/customers/{id}` | Update a customer | 200 | 400, 404 |
| DELETE | `/api/customers/{id}` | Delete a customer | 204 | 404 |
| GET | `/api/info` | Application information | 200 | – |
| GET | `/api/customers/statistics` | Number of customers and the contributor's ID (added by my partner) | 200 | – |

Validation rules: `firstName` and `lastName` are required (at most 50 characters each). `email` is optional, but when it's given it must be a valid e-mail address.

## Example API requests

All of these requests are also in [`api-requests.http`](api-requests.http). You can run that file directly in IntelliJ IDEA.

```bash
# All customers
curl -i http://localhost:8080/api/customers

# One customer
curl -i http://localhost:8080/api/customers/1

# Filter by name
curl -i "http://localhost:8080/api/customers?name=kim"

# Create a customer -> 201 Created
curl -i -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Smith","email":"john.smith@example.com"}'

# Update a customer -> 200 OK
curl -i -X PUT http://localhost:8080/api/customers/1 \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Jack","lastName":"Stone-Updated","email":"jack.updated@example.com"}'

# Delete a customer -> 204 No Content
curl -i -X DELETE http://localhost:8080/api/customers/2

# Customer that doesn't exist -> 404 Not Found
curl -i http://localhost:8080/api/customers/999

# Invalid body -> 400 Bad Request
curl -i -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"firstName":"","lastName":"Smith","email":"not-an-email"}'

# Application info
curl -i http://localhost:8080/api/info

# Statistics
curl -i http://localhost:8080/api/customers/statistics
```

Example responses:

```json
// GET /api/customers/1
{"id":1,"firstName":"Jack","lastName":"Stone","email":"jack.stone@example.com"}

// GET /api/info
{"studentId":"73599","applicationName":"First Java CRUD REST","version":"1.0.0"}

// GET /api/customers/statistics
{"totalCustomers":5,"contributorStudentId":"74169"}

// POST with an invalid body -> 400
{"status":400,"error":"Bad Request","message":"Validation failed",
 "fieldErrors":{"firstName":"First name is required","email":"Email must be a valid e-mail address"}}
```

## Screenshots

These are in the [`doc`](doc) folder:

| Screenshot | Shows |
|---|---|
| `doc/01-app-running.png` | The application running locally (GUI and console) |
| `doc/02-get-all.png` | GET all customers |
| `doc/03-get-by-id.png` | GET a customer by ID |
| `doc/04-post.png` | POST, 201 Created |
| `doc/05-put.png` | PUT, 200 OK |
| `doc/06-delete.png` | DELETE, 204 No Content |
| `doc/07-filter.png` | Filtering by name |
| `doc/08-error-404.png` | Error response, 404 Not Found |
| `doc/09-error-400.png` | Error response, 400 Bad Request |
| `doc/10-statistics.png` | The statistics endpoint |
| `doc/11-info.png` | The `/api/info` endpoint |

Screenshots from the original assignment are in `doc/original-crud-screenshots/`.

## Team collaboration (Pull Requests)

- Pull Request my partner (74169) created in this repository, adding `GET /api/customers/statistics` (merged): https://github.com/vistula-team-project-73599/First-Java-CRUD-REST/pull/1
- Pull Request I created in my partner's repository, adding `GET /api/customers/statistics` (merged): https://github.com/vistula-team-project-74169/First-Java-CRUD-REST/pull/1
