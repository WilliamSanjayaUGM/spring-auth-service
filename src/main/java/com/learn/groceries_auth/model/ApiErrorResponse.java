package com.learn.groceries_auth.model;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApiErrorResponse {
	private final LocalDateTime timeStamp;
	private final int status;
	private final String error;
	private final String message;
	private final String path;
	private final String traceId;
}
