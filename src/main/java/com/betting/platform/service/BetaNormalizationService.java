package com.betting.platform.service;

import com.betting.platform.model.provider.beta.BetaOddsMessage;
import com.betting.platform.model.provider.beta.BetaSettlementMessage;
import com.betting.platform.model.standardized.StandardizedBetSettlement;
import com.betting.platform.model.standardized.StandardizedMessage;
import com.betting.platform.model.standardized.StandardizedOddsChange;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class BetaNormalizationService implements MessageNormalizationService<Object>{
    @Override
    public StandardizedMessage normalize(Object message) {
        log.info("Normalizing Beta message: {}", message);

        if (message instanceof BetaOddsMessage oddsMessage) {
            return normalizeOddsMessage(oddsMessage);
        } else if (message instanceof BetaSettlementMessage settlementMessage) {
            return normalizeSettlementMessage(settlementMessage);
        }

        throw new IllegalArgumentException("Unsupported message type: " + message.getClass());
    }
    private StandardizedOddsChange normalizeOddsMessage(BetaOddsMessage oddsMessage) {
        StandardizedOddsChange standardized = new StandardizedOddsChange(oddsMessage.getEventId());
        standardized.setHomeWinOdds(oddsMessage.getOdds().getHome());
        standardized.setDrawOdds(oddsMessage.getOdds().getDraw());
        standardized.setAwayWinOdds(oddsMessage.getOdds().getAway());
        return standardized;
    }

    private StandardizedBetSettlement normalizeSettlementMessage(BetaSettlementMessage settlementMessage) {
        StandardizedBetSettlement standardized = new StandardizedBetSettlement(settlementMessage.getEventId());
        standardized.setOutcome(mapBetaOutcome(settlementMessage.getResult()));
        return standardized;
    }

    private StandardizedBetSettlement.OutcomeType mapBetaOutcome(String result) {
        return switch (result) {
            case "home" -> StandardizedBetSettlement.OutcomeType.HOME_WIN;
            case "draw" -> StandardizedBetSettlement.OutcomeType.DRAW;
            case "away" -> StandardizedBetSettlement.OutcomeType.AWAY_WIN;
            default -> throw new IllegalArgumentException("Invalid result: " + result);
        };
    }
}
