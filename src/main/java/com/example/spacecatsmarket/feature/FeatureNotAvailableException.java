package com.example.spacecatsmarket.feature;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class FeatureNotAvailableException extends RuntimeException {
    public FeatureNotAvailableException(String name) { super("Feature disabled: " + name); }
}
