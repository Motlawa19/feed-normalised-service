package com.betting.platform.model.provider.alpha;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class AlphaOddsUpdate extends AlphaMessage {
    @JsonProperty("values")
    private Map<String, BigDecimal> values;
}
