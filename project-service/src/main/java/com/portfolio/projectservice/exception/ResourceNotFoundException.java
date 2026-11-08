package com.portfolio.projectservice.exception;

import org.springframework.http.HttpStatus;

/** The requested record does not exist. Sent to the client as 404 Not Found. */
public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
