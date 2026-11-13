# Portline

Portline is the name of this project: a student portfolio that runs on four microservices.


My Unit-4 Student Profile Portfolio, split into four Spring Boot microservices with a React frontend. Each service is its own Maven project, runs on its own port and owns its own database. The frontend talks to all four, and every request carries an API key.

It follows the same steps as the SkillHub "Moving to Microservices" practical (Course Service on 8081 with H2, User Service on 8082 with MySQL and BCrypt, React on 5173 with CORS), applied to the student portfolio.

## The five servers

```
                         ┌──────────────────────────┐
                    ┌───▶│ student-service   :8081  │  H2  (studentdb)
                    │    └────────────┬─────────────┘
                    │                 │ internal API key
 ┌───────────────┐  │    ┌────────────▼─────────────┐
 │ React (Vite)  │──┼───▶│ project-service   :8083  │  H2  (projectdb)
 │ :5173         │  │    └──────────────────────────┘
 └───────────────┘  │    ┌──────────────────────────┐
   X-API-KEY on     ├───▶│ user-service      :8082  │  MySQL (portfolio_users)
   every request    │    └──────────────────────────┘
                    │    ┌──────────────────────────┐
                    └───▶│ message-service   :8084  │  H2  (messagedb)
                         └──────────────────────────┘
```

| Server | Port | Owns | Database |
|---|---|---|---|
| frontend | 5173 | The React pages | none |
| student-service | 8081 | Student profiles, skills, CGPA, portfolio summary | H2 in memory, `jdbc:h2:mem:studentdb` |
| user-service | 8082 | Sign-up and sign-in, BCrypt password hashes, login attempts | MySQL, `portfolio_users` |
| project-service | 8083 | Portfolio projects, status, featured flag | H2 in memory, `jdbc:h2:mem:projectdb` |
| message-service | 8084 | Contact-form messages and each student's inbox | H2 in memory, `jdbc:h2:mem:messagedb` |

No service reads another service's database. When the Student Service needs a student's projects for the portfolio summary, it calls the Project Service over HTTP (`GET http://localhost:8083/api/projects?studentId=1`) with the internal API key. Projects refer to students by a plain `studentId` number, the same way `Attempt.userId` works in the Multiplication example, because the `Student` entity lives in a different service.

### How this maps to SkillHub

| SkillHub practical | This project |
|---|---|
| Course Service, port 8081, H2 | Student Service, port 8081, H2 (plus Project and Message services on 8083 and 8084) |
| User Service, port 8082, MySQL, BCrypt, `UserResponse` | User Service, port 8082, MySQL, BCrypt, `UserResponse` |
| `POST /api/users` and `POST /api/users/login` | Same endpoints |
| `@CrossOrigin(origins = "http://localhost:5173")` on the controller | Same annotation on every controller, plus `WebConfig` so the 401 from the API key check also gets CORS headers |
| React `fetch()` with `useEffect` and `useState` | Same, through one `api()` helper that adds the API key |
| `@Bean CommandLineRunner` in the main class for sample data | Same, in each `...Application.java` |
| `course-test.http` in the project folder | `student-test.http`, `user-test.http`, `project-test.http`, `message-test.http` |
| `Register()` with login/register modes at `/login` | `LoginPage` with the same two modes at `/login`, shown before any other page |
| Passwords hashed with `BCryptPasswordEncoder`, `UserResponse` hides them | Same |
| H2 console at `/h2-console` | Same, on 8081, 8083 and 8084 |

## What you need

- JDK 17 or newer (21 and 25 both work)
- IntelliJ IDEA (its bundled Maven is enough), or Maven 3.9 on your PATH
- Node.js 18 or newer for the frontend
- MySQL 8 for the User Service. If you don't have it, run that one service with the `h2` profile instead (see below).

## Run it

### 1. Set your MySQL password

Open `user-service/src/main/resources/application.properties` and replace `YOUR_MYSQL_PASSWORD` with your MySQL root password. The database `portfolio_users` is created automatically on first start (`createDatabaseIfNotExist=true`). To create it yourself as in the SkillHub practical, run this in MySQL Workbench first:

```sql
CREATE DATABASE portfolio_users;
SHOW DATABASES;
```

Skipping MySQL: run the User Service with the `h2` profile. In IntelliJ, pick the run configuration called "user-service on H2, no MySQL (8082)". In a terminal, use `mvn spring-boot:run -Dspring-boot.run.profiles=h2`.

### 2. Start the four services

