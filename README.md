# School Domain-Driven Spring Boot Project

This project is a **Spring Boot REST API** for managing a private school’s digital processes, built with **Domain-Driven Design (DDD)** principles.
It goes beyond basic CRUD to enforce **business rules**, transactional consistency, and asynchronous processing.

---

##  Tech Stack

* Java 17
* Spring Boot 3.x
* Spring Data JPA
* Spring Validation (Jakarta Bean Validation)
* H2 In-Memory Database
* Spring Web
* Springdoc OpenAPI (Swagger UI)
* Lombok
* Async Processing (`@Async`)

---

## Setup Instructions

1. Clone the repository:

   ```bash
   git clone https://github.com/JunaidAfd/schoolmanagementsystem.git
   cd schoolmanagementsystem
   ```

2. Build and run the app:

   ```bash
   ./mvnw spring-boot:run
   ```

3. Access the API:

    * Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
    * H2 Console: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)

        * JDBC URL: `jdbc:h2:mem:testdb`
        * Username: `sa`
        * Password: *(leave blank)*

---

## API Endpoints Summary

### Student Management

* `POST /students` → Create a student
* `GET /students/{id}` → Get student by ID
* `PUT /students/{id}` → Update student
* `DELETE /students/{id}` → Delete student
* `GET /students` → List students (with pagination)

### Course Management

* `POST /courses` → Create a course
* `GET /courses/{id}` → Get course by ID
* `PUT /courses/{id}` → Update course
* `DELETE /courses/{id}` → Delete course
* `GET /courses` → List courses (with pagination)

### Enrollment & Grades

* `POST /enrollments` → Enroll a student in multiple courses
* `POST /enrollments/{enrollmentId}/grade` → Record or update a grade
* `GET /students/{id}/grades` → Fetch all grades and GPA of a student

### Data Import

* `POST /import/upload` → Upload CSV file for bulk student import (async)
* `GET /import/status/{jobId}` → Check status of import job

---

## Notes

* Business rules enforce:

    * Course capacity
    * Prerequisites
    * No duplicate enrollments
    * Only allow grade updates if the course is not completed
* Async data import allows large CSV uploads with progress monitoring.


