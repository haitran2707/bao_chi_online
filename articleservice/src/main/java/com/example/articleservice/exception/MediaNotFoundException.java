package com.example.articleservice.exception;

public class MediaNotFoundException extends RuntimeException{

    public MediaNotFoundException(String message) {
        super(message);
    }
}
