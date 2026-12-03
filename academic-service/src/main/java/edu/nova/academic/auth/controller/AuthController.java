
package edu.nova.academic.auth.controller;

import edu.nova.academic.auth.dto.LoginRequest;
import edu.nova.academic.auth.service.AuthService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody LoginRequest request) {

        Map<String, Object> respuesta =
                authService.autenticar(
                        request.usuario(),
                        request.contrasena()
                );

        return ResponseEntity.ok(respuesta);
    }
}
