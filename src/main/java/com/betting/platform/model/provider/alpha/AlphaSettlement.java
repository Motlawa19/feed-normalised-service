package com.betting.platform.model.provider.alpha;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AlphaSettlement extends AlphaMessage{
    @JsonProperty("outcome")
    private String outcome;
}
