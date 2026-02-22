package com.example.demo.config;

import org.springframework.stereotype.Component;

import com.example.demo.model.GameEvent;

import io.awspring.cloud.sqs.annotation.SqsListener;

@Component
public class DeadLetterQueueListener {

    // This listener only picks up messages that failed 3 times in the main queue
    @SqsListener("${app.dlq-name}")
    public void listenToDlq(GameEvent event) {
        System.err.println("🚨 ALERT: Message moved to DLQ after 3 retries!");
        System.err.println("Failed Player ID: " + event.getPlayerId());
        
    }
}
