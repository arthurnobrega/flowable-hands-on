# Flowable Hands-on

This project was created for an internal presentation about **Flowable** at [Novatics](https://novatics.com.br). The goal is to share knowledge about Flowable BPMN engine with people from different teams within Novatics, demonstrating practical examples of how to implement business process automation using Flowable.

This initiative is part of **Novatics DevTalks**, a cultural program at Novatics that promotes knowledge sharing among teams working with different customers. Through these technical presentations, we aim to spread valuable insights, best practices, and hands-on experiences across our organization, fostering collaboration and continuous learning.

## About

This is a hands-on demonstration project that showcases how to integrate Flowable BPMN engine with Spring Boot to create and manage business processes. The project includes a complete example of a contributor review process with QA approval workflows.

## Purpose

This project serves as educational material for Novatics internal teams to:
- Understand Flowable BPMN engine capabilities
- Learn how to integrate Flowable with Spring Boot applications
- See practical examples of process definition, task management, and process instance tracking
- Explore how to handle different process states (RUNNING, FINISHED)

## Technology Stack

- **Java 25** with Spring Boot 4.0.0
- **Flowable 7.2.0** - BPMN engine
- **PostgreSQL 16** - Database
- **Docker Compose** - For local development infrastructure

## Prerequisites

- Java 25 JDK
- Docker and Docker Compose
- Gradle (or use the included Gradle wrapper)

## Getting Started

### 1. Start Infrastructure Services

The project uses Docker Compose to run PostgreSQL and MailDev (for email testing):

```bash
docker-compose up -d
```

This will start:
- PostgreSQL database on port `5432`
- MailDev (email testing tool) on ports `1025` (SMTP) and `1080` (Web UI)

### 2. Run the Application

Using Gradle wrapper:

```bash
./gradlew bootRun
```

Or using your IDE, run the `HandsonApplication` class.

The application will start on the default Spring Boot port `8080`.

### 3. Access the Application

- **API**: `http://localhost:8080/v1/handson`
- **MailDev Web UI**: `http://localhost:1080` (to view emails sent by Flowable)

## Project Structure

```
src/main/java/br/com/novatics/flowable/handson/
├── controller/          # REST API endpoints
├── service/            # Business logic and Flowable integration
├── dto/                # Data Transfer Objects
└── HandsonApplication.java

src/main/resources/
├── processes/          # BPMN process definitions
└── application.properties

docs/
├── http/              # HTTP request examples
└── sql/               # SQL query examples
```

## API Endpoints

The project provides REST endpoints to interact with Flowable processes:

- `POST /v1/handson/processes` - Start a new process instance
- `GET /v1/handson/processes` - List all process instances
- `POST /v1/handson/processes/{id}/answer` - Complete contributor annotation task
- `POST /v1/handson/processes/{id}/review` - Complete QA review task

See the `docs/http/` directory for detailed request examples.

## Process Flow

The project demonstrates a **Contributor Review Process** that includes:

1. Process initiation with optional QA review requirement
2. Contributor annotation task
3. Conditional QA review (if required)
4. Email notifications
5. Process completion

The process automatically determines whether a QA review is needed based on the initial request parameters.

## Features Demonstrated

- ✅ BPMN process definition and deployment
- ✅ Process instance creation and management
- ✅ User task assignment and completion
- ✅ Process variables management
- ✅ Conditional gateway routing
- ✅ Email service integration
- ✅ Process instance status tracking (RUNNING/FINISHED)
- ✅ History service integration for finished processes

## Learning Resources

- **[Flowable Hands-on Presentation (Portuguese)](https://gamma.app/docs/Flowable-Hands-on-fgduhl899d286y2)** - Complete presentation about Flowable in Brazilian Portuguese

For more information about Flowable, visit:
- [Flowable Documentation](https://www.flowable.com/open-source/docs/)
- [Flowable BPMN User Guide](https://www.flowable.com/open-source/docs/bpmn/ch02-GettingStarted)

## Notes

This is a demonstration project created for educational purposes. It's designed to be simple and easy to understand, making it ideal for learning Flowable concepts and sharing knowledge within Novatics teams.

---

**Created for Novatics Internal Presentation**  
[Novatics](https://novatics.com.br) - Sharing knowledge across teams

