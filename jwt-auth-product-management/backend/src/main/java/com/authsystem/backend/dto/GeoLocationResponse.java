package com.authsystem.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoLocationResponse(

    boolean success,

    String country,

    @JsonProperty("country_code")
    String countryCode
) {}
