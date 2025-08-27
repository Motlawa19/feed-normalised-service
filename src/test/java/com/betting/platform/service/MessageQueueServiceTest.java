package com.betting.platform.service;

import com.betting.platform.model.standardized.StandardizedBetSettlement;
import com.betting.platform.model.standardized.StandardizedOddsChange;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MessageQueueServiceTest {
    @Mock
    private ObjectMapper objectMapper;

    private MessageQueueService service;

    @BeforeEach
    void setUp() {
        service = new MessageQueueService(objectMapper);
    }

    @Test
    void testSendOddsChangeToQueue() throws Exception {
        StandardizedOddsChange message = new StandardizedOddsChange("ev123");
        message.setHomeWinOdds(new BigDecimal("2.0"));
        message.setDrawOdds(new BigDecimal("3.1"));
        message.setAwayWinOdds(new BigDecimal("3.8"));

        when(objectMapper.writeValueAsString(any())).thenReturn("{\"test\":\"json\"}");

        assertDoesNotThrow(() -> service.sendToQueue(message));
    }

    @Test
    void testSendSettlementToQueue() throws Exception {
        StandardizedBetSettlement message = new StandardizedBetSettlement("ev123");
        message.setOutcome(StandardizedBetSettlement.OutcomeType.HOME_WIN);

        when(objectMapper.writeValueAsString(any())).thenReturn("{\"test\":\"json\"}");

        assertDoesNotThrow(() -> service.sendToQueue(message));
    }

    @Test
    void testSendToQueueWithException() throws Exception {
        StandardizedOddsChange message = new StandardizedOddsChange("ev123");

        when(objectMapper.writeValueAsString(any())).thenThrow(new RuntimeException("Serialization failed"));

        assertThrows(RuntimeException.class, () -> service.sendToQueue(message));
    }

}
