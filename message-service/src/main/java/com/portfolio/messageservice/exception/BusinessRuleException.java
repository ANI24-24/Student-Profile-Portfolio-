package com.portfolio.messageservice.exception;

import org.springframework.http.HttpStatus;

/** A business rule was broken. Sent to the client as 400 Bad Request. */
public class BusinessRuleException extends ApiException {

    public BusinessRuleException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
