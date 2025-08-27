package com.betting.platform.model.standardized;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class StandardizedBetSettlement extends StandardizedMessage{
    private OutcomeType outcome;

    public StandardizedBetSettlement(String eventId) {
        super(eventId, "BET_SETTLEMENT");
    }

    public enum OutcomeType {
        HOME_WIN, DRAW, AWAY_WIN
    }
}
