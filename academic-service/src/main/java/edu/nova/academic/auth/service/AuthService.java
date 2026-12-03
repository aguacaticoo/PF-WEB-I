
package edu.nova.academic.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import edu.nova.academic.exception.CuentaInactivaException;
import edu.nova.academic.auth.repository.AuthRepository;
import edu.nova.academic.exception.InvalidCredentialsException;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AuthService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
        AuthRepository authRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService
    ) {
        this.authRepository = authRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public Map<String, Object> autenticar(
        String usuario,
        String contrasena
    ) {

        Map<String, Object> datos =
            authRepository.buscarUsuario(usuario);

        // 401 - Usuario inexistente
        if (datos == null) {
            throw new InvalidCredentialsException(
                "Usuario o contraseña incorrectos."
            );
        }

        String estado = String.valueOf(datos.get("estado"));

     if (!"Activo".equalsIgnoreCase(estado)) {
    throw new CuentaInactivaException(
        "Tu cuenta está inactiva. Contacta con administración."
    );
}
        String hash = String.valueOf(datos.get("contrasena_hash"));

        // 401 - Contraseña incorrecta
        if (!passwordEncoder.matches(contrasena, hash)) {
            throw new InvalidCredentialsException(
                "Usuario o contraseña incorrectos."
            );
        }

        String permisosTexto = datos.get("permisos") == null
            ? ""
            : String.valueOf(datos.get("permisos"));

        List<String> permisos = permisosTexto.isBlank()
            ? List.of()
            : Arrays.asList(permisosTexto.split(","));

        Map<String, Object> respuesta = new HashMap<>();

        respuesta.put("id_usuario", datos.get("id_usuario"));
        respuesta.put("nombre_usuario", datos.get("nombre_usuario"));
        respuesta.put("correo", datos.get("correo"));
        respuesta.put("rol", datos.get("rol"));
        respuesta.put("id_estudiante", datos.get("id_estudiante"));
        respuesta.put("id_docente", datos.get("id_docente"));
        respuesta.put("id_carrera", datos.get("id_carrera"));

        respuesta.put("permisos", permisos);

        // Generar el token con los datos básicos de autenticación.
        String token = jwtService.generarToken(respuesta);

        respuesta.put("token", token);

        // Obtener las inscripciones activas del estudiante.
        if (datos.get("id_estudiante") != null) {

            Integer idEstudiante =
                ((Number) datos.get("id_estudiante")).intValue();

            List<Map<String, Object>> inscripciones =
                authRepository.buscarInscripcionesActivas(idEstudiante);

            respuesta.put("inscripciones", inscripciones);
        }

        return respuesta;
    }
}
