package edu.nova.academic.auth.dto;

import java.util.List;

public record LoginResponse(
    String token,
    String tipo,
    String usuario,
    String rol,
    List<String> permisos
) {}