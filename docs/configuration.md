# Configuration & Project Structure

## Configuration

Key settings in `src/main/resources/application.properties`:

| Property | Description |
|----------|-------------|
| `spring.cloud.aws.endpoint` | LocalStack URL (`http://localhost:4566`) |
| `app.queue-name` | Main SQS queue name (`game-event-queue`) |
| `app.dlq-name` | Dead letter queue name (`game-event-dlq`) |

For real AWS, remove or override the endpoint and use real credentials (e.g. via environment or IAM).

---

## Project Structure

| Path | Description |
|------|-------------|
| `GameApplication.java` | Spring Boot entry point |
| `controller/GameEventController.java` | REST API that publishes events to SQS |
| `model/GameEvent.java` | DTO (playerId, eventType, score) |
| `config/GameEventWorker.java` | SQS listener; processes events and stores in S3 |
| `config/DeadLetterQueueListener.java` | Listens to the DLQ |
| `config/AwsTestConfig.java` | Creates the S3 bucket on startup |
