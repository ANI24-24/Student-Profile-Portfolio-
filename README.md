# Student Profile Portfolio

A student portfolio built as Spring Boot microservices. Each service is its own Maven project, runs on its own port and owns its own database.

> **Status: work in progress (first half).** The Student and User services are in place. The Project and Message services and the React frontend are still to come.

## Services so far

| Service | Port | Owns | Database |
|---|---|---|---|
| student-service | 8081 | Student profiles, skills, CGPA | H2 in memory |
| user-service | 8082 | Sign-up and sign-in, BCrypt password hashes | MySQL (`portfolio_users`) |

## Run it

Needs JDK 17+ and Maven 3.9+ (or IntelliJ's bundled Maven). MySQL 8 is only needed for the user service.

```bash
cd student-service && mvn spring-boot:run
cd user-service && mvn spring-boot:run
```

Sample requests are in `student-service/student-test.http` and `user-service/user-test.http`.

## Planned

- Project service (portfolio projects, featured flag)
- Message service (contact form inbox)
- React frontend with login
- API-key protection across all services
