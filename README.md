# EduSmart Mini

Simple internship-friendly Spring Boot backend for EduSmart.

## Tech Stack

- Java 17
- Spring Boot
- Spring Security
- JWT
- Spring Data JPA / Hibernate
- MySQL
- Lombok
- Swagger OpenAPI

## Run

Update MySQL username/password in:

```text
src/main/resources/application.yml
```

Then run:

```bash
mvn spring-boot:run
```

Swagger:

```text
http://localhost:8080/swagger-ui.html
```

Default admin:

```text
email: admin@edusmart.com
password: Admin@123
```
