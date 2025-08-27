package com.betting.platform.model.standardized;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "messageType")
@JsonSubTypes({
        @JsonSubTypes.Type(value = StandardizedOddsChange.class, name = "ODDS_CHANGE"),
        @JsonSubTypes.Type(value = StandardizedBetSettlement.class, name = "BET_SETTLEMENT")
})
public class StandardizedMessage {
    private String eventId;
    private String messageType;

    protected StandardizedMessage(String eventId, String messageType) {
        this.eventId = eventId;
        this.messageType = messageType;
    }
}
