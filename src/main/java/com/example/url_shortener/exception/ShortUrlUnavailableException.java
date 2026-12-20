package com.example.url_shortener.exception;

public class ShortUrlUnavailableException extends RuntimeException{

    public ShortUrlUnavailableException(String message){
        super(message);
    }
}
