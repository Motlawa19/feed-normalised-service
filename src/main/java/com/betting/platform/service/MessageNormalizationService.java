package com.betting.platform.service;


import com.betting.platform.model.standardized.StandardizedMessage;

public interface MessageNormalizationService<T> {
    StandardizedMessage normalize(T message);
}
