# Getting Started

## Prerequisites

- **Java 17**
- **Maven 3.6+** (or use the included wrapper `mvnw` / `mvnw.cmd`)
- **Docker** (for running LocalStack)

---

## Step 1 — Start LocalStack

Run LocalStack with the default services (includes S3 and SQS):

```bash
docker run --rm -d -p 4566:4566 --name localstack localstack/localstack
```

Ensure LocalStack is up (e.g. health at `http://localhost:4566/_localstack/health` or wait a few seconds).

---

## Step 2 — Create SQS Queues

The app expects these queues to exist in LocalStack:

- **Main queue**: `game-event-queue`
- **Dead letter queue**: `game-event-dlq`

Using the AWS CLI pointed at LocalStack:

**Linux / macOS:**

```bash
# Configure CLI for LocalStack (one-time)
export AWS_ACCESS_KEY_ID=test
export AWS_SECRET_ACCESS_KEY=test
export AWS_DEFAULT_REGION=us-east-1

# Create the DLQ and the queue
docker exec -it localstack awslocal sqs create-queue --queue-name game-event-dlq
docker exec -it localstack awslocal sqs create-queue --queue-name game-event-queue
```

**Windows (PowerShell):**

```powershell
$env:AWS_ACCESS_KEY_ID="test"; $env:AWS_SECRET_ACCESS_KEY="test"; $env:AWS_DEFAULT_REGION="us-east-1"
docker exec -it localstack awslocal sqs create-queue --queue-name game-event-dlq
docker exec -it localstack awslocal sqs create-queue --queue-name game-event-queue
```
## Link the DLQ with the main queue
Create a file sqs_attributes.json
```bash
{
  "RedrivePolicy": "{\"deadLetterTargetArn\":\"arn:aws:sqs:us-east-1:000000000000:game-event-dlq\",\"maxReceiveCount\":\"3\"}",
  "VisibilityTimeout": "30"
}
```
Run command
```bash
 cat sqs_attributes.json | docker exec -i localstack awslocal sqs set-queue-attributes --queue-url http://localhost:4566/000000000000/game-event-queue --attributes file:///dev/stdin
```

The application creates the S3 bucket `game-bucket` on startup.

---

## Step 3 — Run the Application

From the project root:

**Using Maven wrapper (recommended):**

```bash
./mvnw spring-boot:run
```

On Windows:

```bash
mvnw.cmd spring-boot:run
```

**Using installed Maven:**

```bash
mvn spring-boot:run
```

The app starts on **port 8080** (default). You should see a log line like: `Success! Created bucket in LocalStack.`

---

## Step 4 — Send a Game Event

**Request:**

```bash
curl -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -d "{\"playerId\":\"player-1\",\"eventType\":\"LEVEL_UP\",\"score\":100}"
```

**Example response:** `Successfully queued event for: player-1`

The worker will process the message and store a JSON file in S3; check the application console for logs.

To see the **DLQ path**, send an event with `"playerId": "fail_me"`. The worker throws an exception; after retries, the message can be moved to the DLQ (if so configured in LocalStack), and the DLQ listener will log it.
