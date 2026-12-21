# GradeTrack

GradeTrack is a complete beginner-friendly student grade management system built with HTML, CSS, JavaScript, Core Java, Java Servlets, CSV file storage, and Maven.

## Features

- Dashboard statistics calculated from saved records
- Add, search, filter, sort, view, and delete students
- Automatic total, percentage, grade, and pass/fail calculation
- Persistent CSV storage
- Responsive desktop, tablet, and mobile UI
- Print-friendly result details
- JUnit 5 automated tests

## Technology

- Java 17/21
- Jakarta Servlet API 6
- Apache Tomcat 10.1
- Maven WAR packaging
- Gson
- HTML5, CSS3, Vanilla JavaScript

## OOP Concepts

- **Encapsulation:** `Student` keeps fields private with constructors, getters, setters, and validation.
- **Inheritance:** `Student` extends `Person`, which contains the student name.
- **Abstraction:** `ResultCalculator` defines the calculation contract.
- **Polymorphism:** `GradeCalculator` implements `ResultCalculator`; `Person.getSummary()` is overridden by `Student`.

## Project Structure

The project follows a standard Maven WAR layout under `src/main/java`, `src/main/webapp`, and `src/test/java`. Java servlet, service, repository, model, and exception classes are separated for readability.

## Requirements

- JDK 17 or newer
- Apache Maven 3.9+
- Apache Tomcat 10.1+

## Build and Test

```powershell
cd C:\Users\Admin\Desktop\Projects\GradeTrack
mvn clean test
mvn clean package
```

The deployable WAR is generated at `target\GradeTrack.war`.

## Run in VS Code

1. Open the `GradeTrack` folder in VS Code.
2. Install the Java and Maven for Java extensions.
3. Build with `mvn clean package`.
4. Copy `target\GradeTrack.war` into the Tomcat `webapps` directory.
5. Start Tomcat with `bin\startup.bat`.
6. Open `http://localhost:8080/GradeTrack/`.

### Run from the VS Code integrated terminal

The older **Tomcat for Java** VS Code extension is deprecated. Its recommended replacement, **Community Server Connectors**, lists Tomcat support through 9.0, so use the steps below for this project's Tomcat 10.1 target:

1. Install Apache Tomcat 10.1 and note its installation directory.
2. In VS Code, open **Terminal > New Terminal** and run these commands (replace the Tomcat path with your installation path):

```powershell
Set-Location 'C:\Users\Admin\Desktop\Projects\GradeTrack'
$env:CATALINA_HOME = 'C:\apache-tomcat-10.1'
$env:GRADETRACK_DATA_DIR = "$env:USERPROFILE\GradeTrack\data"
mvn clean package
Copy-Item .\target\GradeTrack.war "$env:CATALINA_HOME\webapps\GradeTrack.war" -Force
& "$env:CATALINA_HOME\bin\catalina.bat" run
```

3. Keep the terminal running and open `http://localhost:8080/GradeTrack/` in your browser. Stop Tomcat with **Ctrl+C** in that terminal.

Setting `GRADETRACK_DATA_DIR` before starting Tomcat keeps CSV records in a persistent folder outside both the project and deployed WAR. If using the normal startup script instead, set the environment variable in the same terminal before running `startup.bat`.

## Storage Configuration

By default, records are written under the JVM temporary directory:
`GradeTrack/data/students.csv`.

Set a permanent location with:

```powershell
$env:GRADETRACK_DATA_DIR="C:\GradeTrack\data"
```

Or use the JVM system property `-Dgradetrack.data.dir=C:\GradeTrack\data`.

The CSV file is created automatically. Data is never stored inside the deployed WAR.

## API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/students` | List all students |
| POST | `/api/students` | Add a student |
| GET | `/api/students/{rollNumber}` | Get one student |
| DELETE | `/api/students/{rollNumber}` | Delete one student |
| GET | `/api/statistics` | Get dashboard statistics |

## Grade Rules

Maximum total: 500 marks. Percentage: total / 5.

- A: 90% to 100%
- B: 75% to below 90%
- C: 60% to below 75%
- D: 40% to below 60%
- F: below 40%

A student fails if any subject mark is below 40. Failed students receive grade F.

## Limitations

- CSV storage is suitable for a college project and does not replace a relational database.
- The application has no authentication or role management.
- The UI uses fixed application subject names.

## Future Enhancements

- User authentication
- Export to PDF
- Email result notifications
- Academic year and class management
- Database adapter with the same repository interface
