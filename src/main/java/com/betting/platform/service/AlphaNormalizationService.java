package com.betting.platform.service;

import com.betting.platform.model.provider.alpha.AlphaOddsUpdate;
import com.betting.platform.model.provider.alpha.AlphaSettlement;
import com.betting.platform.model.standardized.StandardizedBetSettlement;
import com.betting.platform.model.standardized.StandardizedMessage;
import com.betting.platform.model.standardized.StandardizedOddsChange;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AlphaNormalizationService implements MessageNormalizationService<Object>{
    @Override
    public StandardizedMessage normalize(Object message) {
        log.info("Normalizing Alpha message: {}", message);

        if (message instanceof AlphaOddsUpdate oddsUpdate) {
            return normalizeOddsUpdate(oddsUpdate);
        } else if (message instanceof AlphaSettlement settlement) {
            return normalizeSettlement(settlement);
        }

        throw new IllegalArgumentException("Unsupported message type: " + message.getClass());

    }
    private StandardizedOddsChange normalizeOddsUpdate(AlphaOddsUpdate oddsUpdate) {
        StandardizedOddsChange standardized = new StandardizedOddsChange(oddsUpdate.getEventId());
        standardized.setHomeWinOdds(oddsUpdate.getValues().get("1"));
        standardized.setDrawOdds(oddsUpdate.getValues().get("X"));
        standardized.setAwayWinOdds(oddsUpdate.getValues().get("2"));
        return standardized;
    }

    private StandardizedBetSettlement normalizeSettlement(AlphaSettlement settlement) {
        StandardizedBetSettlement standardized = new StandardizedBetSettlement(settlement.getEventId());
        standardized.setOutcome(mapAlphaOutcome(settlement.getOutcome()));
        return standardized;
    }

    private StandardizedBetSettlement.OutcomeType mapAlphaOutcome(String outcome) {
        return switch (outcome) {
            case "1" -> StandardizedBetSettlement.OutcomeType.HOME_WIN;
            case "X" -> StandardizedBetSettlement.OutcomeType.DRAW;
            case "2" -> StandardizedBetSettlement.OutcomeType.AWAY_WIN;
            default -> throw new IllegalArgumentException("Invalid outcome: " + outcome);
        };
    }
}
