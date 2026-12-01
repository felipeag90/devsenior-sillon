package com.devsenior.salon.auth.dto;

public record TokenResponse(String token, String tokenType, String salonSlug) {
    public TokenResponse(String token) {
        this(token, "Bearer", null);
    }
}
