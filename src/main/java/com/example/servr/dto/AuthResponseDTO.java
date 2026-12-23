package com.example.servr.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AuthResponseDTO(@JsonProperty("jwt-token") String token, String role, String username) {
}
