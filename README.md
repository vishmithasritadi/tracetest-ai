# ⚡ TraceTest AI — Software Testing & QA Management Platform

[![Java 21](https://img.shields.io/badge/Java-21%20LTS-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Data JPA](https://img.shields.io/badge/Spring%20Data-JPA-blue.svg)](https://spring.io/projects/spring-data-jpa)
[![MySQL 8.0](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![JUnit 5](https://img.shields.io/badge/JUnit-5-red.svg)](https://junit.org/junit5/)
[![License](https://img.shields.io/badge/License-MIT-lightgrey.svg)](LICENSE)

> A modern, student-level enterprise test case management and defect tracking platform built with **Java 21**, **Spring Boot 3**, **Spring Data JPA**, **MySQL**, and **Vanilla HTML5/CSS/JavaScript**. Designed as a CSE placement portfolio project demonstrating clean layered architecture, relational database modeling, transactional integrity, REST API standards, and comprehensive JUnit 5 test automation.

---

## 📌 Problem Statement & Overview

In real-world software engineering, testing is not an afterthought—it requires rigorous planning, execution auditing, defect triage, and management reporting (similar to industry tools like **Jira Xray**, **TestRail**, and **Zephyr**).

**TraceTest AI** solves this problem by providing QA teams and developers with:
1. **Centralized Test Repository**: Document test specifications, preconditions, input sequences, expected results, priorities, and module ownership.
2. **Execution Audit Trail**: Rather than merely toggling a status flag, every test attempt logs the executing engineer, timestamp, actual results observed, and logs.
3. **Integrated Defect / Bug Tracking**: Failed tests can trigger bug reports directly linked to the failing test case, tracking severity and lifecycle status until resolution.
4. **Real-time Analytics Dashboard**: Computes dynamic test pass rates, module coverage distribution, and failure alerts directly from database records.
5. **Executive QA Summary Report**: One-click printable test summary report for engineering leads and release managers.

---

## 🏛️ System Architecture

TraceTest AI adheres strictly to the **Separation of Concerns** principle through a 4-tier Layered Architecture:

```mermaid
flowchart TD
    Client["Client Browser (HTML5 / CSS3 / Vanilla JS SPA)"]
    
    subgraph Spring_Boot_Backend ["Spring Boot Backend (Port 8087)"]
        Controller["REST Controller Layer\n(TestCaseController, BugController, DashboardController, ReportController)"]
        Exception["Centralized Exception Handler\n(@RestControllerAdvice - 400, 404, 500)"]
        DTO["DTO Validation Layer\n(Jakarta Bean Validation @Valid)"]
        Service["Service & Business Logic Layer\n(@Service, @Transactional)"]
        Repo["Data Access Repository Layer\n(Spring Data JPA - JpaRepository)"]
    end
    
    subgraph Database_Layer ["Relational Storage"]
        MySQL[("MySQL 8.0 Database\n(tracetest_ai_db)")]
        H2[("In-Memory H2 Database\n(Active during JUnit 5 Tests)")]
    end

    Client -->|HTTP / JSON REST API| Controller
    Controller --> DTO
    Controller --> Exception
    Controller --> Service
    Service --> Repo
    Repo -->|Production / Dev Profile| MySQL
    Repo -.->|Test Profile| H2
```

---

## 📊 Database & Entity-Relationship Diagram (ERD)

```mermaid
erDiagram
    TEST_CASE ||--o{ TEST_EXECUTION : "has history"
    TEST_CASE ||--o{ BUG : "can link"

    TEST_CASE {
        bigint id PK
        varchar(150) title
        text description
        varchar(80) module_name
        varchar(30) test_type "UNIT, INTEGRATION, SYSTEM, UI, SMOKE, REGRESSION"
        varchar(30) priority "LOW, MEDIUM, HIGH, CRITICAL"
        varchar(30) status "PENDING, PASSED, FAILED"
        text test_steps
        text expected_result
        text actual_result
        timestamp created_at
        timestamp updated_at
    }

    TEST_EXECUTION {
        bigint id PK
        bigint test_case_id FK
        varchar(100) executed_by
        varchar(30) execution_status "PASSED, FAILED, BLOCKED"
        text execution_notes
        timestamp executed_at
    }

    BUG {
        bigint id PK
        bigint test_case_id FK "nullable"
        varchar(150) title
        text description
        varchar(30) severity "LOW, MEDIUM, HIGH, CRITICAL"
        varchar(30) status "OPEN, IN_PROGRESS, RESOLVED, CLOSED"
        varchar(100) reported_by
        timestamp reported_at
        timestamp resolved_at "nullable"
    }
```

---

## 🚀 Key Features

| Feature | Description |
| :--- | :--- |
| **KPI Metrics Dashboard** | Real-time calculation of total test cases, pass/fail/pending counts, pass rate %, active bugs, and module distribution. |
| **Test Case CRUD** | Create, view, edit, and delete test cases with module categorization, test type, and priority indicators. |
| **Interactive Test Runner** | Record test execution attempts (`PASSED`, `FAILED`, `BLOCKED`) with tester attribution and actual results; automatically synchronizes test status. |
| **Audit Run History** | Retains full timestamped history of each test run for compliance and regression analysis. |
| **Defect / Bug Tracking** | Log bugs with severity (`CRITICAL`, `HIGH`, `MEDIUM`, `LOW`) linked to test cases, supporting quick status transitions (`OPEN` $\rightarrow$ `RESOLVED`). |
| **Executive QA Report** | Formats an executive summary report with test health metrics and failure triage ready for printing or PDF export. |
| **Built-in Sample Data** | Auto-seeds realistic test cases and defect tickets on first boot for instant demonstration. |

---

## 🛠️ Tech Stack & Tools

- **Language**: Java 21 LTS
- **Framework**: Spring Boot 3.4.3
- **ORM / Persistence**: Spring Data JPA & Hibernate 6.6
- **Database**: MySQL 8.0 (Production / Dev) & H2 Database (Automated Tests)
- **Validation**: Jakarta Bean Validation (`@NotBlank`, `@NotNull`, `@Size`)
- **Testing**: JUnit 5, Mockito, AssertJ, Spring MockMvc
- **Build Tool**: Apache Maven (via Maven Wrapper `mvnw`)
- **Frontend**: Semantic HTML5, Responsive Modern CSS, Vanilla ES6 JavaScript (Fetch API)

---

## ⚙️ Local Setup & Installation

### Prerequisites
- **Java Development Kit (JDK) 21** or higher installed. Verify via:
  ```powershell
  java -version
  ```
- **MySQL Server 8.0** installed and running on `localhost:3306`.

### 1. Database Setup

Create the database using MySQL Workbench or MySQL CLI:

```sql
CREATE DATABASE IF NOT EXISTS tracetest_ai_db;
```

Configure your database credentials using environment variables.

**Windows PowerShell:**

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/tracetest_ai_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "root"
```


### 2. Build & Run the Application
Open a terminal inside the project directory (`tracetest-ai/`) and execute:

**Windows (PowerShell / Command Prompt):**
```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
./mvnw spring-boot:run
```

Once started, open your web browser at:
👉 **`http://localhost:8087`**

---

## 🧪 Automated Testing

The project includes **40 automated JUnit 5 & MockMvc tests** spanning unit, integration, security, repository, controller, and end-to-end workflows.

To run all automated tests:
```powershell
.\mvnw.cmd test
```

### Test Suite Breakdown:
1. **`TestCaseRepositoryTest`**: Verifies entity mappings, cascade associations, and JPQL queries.
2. **`TestExecutionServiceTest`**: Verifies execution recording and automatic status synchronization (`FAILED` / `PASSED`).
3. **`BugServiceTest`**: Verifies bug lifecycle transitions and timestamp tracking (`resolvedAt`).
4. **`DashboardServiceTest`**: Tests statistical pass-rate math and module grouping algorithms.
5. **`TestCaseControllerTest`**: WebMvc tests verifying CRUD endpoints and validation constraints.
6. **`BugControllerTest`**: WebMvc tests verifying bug reporting and status updates.
7. **`DashboardControllerTest` & `ReportControllerTest`**: Tests analytical and summary endpoints.
8. **`TraceTestEndToEndWorkflowTest`**: Full end-to-end simulation of the testing lifecycle (Create $\rightarrow$ Fail $\rightarrow$ Log Bug $\rightarrow$ Resolve Bug $\rightarrow$ Re-test Pass $\rightarrow$ Metrics Update).
9. **`SecurityAuthIntegrationTest`**: Verifies user registration, authentication, role-based access control, and login redirection for Admin, Author, and User roles.

---

## 📡 REST API Reference

### 1. Test Cases (`/api/test-cases`)
- **`GET /api/test-cases`**: List test cases. Optional query params: `?status=PASSED&module=Authentication`
- **`GET /api/test-cases/{id}`**: Get test case by ID.
- **`POST /api/test-cases`**: Create new test case.
- **`PUT /api/test-cases/{id}`**: Update test case.
- **`DELETE /api/test-cases/{id}`**: Remove test case and associated history.
- **`GET /api/test-cases/modules`**: Retrieve list of all unique modules.

#### Sample `POST /api/test-cases` Payload:
```json
{
  "title": "Verify JWT Expiry on Inactive Session",
  "description": "Ensure expired tokens are rejected with 401 Unauthorized",
  "moduleName": "Authentication",
  "testType": "INTEGRATION",
  "priority": "HIGH",
  "testSteps": "1. Issue token with 5s TTL\n2. Wait 6 seconds\n3. Call protected endpoint",
  "expectedResult": "HTTP 401 with TokenExpiredException"
}
```

### 2. Test Execution (`/api`)
- **`POST /api/test-cases/{id}/execute`**: Record a test execution run.
- **`GET /api/test-cases/{id}/executions`**: Retrieve execution history for a test case.
- **`GET /api/executions/recent`**: Retrieve the 10 most recent executions.

#### Sample `POST /api/test-cases/1/execute` Payload:
```json
{
  "executedBy": "QA Tester",
  "status": "PASSED",
  "executionNotes": "Executed against staging environment. Response time 45ms.",
  "actualResult": "HTTP 200 OK returned with valid JWT."
}
```

### 3. Defect & Bug Tracking (`/api/bugs`)
- **`GET /api/bugs`**: List bugs. Optional query params: `?status=OPEN&severity=CRITICAL`
- **`GET /api/bugs/{id}`**: Retrieve specific bug.
- **`POST /api/bugs`**: Report a new bug (optionally linked to `testCaseId`).
- **`PUT /api/bugs/{id}`**: Update bug status or details.
- **`DELETE /api/bugs/{id}`**: Delete bug.
- **`GET /api/test-cases/{id}/bugs`**: Get all bugs linked to a test case.

### 4. Dashboard & Reports
- **`GET /api/dashboard/stats`**: Get aggregate statistics, pass rate %, and module breakdowns.
- **`GET /api/reports/summary`**: Get structured executive QA report data.

---

## 🎯 Campus Placement Interview Preparation Guide

When discussing this project in technical interviews, highlight the following design decisions:

### Q1: "Why did you choose a Layered Architecture over putting logic in Controllers?"
> **Answer**: *"Separation of Concerns. The Controller layer is only responsible for receiving HTTP requests, validating inputs via `@Valid`, and returning standardized HTTP response codes. All business logic, transaction demarcation (`@Transactional`), and DTO-to-entity mappings reside in the Service layer. The Repository layer abstracts database queries via Spring Data JPA. This makes each layer independently unit-testable and maintainable."*

### Q2: "Why do you use DTOs instead of exposing JPA Entities directly to the API?"
> **Answer**: *"Three main reasons:*
> 1. *Security & Over-posting Prevention: Clients should not be able to directly modify internal fields like timestamps or IDs.*
> 2. *Serialization & Decoupling: JPA Entities often have bidirectional relationships (`@ManyToOne`, `@OneToMany`) which cause circular reference serialization errors (infinite JSON loops) or lazy-loading exceptions (`LazyInitializationException`).*
> 3. *Validation: DTOs allow applying Jakarta Bean Validation (`@NotBlank`, `@Size`, `@NotNull`) tailored specifically to incoming API contracts."*

### Q3: "How do you handle database transactions and rollbacks?"
> **Answer**: *"By using Spring's `@Transactional` annotation on the service layer. For operations like recording a test execution—where we update the test case status and persist an execution audit record—both writes execute inside a single transactional boundary. If an unhandled runtime exception occurs, Spring rolls back the transaction, preventing partial data corruption."*

### Q4: "How are errors handled across your REST endpoints?"
> **Answer**: *"We use a centralized `@RestControllerAdvice` class (`GlobalExceptionHandler`). Instead of cluttering controllers with try-catch blocks, exceptions like `ResourceNotFoundException` automatically map to `404 Not Found`, and `MethodArgumentNotValidException` maps to `400 Bad Request` with a map of field-specific error messages. This guarantees a consistent JSON error contract for frontend consumers."*

---

## 📄 License
This project is open-source and available under the [MIT License](LICENSE).
