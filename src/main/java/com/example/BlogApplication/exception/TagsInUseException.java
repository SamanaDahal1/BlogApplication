package com.example.BlogApplication.exception;

public class TagsInUseException extends RuntimeException {
    public TagsInUseException(String message) {
        super(message);
    }
}
