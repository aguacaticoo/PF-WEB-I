package edu.nova.academic.auth.dto;

public record LoginRequest(
    String usuario,
    String contrasena
) {}