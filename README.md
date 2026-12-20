# ZBank – Application Service

A Spring Boot microservice responsible for managing credit card applications in the ZBank application. It exposes REST APIs, persists application details in MySQL, and integrates with Apache Kafka to communicate with other microservices using an event-driven architecture.

## 🚀 Tech Stack

- **Language:** Java 17
- **Framework:** Spring Boot 4.2.0
- **Build Tool:** Maven
- **Database:** MySQL
- **ORM:** Spring Data JPA / Hibernate
- **Messaging:** Apache Kafka
- **Validation:** Jakarta Bean Validation
- **IDE:** IntelliJ IDEA

## 🏗️ Architecture

The Application Service is part of the ZBank microservices ecosystem.

```text
                  Client / Postman
                         |
                         v
                Application Service
                     (8080)
                         |
              +----------+----------+
              |                     |
              v                     v
        MySQL Database         Outbox Table
              |                     |
              |                     v
              |              Outbox Publisher
              |                     |
              |                     v
              |                Apache Kafka
              |                     |
              |              application-submitted
              |                     |
              |                     v
              |             Credit Score Service
              |
              v
       Application Records
```

### Event-driven communication

1. Client submits a credit card application through the REST API.
2. Application Service validates the request.
3. Application details are persisted in MySQL.
4. An outbox event is created and stored in the database.
5. The scheduled Outbox Publisher processes pending events.
6. The event is published to the Kafka `application-submitted` topic.
7. Credit Score Service consumes the event and performs credit score processing.

## ✨ Key Features

- REST API for credit card application submission.
- Request validation using Jakarta Bean Validation.
- MySQL persistence using Spring Data JPA.
- Kafka producer integration using `KafkaTemplate`.
- Transactional Outbox pattern for reliable event publishing.
- Scheduled processing of pending outbox events.
- JSON serialization of Kafka event payloads.

## 📂 Project Structure

```text
src/main/java/com/zbank/application/
│
├── controller/
│   └── ApplicationController.java
│
├── dto/
│   ├── request/
│   │   └── CustomerApplicationRequest.java
│   └── response/
│       └── CustomerApplicationResponse.java
│
├── entity/
│   ├── ApplicationStatus.java
│   └── CustomerApplication.java
│
├── event/
│   └── ApplicationSubmittedEvent.java
│
├── outbox/
│   ├── entity/
│   │   └── OutboxEvent.java
│   ├── publisher/
│   │   └── OutboxEventPublisher.java
│   └── repository/
│       └── OutboxEventRepository.java
│
├── producer/
│   └── ApplicationEventProducer.java
│
├── repository/
│   └── CustomerApplicationRepository.java
│
└── service/
    ├── ApplicationService.java
    └── ApplicationServiceImpl.java
```

## ⚙️ Prerequisites

Make sure the following are installed:

- JDK 17
- Apache Maven
- MySQL 8.x
- Apache Kafka
- IntelliJ IDEA or another Java IDE
- Postman (for API testing)

## 🛠️ Setup and Installation

### 1. Clone the repository

```bash
git clone https://github.com/sainathdodda23/zbank-application-service.git
```

Navigate to the project directory:

```bash
cd zbank-application-service
```

### 2. Configure MySQL

Create the database:

```sql
CREATE DATABASE zbank_credit_card_db;
```

Configure your database credentials using environment variables.

PowerShell:

```powershell
$env:DB_PASSWORD="your_mysql_password"
```

The application uses the following configuration:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/zbank_credit_card_db
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
```

### 3. Start Apache Kafka

Start your local Kafka KRaft broker and make sure it is available at:

```text
localhost:9092
```

Create the application topic:

```bash
kafka-topics.sh --create \
  --topic application-submitted \
  --partitions 3 \
  --replication-factor 1 \
  --bootstrap-server localhost:9092
```

For Windows, use `kafka-topics.bat` from the Kafka `bin/windows` directory.

### 4. Configure Kafka properties

The application uses:

```properties
spring.kafka.bootstrap-servers=localhost:9092

spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer

spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JacksonJsonSerializer

app.kafka.topics.application-submitted=application-submitted

outbox.publisher.fixed-delay=12000
```

### 5. Run the application

Using Maven:

```bash
mvn spring-boot:run
```

Or run `ApplicationServiceApplication.java` directly from IntelliJ IDEA.

The service runs on:

```text
http://localhost:8080
```

## 🔗 REST API

### Submit Credit Card Application

**Endpoint**

```http
POST /api/v1/applications
```

**Full URL**

```http
http://localhost:8080/api/v1/applications
```

**Request Body**

```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "annualSalary": 75000.00,
  "existingCreditCards": 1,
  "identityDocumentName": "PAN",
  "identityDocumentNumber": "ABCDE1234F",
  "employerName": "ABC Technologies"
}
```

**Successful Response**

HTTP Status:

```text
201 Created
```

The response contains the application ID, application status, and a success message.

## 📩 Kafka Event

### Topic: `application-submitted`

After an application is saved, an event is created for downstream processing.

**Sample Event Payload**

```json
{
  "eventId": 8,
  "applicationId": 11,
  "annualSalary": 75000.00,
  "existingCreditCards": 1
}
```

### Outbox Pattern

This service implements the Transactional Outbox pattern.

Instead of relying only on a direct Kafka publish during the application request, it stores an event record in the database. A scheduled publisher checks for pending events and publishes them to Kafka.

The configured publishing interval is 12 seconds.

This approach helps prevent application data and event publication from becoming inconsistent when Kafka is temporarily unavailable. Production deployments should additionally consider retry policies, idempotent processing, and concurrent publisher coordination.

## 🧪 Testing Kafka Events

Consume application events using:

```bash
kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 \
  --topic application-submitted \
  --from-beginning
```

For Windows:

```powershell
.\bin\windows\kafka-console-consumer.bat `
  --bootstrap-server localhost:9092 `
  --topic application-submitted `
  --from-beginning
```

## 🔮 Future Enhancements

- Integrate with Credit Score Service and Card Service.
- Implement end-to-end application status updates.
- Add retry and dead-letter topic handling.
- Improve idempotency and event failure handling.
- Add unit and integration test coverage.
- Add Docker and Docker Compose support.
- Add API documentation using OpenAPI/Swagger.
- Implement centralized logging and monitoring.

## 👨‍💻 Author

**Sainath Dodda**

Senior Java Backend Developer

[GitHub](https://github.com/sainathdodda23)

[LinkedIn](https://www.linkedin.com/in/sainath-dodda/)

---

⭐ If you find this project useful, feel free to explore the repository and share your feedback.
