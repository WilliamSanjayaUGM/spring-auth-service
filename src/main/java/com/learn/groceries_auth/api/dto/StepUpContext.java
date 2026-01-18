package com.learn.groceries_auth.api.dto;

import java.time.Instant;

public record StepUpContext(
		String sessionId,
        int sessionVersion,
        String reason,
        Instant issuedAt
) {}
