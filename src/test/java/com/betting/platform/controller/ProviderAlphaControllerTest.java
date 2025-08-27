package com.betting.platform.controller;

import com.betting.platform.model.provider.alpha.AlphaOddsUpdate;
import com.betting.platform.model.standardized.StandardizedBetSettlement;
import com.betting.platform.model.standardized.StandardizedOddsChange;
import com.betting.platform.service.AlphaNormalizationService;
import com.betting.platform.service.MessageQueueService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProviderAlphaController.class)
public class ProviderAlphaControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AlphaNormalizationService normalizationService;

    @MockitoBean
    private MessageQueueService messageQueueService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testProcessOddsUpdateFeed() throws Exception {
        AlphaOddsUpdate alphaMessage = new AlphaOddsUpdate();
        alphaMessage.setEventId("ev123");
        alphaMessage.setMsgType("odds_update");
        alphaMessage.setValues(Map.of(
                "1", new BigDecimal("2.0"),
                "X", new BigDecimal("3.1"),
                "2", new BigDecimal("3.8")
        ));

        StandardizedOddsChange standardizedMessage = new StandardizedOddsChange("ev123");
        when(normalizationService.normalize(any())).thenReturn(standardizedMessage);

        String requestJson = """
                {
                    "msg_type": "odds_update",
                    "event_id": "ev123",
                    "values": {
                        "1": 2.0,
                        "X": 3.1,
                        "2": 3.8
                    }
                }
                """;

        mockMvc.perform(post("/provider-alpha/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().string("Message processed successfully"));

        verify(normalizationService).normalize(any());
        verify(messageQueueService).sendToQueue(any());
    }

    @Test
    void testProcessSettlementFeed() throws Exception {
        StandardizedBetSettlement standardizedMessage = new StandardizedBetSettlement("ev123");
        when(normalizationService.normalize(any())).thenReturn(standardizedMessage);

        String requestJson = """
                {
                    "msg_type": "settlement",
                    "event_id": "ev123",
                    "outcome": "1"
                }
                """;

        mockMvc.perform(post("/provider-alpha/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
//                .andExpected(status().isOk())
                .andExpect(content().string("Message processed successfully"));

        verify(normalizationService).normalize(any());
        verify(messageQueueService).sendToQueue(any());
    }

    @Test
    void testProcessFeedWithError() throws Exception {
        when(normalizationService.normalize(any())).thenThrow(new IllegalArgumentException("Invalid message"));

        String requestJson = """
                {
                    "msg_type": "invalid_type",
                    "event_id": "ev123"
                }
                """;

        mockMvc.perform(post("/provider-alpha/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Failed to process message")));
    }
}
