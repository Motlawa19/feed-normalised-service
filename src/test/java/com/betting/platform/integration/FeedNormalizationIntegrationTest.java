package com.betting.platform.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class FeedNormalizationIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void testAlphaOddsUpdateEndToEnd() throws Exception {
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
    }

    @Test
    void testAlphaSettlementEndToEnd() throws Exception {
        String requestJson = """
                {
                    "msg_type": "settlement",
                    "event_id": "ev123",
                    "outcome": "X"
                }
                """;

        mockMvc.perform(post("/provider-alpha/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().string("Message processed successfully"));
    }

    @Test
    void testBetaOddsEndToEnd() throws Exception {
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
    }

    @Test
    void testBetaSettlementEndToEnd() throws Exception {
        String requestJson = """
                {
                    "type": "SETTLEMENT",
                    "event_id": "ev456",
                    "result": "home"
                }
                """;

        mockMvc.perform(post("/provider-beta/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().string("Message processed successfully"));
    }

    @Test
    void testInvalidAlphaMessage() throws Exception {
        String requestJson = """
                {
                    "msg_type": "settlement",
                    "event_id": "ev123",
                    "outcome": "invalid"
                }
                """;

        mockMvc.perform(post("/provider-alpha/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testInvalidBetaMessage() throws Exception {
        String requestJson = """
                {
                    "type": "SETTLEMENT",
                    "event_id": "ev456",
                    "result": "invalid"
                }
                """;

        mockMvc.perform(post("/provider-beta/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());
    }
}
