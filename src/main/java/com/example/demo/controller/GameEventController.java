package com.example.demo.controller;

import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.GameEvent;

@RestController
@RequestMapping("/api/events")
public class GameEventController {

    private final SqsTemplate sqsTemplate;

    @Value("${app.queue-name}")
    private String queueName;

    public GameEventController(SqsTemplate sqsTemplate) {
        this.sqsTemplate = sqsTemplate;
    }

    @PostMapping
    public String publishEvent(@RequestBody GameEvent event) {
        // Drop message in SQS and move on (Async Producer)
        sqsTemplate.send(queueName, event);
        return "Successfully queued event for: " + event.getPlayerId();
    }
}