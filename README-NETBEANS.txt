SKILLBRIDGE - NETBEANS EDITION

This is a Maven-based Java Swing desktop project. Apache NetBeans supports Maven projects directly; no Ant project conversion is needed.

REQUIREMENTS
- Apache NetBeans 19+ (or a recent version)
- JDK 17 or newer
- MySQL Server 8+

OPEN IN NETBEANS
1. Extract this ZIP file.
2. Open NetBeans.
3. Choose File > Open Project.
4. Select the extracted SkillBridge-NetBeans folder (the folder containing pom.xml).
5. Wait for Maven dependencies to download.

DATABASE SETUP
1. Start MySQL Server.
2. Open MySQL Workbench.
3. Open database/skillbridge.sql.
4. Execute the whole SQL script (lightning icon).
5. Open src/main/resources/db.properties.
6. Set db.user and db.password to your local MySQL credentials.
   Example:
   db.url=jdbc:mysql://localhost:3306/skillbridge?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   db.user=root
   db.password=your_mysql_password

RUN
- Right-click the project > Run.
- Or right-click pom.xml > Run Maven > Goals and enter: clean compile exec:java
- If NetBeans asks for the main class, use: com.skillbridge.App

FIRST LOGIN
Choose Create a student account on the login screen. The first account is not automatically an administrator.
To promote a registered account, run in MySQL:
UPDATE users SET role='ADMIN' WHERE email='your-email@example.com';

IMPORTANT
- Keep MySQL running while using the application.
- The database tables are also created automatically at application startup, but the supplied SQL file lets you create them manually first.
- Do not share your real database password or commit it to a public repository.
