# Feed Normalization Service

A Spring Boot microservice that normalizes betting feed data from different providers into a standardized internal format.

## Overview

This service acts as a standardization layer in the feed processing pipeline, transforming incoming feed data from Provider Alpha and Provider Beta into a consistent internal format that can be used throughout the betting platform.

## Features

- **Provider Alpha Integration**: Handles messages from Provider Alpha with endpoint `/provider-alpha/feed`
- **Provider Beta Integration**: Handles messages from Provider Beta with endpoint `/provider-beta/feed`
- **Message Type Support**: Processes both `ODDS_CHANGE` and `BET_SETTLEMENT` messages
- **Standardized Output**: Converts provider-specific formats into unified internal messages
- **Message Queue Integration**: Sends normalized messages to a message queue (mocked for this implementation)
- **Comprehensive Testing**: Unit tests and integration tests with high coverage
- **Docker Support**: Fully containerized with Docker and Docker Compose

## Technologies Used

- **Java 17**
- **Spring Boot 3.5.5**
- **Lombok** for reducing boilerplate code
- **Jackson** for JSON serialization/deserialization
- **JUnit 5** for testing
- **Mockito** for mocking in tests
- **Maven** for dependency management
- **Docker** for containerization

## Architecture

### Standardized Message Format

The service defines two standardized message types:

#### StandardizedOddsChange
```json
{
  "messageType": "ODDS_CHANGE",
  "eventId": "ev123",
  "homeWinOdds": 2.0,
  "drawOdds": 3.1,
  "awayWinOdds": 3.8
}
```

#### StandardizedBetSettlement
```json
{
  "messageType": "BET_SETTLEMENT",
  "eventId": "ev123",
  "outcome": "HOME_WIN"
}
```

### Provider Message Formats

#### Provider Alpha

**Odds Update:**
```json
{
  "msg_type": "odds_update",
  "event_id": "ev123",
  "values": {
    "1": 2.0,
    "X": 3.1,
    "2": 3.8
  }
}
```

**Settlement:**
```json
{
  "msg_type": "settlement",
  "event_id": "ev123",
  "outcome": "1"
}
```

#### Provider Beta

**Odds Update:**
```json
{
  "type": "ODDS",
  "event_id": "ev456",
  "odds": {
    "home": 1.95,
    "draw": 3.2,
    "away": 4.0
  }
}
```

**Settlement:**
```json
{
  "type": "SETTLEMENT",
  "event_id": "ev456",
  "result": "away"
}
```

## Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Docker and Docker Compose (optional)

### Building the Application

1. **Clone the repository:**
```bash
git clone <repository-url>
cd feed-normalization-service
```

2. **Build the project:**
```bash
./mvnw clean package
```


### Running the Application

#### Option 1: Using Maven
```bash
./mvnw spring-boot:run
```

#### Option 2: Using JAR
```bash
java -jar target/feed-normalization-service-1.0.0.jar
```

#### Option 3: Using Docker Compose
```bash
docker-compose up
```

The service will start on port `8080`.

### Running Tests

#### Unit Tests Only
```bash
./mvnw test
```

#### All Tests (Unit + Integration)
```bash
./mvnw verify
```

## API Endpoints

### Provider Alpha Feed
- **Endpoint:** `POST /provider-alpha/feed`
- **Content-Type:** `application/json`
- **Description:** Accepts messages from Provider Alpha

### Provider Beta Feed
- **Endpoint:** `POST /provider-beta/feed`
- **Content-Type:** `application/json`
- **Description:** Accepts messages from Provider Beta

## Testing the Service

### Example Requests

#### Provider Alpha - Odds Update
```bash
curl -X POST http://localhost:8080/provider-alpha/feed \
  -H "Content-Type: application/json" \
  -d '{
    "msg_type": "odds_update",
    "event_id": "ev123",
    "values": {
      "1": 2.0,
      "X": 3.1,
      "2": 3.8
    }
  }'
```

#### Provider Alpha - Settlement
```bash
curl -X POST http://localhost:8080/provider-alpha/feed \
  -H "Content-Type: application/json" \
  -d '{
    "msg_type": "settlement",
    "event_id": "ev123",
    "outcome": "1"
  }'
```

#### Provider Beta - Odds Update
```bash
curl -X POST http://localhost:8080/provider-beta/feed \
  -H "Content-Type: application/json" \
  -d '{
    "type": "ODDS",
    "event_id": "ev456",
    "odds": {
      "home": 1.95,
      "draw": 3.2,
      "away": 4.0
    }
  }'
```

#### Provider Beta - Settlement
```bash
curl -X POST http://localhost:8080/provider-beta/feed \
  -H "Content-Type: application/json" \
  -d '{
    "type": "SETTLEMENT",
    "event_id": "ev456",
    "result": "away"
  }'
```



## Configuration

The application can be configured through `application.yml`:

```yaml
server:
  port: 8080

logging:
  level:
    com.betting.platform: DEBUG
    org.springframework.web: DEBUG
  pattern:
    console: '%d{yyyy-MM-dd HH:mm:ss} - %msg%n'

spring:
  application:
    name: feed-normalization-service
```

## Error Handling

The service includes comprehensive error handling:

- **400 Bad Request**: For invalid message formats or unknown message types
- **500 Internal Server Error**: For unexpected server errors
- All errors are logged with appropriate detail levels

## Monitoring and Logging

- All incoming messages are logged at DEBUG level
- Successful message processing is logged at INFO level
- Errors are logged at ERROR level with full stack traces
- Message queue operations are logged for traceability

## License

This project is licensed under the MIT License.