package com.betting.platform.model.provider.beta;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class BetaOddsMessage extends BetaMessage{
    @JsonProperty("odds")
    private BetaOdds odds;

    @Data
    public static class BetaOdds{
        @JsonProperty("home")
        private BigDecimal home;
        @JsonProperty("draw")
        private BigDecimal draw;
        @JsonProperty("away")
        private BigDecimal away;
    }

}
