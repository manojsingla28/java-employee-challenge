package com.reliaquest.api.exception;

public record ErrorResponse(int status, String message, long timestamp) {}
