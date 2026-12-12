# PlacementOS

PlacementOS is a Java web application for a campus placement workflow. The current milestone lets students register and log in, view active placement drives, check their eligibility, and apply to eligible drives.

## Objectives

- Provide students with a single place to discover placement drives and apply.
- Check drive criteria against a student's department, graduation year, CGPA, and active backlogs.
- Record applications and related audit and notification entries.

## Technology stack

- Java 21
- Java Servlets (Jakarta Servlet 6.0)
- JDBC and MySQL 8
- HTML5, CSS3, and vanilla JavaScript
- Apache Tomcat 10.1
- Maven
- JUnit 5

## Project structure

```text
PlacementOS/
├── database/
│   ├── sample_data.sql       # Demo company and placement drives
│   └── schema.sql            # Database and table definitions
├── src/
│   ├── main/
│   │   ├── java/com/placementos/
│   │   │   ├── dao/          # Database access
│   │   │   ├── exception/    # API exception type
│   │   │   ├── model/        # Student and placement-drive models
│   │   │   ├── service/      # Placement and eligibility logic
│   │   │   ├── servlet/      # HTTP API
│   │   │   └── util/         # JDBC transaction helper
│   │   └── webapp/
│   │       ├── index.html    # Browser UI and JavaScript client
│   │       └── WEB-INF/
│   │           └── web.xml   # Web application configuration
│   └── test/java/com/placementos/
│       └── EligibilityServiceTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Prerequisites

- JDK 21
- Maven 3.9 or later
- MySQL Server 8
- Apache Tomcat 10.1

Ensure `java`, `mvn`, and the MySQL command-line client are available in your terminal. Create or choose a MySQL account with permission to create and use the `placementos` database.

## Database setup

From the project root, run the schema script, then the optional demo data script:

```sh
mysql -u YOUR_MYSQL_USER -p < database/schema.sql
mysql -u YOUR_MYSQL_USER -p < database/sample_data.sql
```

The `-p` option prompts for the database password. Do not put a real password in these commands, source files, or committed configuration. The demo data creates a sample company and two active placement drives; it does not create a student account.

## Environment configuration

The application reads these environment variables when Tomcat starts:

- `DB_URL` — JDBC URL, for example `jdbc:mysql://localhost:3306/placementos`
- `DB_USER` — MySQL username
- `DB_PASSWORD` — MySQL password

Set them in Tomcat's local runtime environment before starting the server. On Windows, Tomcat can read environment variables from its `bin\setenv.bat`; on other systems, use the corresponding startup environment mechanism. Keep local configuration and credentials out of Git. This project ignores `setenv.bat` and `.env` files; use a local-only configuration and never commit real credentials.

## Build and test

Run the Maven test suite and package the web application:

```sh
mvn clean package
```

Maven creates `target/placementos.war`. Build output under `target/` is generated and should not be committed.

## Deploy to Tomcat

1. Configure `DB_URL`, `DB_USER`, and `DB_PASSWORD` in the environment used to start Tomcat.
2. Build the WAR with `mvn clean package`.
3. Copy `target/placementos.war` into Tomcat's `webapps` directory.
4. Start or restart Tomcat and wait for the application to deploy.
5. Open [http://localhost:8080/placementos/](http://localhost:8080/placementos/).

Register a student account to try the workflow. The demo drives include ECE, EEE, and CSE eligibility for one drive, and CSE and IT for the other; the graduation year, CGPA, backlogs, and deadlines also affect eligibility.

## Implemented and pending

**Implemented:** student registration and login, BCrypt password hashing, session-based authentication, CSRF token checks for state-changing API requests, active-drive listing, eligibility checks, student applications, and application audit and notification records.

**Pending:** recruiter and administrator workflows, student profile management, resume handling, search, interview scheduling and bookings, a notification screen, dashboards, charts, CSV export, Mockito-based tests, and MySQL integration tests.
