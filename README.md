# CampusConnect — Smart Campus Management Portal
A Java Spring Boot starter web application for students and campus administrators. Uses Spring MVC, Thymeleaf, Spring Security, JPA and a local H2 database by default, with an optional MySQL profile.

## Live Demo

[Launch CampusConnect](https://campusconnect-smart-campus.onrender.com)

Visitors can register a student account to explore all four campus service modules.

Hosted on Render using Docker. This demo may take longer to load after inactivity, and demo data may reset after a restart. Please use fictional information.
## Start on Windows (Java 21)
Extract the ZIP, open the inner CampusConnect folder in VS Code (the folder containing pom.xml and mvnw.cmd), then open its terminal:
```powershell
$env:CAMPUS_ADMIN_PASSWORD="ChooseYourOwnStrongPassword"
.\mvnw.cmd spring-boot:run
```
The first run downloads Maven and dependencies. Open http://localhost:8080. Register a student account to try the student dashboard. Sign in as admin with the password you set to manage all four modules. Admin is created only on first startup with a supplied password. No default admin password is embedded. For local data reset, stop the app and remove campus-data only if you no longer need its records.
Run tests: `.\mvnw.cmd test`.

## Features
- Students report lost/found items and submit claims; admins review claims and change status.
- Students report campus issues and view their own records; admins see all complaints and can change status.
- Admins publish events and notices; students browse events and register, or read notices.
- Search by title, location and description; persistent records and BCrypt password hashing.
- Session authentication, CSRF-protected POST forms and server-side role checks.

## MySQL mode (optional)
Create an empty MySQL database named campusconnect and a dedicated user with access to it. Set CAMPUS_DB_URL, CAMPUS_DB_USER, CAMPUS_DB_PASSWORD, and SPRING_PROFILES_ACTIVE=mysql in the terminal before starting. Example URL: jdbc:mysql://localhost:3306/campusconnect. Do not commit credentials. The H2 local mode needs no external database installation.

## Current scope
Starter portfolio version. It does not yet upload photos, validate campus identity, send notifications, verify ownership, or deploy publicly. Lost-and-found claims require human review. The event date is entered as text in the venue/date field; advanced scheduling is future work. For public deployment add production database migrations, account verification, rate limiting, logging and stronger concurrency controls. Use sample data only.
