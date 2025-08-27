package com.betting.platform.service;

import com.betting.platform.model.provider.beta.BetaOddsMessage;
import com.betting.platform.model.provider.beta.BetaSettlementMessage;
import com.betting.platform.model.standardized.StandardizedBetSettlement;
import com.betting.platform.model.standardized.StandardizedMessage;
import com.betting.platform.model.standardized.StandardizedOddsChange;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class BetaNormalizationServiceTest {
    private BetaNormalizationService service;

    @BeforeEach
    void setUp() {
        service = new BetaNormalizationService();
    }

    @Test
    void testNormalizeOddsMessage() {
        BetaOddsMessage betaMessage = new BetaOddsMessage();
        betaMessage.setEventId("ev456");
        betaMessage.setType("ODDS");

        BetaOddsMessage.BetaOdds odds = new BetaOddsMessage.BetaOdds();
        odds.setHome(new BigDecimal("1.95"));
        odds.setDraw(new BigDecimal("3.2"));
        odds.setAway(new BigDecimal("4.0"));
        betaMessage.setOdds(odds);

        StandardizedMessage result = service.normalize(betaMessage);

        assertInstanceOf(StandardizedOddsChange.class, result);
        StandardizedOddsChange oddsChange = (StandardizedOddsChange) result;

        assertEquals("ev456", oddsChange.getEventId());
        assertEquals("ODDS_CHANGE", oddsChange.getMessageType());
        assertEquals(new BigDecimal("1.95"), oddsChange.getHomeWinOdds());
        assertEquals(new BigDecimal("3.2"), oddsChange.getDrawOdds());
        assertEquals(new BigDecimal("4.0"), oddsChange.getAwayWinOdds());
    }

    @Test
    void testNormalizeSettlementMessage() {
        BetaSettlementMessage betaMessage = new BetaSettlementMessage();
        betaMessage.setEventId("ev456");
        betaMessage.setType("SETTLEMENT");
        betaMessage.setResult("away");

        StandardizedMessage result = service.normalize(betaMessage);

        assertInstanceOf(StandardizedBetSettlement.class, result);
        StandardizedBetSettlement settlement = (StandardizedBetSettlement) result;

        assertEquals("ev456", settlement.getEventId());
        assertEquals("BET_SETTLEMENT", settlement.getMessageType());
        assertEquals(StandardizedBetSettlement.OutcomeType.AWAY_WIN, settlement.getOutcome());
    }

    @Test
    void testNormalizeSettlementHome() {
        BetaSettlementMessage betaMessage = new BetaSettlementMessage();
        betaMessage.setEventId("ev456");
        betaMessage.setType("SETTLEMENT");
        betaMessage.setResult("home");

        StandardizedMessage result = service.normalize(betaMessage);

        assertInstanceOf(StandardizedBetSettlement.class, result);
        StandardizedBetSettlement settlement = (StandardizedBetSettlement) result;
        assertEquals(StandardizedBetSettlement.OutcomeType.HOME_WIN, settlement.getOutcome());
    }

    @Test
    void testNormalizeSettlementDraw() {
        BetaSettlementMessage betaMessage = new BetaSettlementMessage();
        betaMessage.setEventId("ev456");
        betaMessage.setType("SETTLEMENT");
        betaMessage.setResult("draw");

        StandardizedMessage result = service.normalize(betaMessage);

        assertInstanceOf(StandardizedBetSettlement.class, result);
        StandardizedBetSettlement settlement = (StandardizedBetSettlement) result;
        assertEquals(StandardizedBetSettlement.OutcomeType.DRAW, settlement.getOutcome());
    }

    @Test
    void testInvalidResult() {
        BetaSettlementMessage betaMessage = new BetaSettlementMessage();
        betaMessage.setEventId("ev456");
        betaMessage.setType("SETTLEMENT");
        betaMessage.setResult("invalid");

        assertThrows(IllegalArgumentException.class, () -> service.normalize(betaMessage));
    }
}
