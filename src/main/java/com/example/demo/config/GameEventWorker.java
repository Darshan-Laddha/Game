package com.example.demo.config;

import io.awspring.cloud.s3.S3Template;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.springframework.stereotype.Component;

import com.example.demo.model.GameEvent;

@Component
public class GameEventWorker {

    private final S3Template s3Template;
    private static final String BUCKET_NAME = "game-bucket";

    public GameEventWorker(S3Template s3Template) {
        this.s3Template = s3Template;
    }

    @SqsListener("${app.queue-name}")
    public void listen(GameEvent event) {
        System.out.println("📥 SQS Message Received: Processing player " + event.getPlayerId());

        String fileName = "event-" + event.getPlayerId() + "-" + System.currentTimeMillis() + ".json";
        
        if ("fail_me".equals(event.getPlayerId())) {
            System.out.println("🧨 Simulating a temporary failure for: " + event.getPlayerId());
            throw new RuntimeException("Database Down!"); 
        }
        
        // Save the event object directly to S3
        s3Template.store(BUCKET_NAME, fileName, event);
        
        System.out.println("💾 Archived to S3 as: " + fileName);
    }
}
