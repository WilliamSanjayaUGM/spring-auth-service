package com.learn.groceries_auth.exception;

import java.time.LocalDateTime;

import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import com.learn.groceries_auth.model.ApiErrorResponse;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleAllException(Exception ex, WebRequest request) {
		String traceId = request.getHeader("X-Trace-Id");
		
		log.error("Internal Server Error [TraceID: {}]: {}", traceId, ex.getMessage(), ex);

		HttpStatusCode status = HttpStatus.INTERNAL_SERVER_ERROR; // Default

	    // If it's a built-in Spring ErrorResponse (like ResponseStatusException)
	    if (ex instanceof ErrorResponse errorResponse) {
	        status = errorResponse.getStatusCode();
	    }else {
	    	// Otherwise, check for @ResponseStatus annotation on custom exceptions
	        ResponseStatus annotation = AnnotatedElementUtils.findMergedAnnotation(ex.getClass(), ResponseStatus.class);
	        if (annotation != null) {
	            status = annotation.value();
	        }
	    }
	    
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
        		.status(status.value())
        		.error(status.toString())
                .message("An unexpected error occurred. Please contact support with the trace ID.")
                .path(request.getDescription(false).replace("uri=", ""))
                .traceId(traceId)
                .build();

        return new ResponseEntity<>(errorResponse, status);
	}
}
