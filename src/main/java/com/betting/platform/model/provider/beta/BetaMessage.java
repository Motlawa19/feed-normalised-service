package com.betting.platform.model.provider.beta;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;

@Data
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = BetaOddsMessage.class, name = "ODDS"),
        @JsonSubTypes.Type(value = BetaSettlementMessage.class, name = "SETTLEMENT")
})
public abstract class BetaMessage {
    @JsonProperty("type")
    private String type;

    @JsonProperty("event_id")
    private String eventId;
}
