package com.example.orders.models;

import com.fasterxml.jackson.core.JsonProcessingException;

public class InvalidJsonException extends RuntimeException {
    public InvalidJsonException(String msg) {
        super(msg);
    }

    public InvalidJsonException(String string, JsonProcessingException ex) {
        super(string, ex);
    }

}
