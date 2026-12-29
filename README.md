# Smart Subscription Tracker

A RESTful backend application built with Java and Spring Boot to manage recurring subscriptions, monitor renewal dates, and calculate subscription expenses.

## Features

- Create, view, update, and delete subscriptions.
- Categorize subscriptions.
- Filter subscriptions by active or cancelled status.
- Search subscriptions by name.
- Calculate monthly and yearly expenses.
- Track upcoming renewals within the next 30 days.
- Pagination and sorting.
- Request validation and global exception handling.
- Unit testing with JUnit 5 and Mockito.

## Technologies Used

- **Language:** Java
- **Framework:** Spring Boot
- **Database:** MySQL
- **ORM:** Hibernate
- **Persistence:** Spring Data JPA
- **Build Tool:** Maven
- **Testing:** JUnit 5, Mockito
- **API:** REST

## Project Structure

```text
src/
├── main/
│   ├── java/com/harish/subscriptiontracker/
│   │   ├── controller/
│   │   ├── entity/
│   │   ├── enums/
│   │   ├── exception/
│   │   ├── repository/
│   │   └── service/
│   └── resources/
└── test/
    └── java/com/harish/subscriptiontracker/
```

## Database Configuration

1. Install MySQL Server.
2. Create a database:

```sql
CREATE DATABASE subscription_tracker;
```

3. Copy `src/main/resources/application.properties.example` to `application.properties` in the same directory.
4. Update the MySQL username and password.

## Running the Application

Make sure Java and MySQL are installed.

Run the application using Maven Wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs at:

`http://localhost:8081`

Health check:

`GET http://localhost:8081/api/health`

Hibernate automatically creates or updates the database table using the configured JPA settings.

## API Documentation

Base URL: `http://localhost:8081/api/subscriptions`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/` | Add subscription |
| GET | `/` | Get all subscriptions |
| GET | `/{id}` | Get subscription by ID |
| PUT | `/{id}` | Update subscription |
| DELETE | `/{id}` | Delete subscription |
| GET | `/expenses/monthly` | Calculate monthly expenses |
| GET | `/expenses/yearly` | Calculate yearly expenses |
| GET | `/upcoming` | Get upcoming renewals |
| GET | `/status/{status}` | Filter by status |
| GET | `/category/{category}` | Filter by category |
| GET | `/search?name=Netflix` | Search by name |
| GET | `/page?page=0&size=5&sortBy=price&direction=desc` | Pagination and sorting |

## Sample JSON Request

Use the following JSON body with `POST /api/subscriptions`:

```json
{
  "name": "Netflix",
  "price": 799.00,
  "billingCycle": "MONTHLY",
  "category": "Entertainment",
  "renewalDate": "2027-01-28",
  "status": "ACTIVE"
}
```

Allowed billing cycles:
- `MONTHLY`
- `YEARLY`

Allowed statuses:
- `ACTIVE`
- `CANCELLED`

## Running Tests

Execute all tests using:

```powershell
.\mvnw.cmd test
```

The project includes unit tests for subscription management, expense calculations, filtering, searching, and pagination.

## Future Improvements

- User authentication and authorization.
- Frontend dashboard.
- Automated renewal reminders.
- Subscription analytics and visual reports.

---

**Developed as a Java Backend Development project using Spring Boot and MySQL.**