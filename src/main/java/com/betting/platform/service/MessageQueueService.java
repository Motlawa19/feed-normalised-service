package com.betting.platform.service;

import com.betting.platform.model.standardized.StandardizedMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageQueueService {
    private final ObjectMapper objectMapper;
    public void sendToQueue(StandardizedMessage message) {
        try {
            String jsonMessage = objectMapper.writeValueAsString(message);
            log.info("Sending standardized message to queue: {}", jsonMessage);

            // In a real implementation, this would send to a message queue
            // For now, we're just logging as per requirements
            log.info("Message successfully sent to queue for event: {}", message.getEventId());

        } catch (Exception e) {
            log.error("Failed to send message to queue", e);
            throw new RuntimeException("Failed to process message", e);
        }
    }

}
