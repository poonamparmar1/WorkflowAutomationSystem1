# Workflow Automation System (n8n Lite)

A lightweight workflow automation system built with Spring Boot, featuring visual workflow editor, RAG capabilities, and conversation memory.

## Prerequisites

- **Java 17** or higher
- **Maven** (or use the included Maven wrapper)

## Quick Start

### Option 1: Using Maven Wrapper (Recommended)

**Windows:**
```bash
.\mvnw.cmd spring-boot:run
```

**Linux/Mac:**
```bash
./mvnw spring-boot:run
```

### Option 2: Using Maven (if installed)

```bash
mvn spring-boot:run
```

### Option 3: Build and Run JAR

```bash
# Build the project
mvn clean package

# Run the JAR
java -jar target/WorkflowAutomationSystem-0.0.1-SNAPSHOT.jar
```

## Access the Application

Once the application starts, open your browser and navigate to:

- **Main Application**: http://localhost:8080
- **H2 Database Console**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:workflow_db`
  - Username: (leave empty)
  - Password: (leave empty)

## Features

- 🎨 Visual drag-and-drop workflow editor
- 🔄 Workflow execution engine
- 📊 Execution history and tracking
- 🧠 RAG (Retrieval-Augmented Generation)
- 💬 Conversation memory
- 📝 Knowledge base management

## Database

The application uses **H2 in-memory database** by default (no setup required).

To switch to MySQL, uncomment the MySQL configuration in `src/main/resources/application.properties` and comment out the H2 configuration.

## Project Structure

```
src/
├── main/
│   ├── java/com/example/workflow/
│   │   ├── controller/     # REST controllers
│   │   ├── service/        # Business logic
│   │   ├── entity/         # Database entities
│   │   ├── repository/     # Data access layer
│   │   └── dto/            # Data transfer objects
│   └── resources/
│       ├── templates/       # Thymeleaf HTML templates
│       ├── static/         # CSS and JavaScript files
│       └── application.properties
```

## Troubleshooting

- **Port 8080 already in use**: Change `server.port` in `application.properties`
- **Java version error**: Ensure Java 17+ is installed (`java -version`)
- **Maven wrapper not executable**: Use `mvnw.cmd` on Windows or `chmod +x mvnw` on Linux/Mac

