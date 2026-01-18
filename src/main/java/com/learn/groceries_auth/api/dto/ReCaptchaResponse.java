package com.learn.groceries_auth.api.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ReCaptchaResponse(boolean success,
		String challange_ts,
		String hostname,
		float score,
		String action,
		@JsonProperty("error-codes") List<String> errorCodes) {

}
