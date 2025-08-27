package com.betting.platform.controller;

import com.betting.platform.model.standardized.StandardizedBetSettlement;
import com.betting.platform.model.standardized.StandardizedOddsChange;
import com.betting.platform.service.BetaNormalizationService;
import com.betting.platform.service.MessageQueueService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProviderBetaController.class)
public class ProviderBetaControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BetaNormalizationService normalizationService;

    @MockitoBean
    private MessageQueueService messageQueueService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testProcessOddsFeed() throws Exception {
        StandardizedOddsChange standardizedMessage = new StandardizedOddsChange("ev456");
        when(normalizationService.normalize(any())).thenReturn(standardizedMessage);

        String requestJson = """
                {
                    "type": "ODDS",
                    "event_id": "ev456",
                    "odds": {
                        "home": 1.95,
                        "draw": 3.2,
                        "away": 4.0
                    }
                }
                """;

        mockMvc.perform(post("/provider-beta/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().string("Message processed successfully"));

        verify(normalizationService).normalize(any());
        verify(messageQueueService).sendToQueue(any());
    }

    @Test
    void testProcessSettlementFeed() throws Exception {
        StandardizedBetSettlement standardizedMessage = new StandardizedBetSettlement("ev456");
        when(normalizationService.normalize(any())).thenReturn(standardizedMessage);

        String requestJson = """
                {
                    "type": "SETTLEMENT",
                    "event_id": "ev456",
                    "result": "away"
                }
                """;

        mockMvc.perform(post("/provider-beta/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().string("Message processed successfully"));

        verify(normalizationService).normalize(any());
        verify(messageQueueService).sendToQueue(any());
    }

    @Test
    void testProcessFeedWithError() throws Exception {
        when(normalizationService.normalize(any())).thenThrow(new IllegalArgumentException("Invalid message"));

        String requestJson = """
                {
                    "type": "INVALID",
                    "event_id": "ev456"
                }
                """;

        mockMvc.perform(post("/provider-beta/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Failed to process message")));
    }
}
