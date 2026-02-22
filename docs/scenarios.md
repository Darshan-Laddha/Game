# Scenario Examples

Two scenarios to verify the application behaves as expected: one **positive** (happy path) and one **negative** (failure and DLQ handling).

---

## Positive scenario — Event processed and stored in S3

**Goal:** A normal game event is accepted, queued, processed by the worker, and archived in S3.

**Steps:**

1. Ensure the app is running and LocalStack is up (see [Getting started](getting-started.md)).
2. Send a valid game event:

```bash
curl -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -d "{\"playerId\":\"player-1\",\"eventType\":\"LEVEL_UP\",\"score\":100}"
```

**Expected:**

- **API response:** `Successfully queued event for: player-1`
- **Application console:** Lines similar to:
  - `SQS Message Received: Processing player player-1`
  - `Archived to S3 as: event-player-1-<timestamp>.json`
- **S3 (LocalStack):** A new object in bucket `game-bucket` with the event as JSON.

This confirms the full flow works: REST → SQS → worker → S3.

---

## Negative scenario — Failure and Dead Letter Queue

**Goal:** A message that triggers a failure is retried and then handled by the DLQ listener.

**Steps:**

1. Ensure the app is running and LocalStack is up.
2. Send an event with `playerId` set to `fail_me` (the worker throws for this value):

```bash
curl -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -d "{\"playerId\":\"fail_me\",\"eventType\":\"PURCHASE\",\"score\":0}"
```

**Expected:**

- **API response:** `Successfully queued event for: fail_me` (the message is still accepted and queued).
- **Application console:** 
  - Worker logs a failure, e.g. `Simulating a temporary failure for: fail_me` and the exception.
  - After retries (e.g. 3), the message is moved to the DLQ.
  - **DLQ listener** logs something like:
    - `ALERT: Message moved to DLQ after 3 retries!`
    - `Failed Player ID: fail_me`

This confirms that failed messages are not lost and are correctly handled by the Dead Letter Queue.
