# Overview

## What This Project Demonstrates

- **Async event flow**: REST API accepts game events and publishes them to **Amazon SQS** (fire-and-forget).
- **Message consumer**: A worker listens to the SQS queue, processes each `GameEvent`, and archives it as JSON in **Amazon S3**.
- **Dead Letter Queue (DLQ)**: Messages that fail processing (e.g. after retries) are moved to a DLQ; a separate listener logs failed events.
- **LocalStack**: All AWS calls go to LocalStack at `http://localhost:4566`, so you can develop and test without real AWS credentials.

## Tech Stack

- **Java 17** · **Spring Boot 3.4** · **Spring Cloud AWS 3.2** (S3, SQS) · **Lombok**

## Flow Overview

1. **POST** `/api/events` with a JSON `GameEvent` → message is sent to SQS.
2. **GameEventWorker** receives the message, optionally simulates failure for `playerId = "fail_me"`, and stores the event in S3.
3. Messages that fail repeatedly are moved to the DLQ and handled by **DeadLetterQueueListener**.