In IntelliJ, use File → Open and pick the `pom.xml` in this folder (not a service's own pom). Choose "Open as Project". IntelliJ imports all four services as Maven modules. Wait for Maven to finish downloading, then pick "All microservices" from the run configuration list at the top right and click Run. It starts all four services together, and each one gets its own tab in the Run window. If you're not using MySQL, pick "All microservices, User Service on H2" instead.

You can also open each service folder as a separate project, like the SkillHub practical does, and run each `...Application.java` class with the green Run button.

Or from PowerShell in this folder:

```powershell
.\start-all.ps1                          # User Service on MySQL
.\start-all.ps1 -MySqlPassword yourpass  # same, password passed in
.\start-all.ps1 -UserServiceOnH2         # no MySQL
```

This opens five windows, one per server, with the port in each window title. `start-all.bat` does the same from Command Prompt (`start-all.bat h2` for no MySQL).

Each service prints `Tomcat started on port 808x` when it's ready.

### 3. Start the frontend

If you used IntelliJ for the services:

```powershell
cd frontend
npm install     # first time only
npm run dev
```

Open http://localhost:5173. Every page is locked until you sign in, so the login screen comes up first. Use `anirudh@example.com` / `Portfolio@2026`, or create an account.

### Accounts and roles

| Account | Password | Role | What it sees |
|---|---|---|---|
| `anirudh@example.com` | `Portfolio@2026` | USER | G. Anirudh's portfolio on the home page. No System page, no Delete buttons. |
| `admin@portline.dev` | `Admin@2026` | ADMIN | An overview of the website on the home page, the System page, and Delete on the Students page. |

user-service creates the admin account on start-up and returns `role` with every user. New sign-ups are always `USER`. The role checks happen in the React app; the services themselves still only check the API key.

## Demo walkthrough

1. Login screen. It opens first, because every other page needs a signed-in user. The left side shows the four servers live. Click "Fill in Anirudh" (or "Fill in Admin") and sign in: a dot travels the yellow Accounts line to port 8082, then the stations light up and the portfolio opens. A wrong password flashes that station red.
2. Portfolio page. Signed in as Anirudh, it shows his profile, skills, featured projects and education. Signed in as admin, it describes the website instead: what each page does and how the site is built. The map at the top shows the four services as coloured lines with their ports. Each station shows whether that server is online and how fast it answered its health check. Click a station to open the page it serves.
3. Stop one service (for example, stop project-service in IntelliJ). Within 10 seconds its line turns grey and dashed. The profile still loads from 8081, and the featured projects section says the Project Service is offline. That's the point of microservices: one server going down doesn't take the others with it.
4. Requests panel (button at the bottom right). It lists every call the page made: method, path, status code, time, and the `X-Served-By` header that names the server that answered, for example `student-service:8081`.
5. System page (admin only). It shows all five servers with their databases and row counts. The "Send without a key" button gets a 401 from the interceptor. "Try an internal-only endpoint" gets a 403, because bulk-deleting projects needs the internal key.
6. Sign out and back in. Five wrong passwords in a row lock the account for five minutes. Attempts appear on the System page.
7. Sign in as admin. The System link appears in the menu and each row on the Students page gets a Delete button. Signed in as Anirudh, both are hidden.
7. Projects page (signed in). Try to feature a Planned project and the Project Service refuses (rule BR4). Add projects until there are five and the sixth is refused (rule BR3).
8. H2 console for any H2 service, for example http://localhost:8081/h2-console with JDBC URL `jdbc:h2:mem:studentdb`, user `sa`, no password. Run `SELECT * FROM STUDENTS;`. For the users, open MySQL Workbench and run `SELECT * FROM portfolio_users.app_users;` to see the BCrypt hashes.

## API keys

Every request to `/api/**` must send a key in the `X-API-KEY` header. `ApiKeyInterceptor` checks the key before any controller runs and answers `401 Unauthorized` if it's missing or wrong. `GET /api/health` is the only open endpoint, so the frontend can show which servers are up.

Each service accepts two keys, set in its `application.properties`:

```properties
portfolio.security.api-keys.web-frontend=${WEB_API_KEY:spp_web_8f3c91d2a7b64e05}
portfolio.security.api-keys.internal-services=${INTERNAL_API_KEY:spp_int_41d7e9a0c3b25f68}
```

| Key name | Who sends it | Where it's set |
|---|---|---|
| `web-frontend` | The React app | `frontend/.env` as `VITE_API_KEY` |
| `internal-services` | Student Service when it calls Project Service | `services.project.api-key` in student-service |

The interceptor records which client sent the request. `DELETE /api/projects?studentId=` uses that to accept only the internal key, so the browser can't wipe a student's projects in one call.

To change a key, set the `WEB_API_KEY` or `INTERNAL_API_KEY` environment variable before starting the services, and update `frontend/.env` to match.

A key that ships inside a React app can be read by anyone who opens the browser's developer tools. It identifies the app and blocks casual calls, but it is not a secret from the user. The internal key never leaves the backend.

Each controller has `@CrossOrigin(origins = "http://localhost:5173")` as in the SkillHub practical. `WebConfig` repeats the rule globally, because the interceptor sends its 401 before any controller is reached. Without it the browser would hide that 401 behind a generic "Failed to fetch".

## Endpoints

### student-service, port 8081

| Method | Path | Does |
|---|---|---|
| GET | `/api/students` | All students. Filter with `?department=` or `?email=` |
| GET | `/api/students/{id}` | One student |
| POST | `/api/students` | Create |
| PUT | `/api/students/{id}` | Update |
| DELETE | `/api/students/{id}` | Delete, then asks project-service to delete their projects |
| GET | `/api/students/{id}/portfolio` | Profile plus project figures from project-service |

### user-service, port 8082

| Method | Path | Does |
|---|---|---|
| GET | `/api/users` | All users, never with passwords |
| GET | `/api/users/{id}` | One user |
| POST | `/api/users` | Register (409 if the email exists) |
| POST | `/api/users/login` | Check email and password (401 wrong, 423 locked) |
| GET | `/api/users/login-attempts` | Last 10 sign-in attempts |

### project-service, port 8083

| Method | Path | Does |
|---|---|---|
| GET | `/api/projects` | All projects. Filter with `?studentId=` and `?status=` |
| GET | `/api/projects/{id}` | One project |
| POST | `/api/projects` | Add (body includes `studentId`) |
| PUT | `/api/projects/{id}/status?value=COMPLETED` | Change status |
| PUT | `/api/projects/{id}/feature?value=true` | Feature or unfeature |
| DELETE | `/api/projects/{id}` | Delete one |
| DELETE | `/api/projects?studentId=1` | Delete all of a student's projects (internal key only) |

### message-service, port 8084

| Method | Path | Does |
|---|---|---|
| POST | `/api/messages` | Send a contact message |
| GET | `/api/messages?studentId=1` | A student's inbox, newest first |
| GET | `/api/messages/stats?studentId=1` | Total and unread counts |
| PUT | `/api/messages/{id}/read?value=true` | Mark read or unread |
| DELETE | `/api/messages/{id}` | Delete |

Every service also has `GET /api/health` (no key needed).

## Business rules

| Rule | Service | What it does |
|---|---|---|
| BR1 | student | Student emails are unique |
| BR2 | student | CGPA is 0 to 10, year of study is 1 to 4 |
| BR3 | project | At most 5 projects per student, no repeated titles |
| BR4 | project | Only completed projects can be featured; leaving Completed removes the feature |
| BR5 | student | Standing from CGPA: 8.5+ Distinction, 6.5+ First class, 5.0+ Second class |
| BR6 | student | Profile completeness: bio, 3+ skills, a project, a completed project, 25% each |
| BR7 | message | One email can send at most 3 messages in 10 minutes |
| Lockout | user | 5 wrong passwords in a row lock the account for 5 minutes |

## Tests

Each service has a MockMvc test class covering the API key check and its business rules. Run them from IntelliJ (right-click `src/test/java` → Run 'All Tests') or with Maven:

```powershell
mvn test        # from this folder: all four services
```

The User Service tests use the `h2` profile, so they don't need MySQL. The Student Service tests replace the Project Service client with a mock, so they don't need port 8083.

With all services running, `api-tests\test-apis.ps1` calls every service from PowerShell, in the same `Invoke-RestMethod` style as the SkillHub practical. Each service folder also has its own `.http` file (`student-test.http` and so on), like `course-test.http` in the practical. `api-tests/requests.http` has all of them in one file.

## Folder layout

```
student-portfolio-microservices/
├── pom.xml                 opens all four services in IntelliJ at once
├── start-all.ps1 / .bat    starts five servers in five windows
├── .run/                   IntelliJ run configurations
├── api-tests/              PowerShell script and .http requests
├── student-service/        port 8081
├── user-service/           port 8082
├── project-service/        port 8083
├── message-service/        port 8084
└── frontend/               React + Vite, port 5173
```

Inside each service:

```
src/main/java/com/portfolio/<name>service/
├── <Name>ServiceApplication.java   main class + CommandLineRunner sample data
├── controller/   REST endpoints + HealthController
├── service/      business rules
├── repository/   Spring Data JPA interfaces
├── model/        JPA entities
├── dto/          request and response records (where needed)
├── client/       HTTP client for other services (student-service only)
├── config/       ApiKeyInterceptor, WebConfig (CORS), ServedByFilter
└── exception/    ApiException, GlobalExceptionHandler
```

## If something goes wrong

- "Port 8081 was already in use": Another copy of that service is still running. Stop it in IntelliJ's Run window, or close the old PowerShell window.
- User Service says "Access denied for user 'root'": The MySQL password in `application.properties` is wrong. Fix it, or run that service with the `h2` profile.
- A page says a service "isn't answering": That server isn't running or is still starting. Check its window or IntelliJ tab for errors.
- Every call fails with 401: The key in `frontend/.env` doesn't match the services. Restart `npm run dev` after editing `.env`, because Vite only reads it at startup.
- IntelliJ says the HTTP client needs a licence: use `api-tests\test-apis.ps1` instead, as the practical suggests.
- Data disappeared after a restart: The three H2 databases live in memory and reset on restart, and the sample data loads again. MySQL keeps users between restarts.
