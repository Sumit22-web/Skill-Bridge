# SkillBridge — Java Swing Desktop Application

This is a desktop conversion of the uploaded SkillBridge React + Core-Java project. The original ZIP describes a student skill-exchange portal: students publish skills they can teach, list skills they want to learn, discover peers, and request exchanges. The React frontend used mock data; its Java backend was a separate HTTP API. This version is a native Java Swing application and talks directly to MySQL through JDBC (no browser, Node.js, React, or backend server required).

## Included desktop modules
- Login and account registration
- Dashboard summary
- Browse/search skills and request an exchange
- Add and remove your own skills
- Incoming/sent exchange requests and status updates
- Student directory
- Profile view/edit
- Notifications
- Admin-style user overview (visible to users whose role is `ADMIN`)

The original web app also had chat, friends, ratings, badges, leaderboard, and smart-match screens. This first desktop conversion focuses on the complete core workflow; those advanced screens can be added as separate modules without changing the database architecture.

## Requirements
- JDK 17+
- Maven 3.9+
- MySQL Server 8+

## 1. Create database
Run the following in MySQL Workbench or the MySQL terminal:
```sql
CREATE DATABASE skillbridge;
```
The application creates its tables automatically on first launch.

## 2. Configure database
Edit `src/main/resources/db.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/skillbridge?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=YOUR_MYSQL_PASSWORD
```

## 3. Run in VS Code / terminal
Open the `SkillBridge-Swing` folder (the folder containing `pom.xml`) in VS Code.
```bash
mvn clean compile
mvn exec:java
```
On Windows you can simply double-click `run.bat` after configuring MySQL. The first run creates tables and opens the login window.

## Demo access
Register a new account from the login screen. The first account is a normal student. To grant admin access, run:
```sql
UPDATE users SET role='ADMIN' WHERE email='your-email@example.com';
```

## Project structure
```
src/main/java/com/skillbridge/
  App.java                 application entry point
  db/Database.java         JDBC connection + automatic schema setup
  model/                   small model records
  service/AuthService.java login and registration
  service/SkillService.java skills, exchange requests, dashboard queries
  ui/Theme.java            shared colors and Swing styling
  ui/LoginFrame.java       login / registration UI
  ui/MainFrame.java        main desktop shell and navigation
  ui/Pages.java            dashboard, skills, exchanges, students, profile, notifications
src/main/resources/db.properties
```

## Important
- This is a local desktop application. MySQL must be running before launch.
- Passwords are stored as salted PBKDF2 hashes, not plain text.
- Use a dedicated database account and do not commit your real database password to a public repository.

## Open in Apache NetBeans
This is a standard Maven project. In NetBeans choose **File → Open Project** and select the folder containing `pom.xml`. Wait for Maven dependencies to resolve, configure `src/main/resources/db.properties`, then right-click the project and choose **Run**. The main class is `com.skillbridge.App`.

The standalone MySQL script is in `database/skillbridge.sql`.
