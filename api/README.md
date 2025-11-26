
# Employee Management API

A Spring Boot-based RESTful API for managing employee data. This application provides endpoints to create, retrieve, search, and delete employee records, featuring caching, validation, and robust error handling.

---

## Table of Contents

- [Features](#features)  
- [Technologies](#technologies)  
- [Getting Started](#getting-started)  
- [API Endpoints](#api-endpoints)  
- [Testing](#testing)  
- [Documentation](#documentation)  
- [Contributing](#contributing)  
- [License](#license)  

---

## Features

- Retrieve all employees with 5-minute caching  
- Search employees by name (case-insensitive)  
- Fetch employee details by ID with 10-minute caching  
- Get highest salary and top 10 highest earning employees (cached for 3 minutes)  
- Create new employee records with validation  
- Delete employees by ID  
- Detailed error responses for validation failures, rate limiting, and service unavailability  
- Built-in retry and rate limit handling  
- OpenAPI (Swagger) documentation  

---

## Technologies

- Java 17  
- Spring Boot (WebFlux)  
- Project Reactor  
- Lombok  
- JUnit 5, Mockito for testing  
- Gradle build tool  
- OpenAPI / Swagger UI for API documentation  

---

## Getting Started

### Prerequisites

- Java 17 or higher installed  
- Gradle installed or use the Gradle wrapper  
- An IDE like IntelliJ IDEA, Eclipse, or VS Code (optional)  

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/manojsingla28/java-employee-challenge.git
   cd java-employee-challenge
   ```

2. Build the project using Gradle:

   ```bash
   ./gradlew clean build
   ```

3. Run the application:

   ```bash
   ./gradlew bootRun
   ```

4. The API will be accessible at: `http://localhost:8111/api/v1/employee`

---

## API Endpoints

| HTTP Method | Endpoint                         						| Description                                 |
|-------------|---------------------------------------------------------|---------------------------------------------|
| GET         | `/api/v1/employee`               						| Get all employees                           |
| GET         | `/api/v1/employee/search/{name}`						| Search employees by name                    |
| GET         | `/api/v1/employee/{id}`          						| Get employee by ID                          |
| GET         | `/api/v1/employee/highestSalary`						| Get highest salary                          |
| GET         | `/api/v1/employee/topTenHighestEarningEmployeeNames`    | Get top 10 highest earning employees        |
| POST        | `/api/v1/employee`               						| Create a new employee                       |
| DELETE      | `/api/v1/employee/{id}`          						| Delete employee by ID                       |

Refer to the Swagger UI for detailed request/response schemas and example payloads.

---

## Testing

Run unit and integration tests using Gradle:

```bash
./gradlew test
```

Test reports will be generated under `build/reports/tests/test/index.html`.

---

## Documentation

Swagger UI is available at:

```
http://localhost:8080/swagger-ui.html
```

It provides interactive API documentation for easy exploration and testing.
