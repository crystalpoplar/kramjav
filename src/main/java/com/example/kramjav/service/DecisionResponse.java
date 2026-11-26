package com.example.kramjav.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DecisionResponse(
	@JsonProperty("boolean") Boolean booleanValue,
	String choice,
	int certainty
) {
}
