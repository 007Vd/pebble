package com.vijit.urlshortener.exception;

public class UrlUnavailableException extends RuntimeException {
    public UrlUnavailableException(String message) { super(message); }
}
