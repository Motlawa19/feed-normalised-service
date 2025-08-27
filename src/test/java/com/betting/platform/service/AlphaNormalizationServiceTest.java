package com.betting.platform.service;

import com.betting.platform.model.provider.alpha.AlphaOddsUpdate;
import com.betting.platform.model.provider.alpha.AlphaSettlement;
import com.betting.platform.model.standardized.StandardizedBetSettlement;
import com.betting.platform.model.standardized.StandardizedMessage;
import com.betting.platform.model.standardized.StandardizedOddsChange;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class AlphaNormalizationServiceTest {
    private AlphaNormalizationService service;

    @BeforeEach
    void setUp(){
        service = new AlphaNormalizationService();
    }
    @Test
    void testNormalizeOddsUpdate(){
        AlphaOddsUpdate alphaMessage = new AlphaOddsUpdate();
        alphaMessage.setEventId("ev123");
        alphaMessage.setMsgType("odds_update");
        alphaMessage.setValues(Map.of(
                "1", new BigDecimal("2.0"),
                "X", new BigDecimal("3.1"),
                "2", new BigDecimal("3.8")
        ));

        StandardizedMessage result = service.normalize(alphaMessage);

        assertInstanceOf(StandardizedOddsChange.class, result);
        StandardizedOddsChange oddsChange = (StandardizedOddsChange) result;

        assertEquals("ev123", oddsChange.getEventId());
        assertEquals("ODDS_CHANGE", oddsChange.getMessageType());
        assertEquals(new BigDecimal("2.0"), oddsChange.getHomeWinOdds());
        assertEquals(new BigDecimal("3.1"), oddsChange.getDrawOdds());
        assertEquals(new BigDecimal("3.8"), oddsChange.getAwayWinOdds());
    }
    @Test
    void testNormalizeSettlement() {
        AlphaSettlement alphaMessage = new AlphaSettlement();
        alphaMessage.setEventId("ev123");
        alphaMessage.setMsgType("settlement");
        alphaMessage.setOutcome("1");

        StandardizedMessage result = service.normalize(alphaMessage);

        assertInstanceOf(StandardizedBetSettlement.class, result);
        StandardizedBetSettlement settlement = (StandardizedBetSettlement) result;

        assertEquals("ev123", settlement.getEventId());
        assertEquals("BET_SETTLEMENT", settlement.getMessageType());
        assertEquals(StandardizedBetSettlement.OutcomeType.HOME_WIN, settlement.getOutcome());
    }

    @Test
    void testNormalizeSettlementDraw() {
        AlphaSettlement alphaMessage = new AlphaSettlement();
        alphaMessage.setEventId("ev123");
        alphaMessage.setMsgType("settlement");
        alphaMessage.setOutcome("X");

        StandardizedMessage result = service.normalize(alphaMessage);

        assertInstanceOf(StandardizedBetSettlement.class, result);
        StandardizedBetSettlement settlement = (StandardizedBetSettlement) result;
        assertEquals(StandardizedBetSettlement.OutcomeType.DRAW, settlement.getOutcome());
    }

    @Test
    void testNormalizeSettlementAwayWin() {
        AlphaSettlement alphaMessage = new AlphaSettlement();
        alphaMessage.setEventId("ev123");
        alphaMessage.setMsgType("settlement");
        alphaMessage.setOutcome("2");

        StandardizedMessage result = service.normalize(alphaMessage);

        assertInstanceOf(StandardizedBetSettlement.class, result);
        StandardizedBetSettlement settlement = (StandardizedBetSettlement) result;
        assertEquals(StandardizedBetSettlement.OutcomeType.AWAY_WIN, settlement.getOutcome());
    }

    @Test
    void testInvalidOutcome() {
        AlphaSettlement alphaMessage = new AlphaSettlement();
        alphaMessage.setEventId("ev123");
        alphaMessage.setMsgType("settlement");
        alphaMessage.setOutcome("invalid");

        assertThrows(IllegalArgumentException.class, () -> service.normalize(alphaMessage));
    }
}
