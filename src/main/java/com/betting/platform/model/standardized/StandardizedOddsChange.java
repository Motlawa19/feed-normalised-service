package com.betting.platform.model.standardized;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class StandardizedOddsChange extends StandardizedMessage{
    private BigDecimal homeWinOdds;
    private BigDecimal drawOdds;
    private BigDecimal awayWinOdds;

    public StandardizedOddsChange(String eventId) {
        super(eventId, "ODDS_CHANGE");
    }
}
