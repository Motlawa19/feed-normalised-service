package com.betting.platform.model.provider.alpha;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;

@Data
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "msg_type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = AlphaOddsUpdate.class, name = "odds_update"),
        @JsonSubTypes.Type(value = AlphaSettlement.class, name = "settlement")

})
public abstract class AlphaMessage {
    @JsonProperty("msg_type")
    private String msgType;
    @JsonProperty("event_id")
    private String eventId;
}
