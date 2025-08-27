package com.betting.platform.controller;

import com.betting.platform.model.provider.beta.BetaMessage;
import com.betting.platform.model.standardized.StandardizedMessage;
import com.betting.platform.service.BetaNormalizationService;
import com.betting.platform.service.MessageQueueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/provider-beta")
@RequiredArgsConstructor
@Slf4j
public class ProviderBetaController {
    private final BetaNormalizationService normalizationService;
    private final MessageQueueService messageQueueService;

    @PostMapping("/feed")
    public ResponseEntity<String> processFeed(@RequestBody BetaMessage message) {
        try {
            log.info("Received Beta message: {}", message);

            StandardizedMessage standardizedMessage = normalizationService.normalize(message);
            messageQueueService.sendToQueue(standardizedMessage);

            return ResponseEntity.ok("Message processed successfully");

        } catch (Exception e) {
            log.error("Error processing Beta message", e);
            return ResponseEntity.badRequest().body("Failed to process message: " + e.getMessage());
        }
    }
}
