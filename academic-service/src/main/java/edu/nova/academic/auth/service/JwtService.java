
package edu.nova.academic.auth.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class JwtService {

    @Value("${security.jwt.secret}")
    private String secret;

    @Value("${security.jwt.expiration}")
    private long expiration;

    private SecretKey obtenerClave() {
        return Keys.hmacShaKeyFor(
            java.util.Base64.getDecoder().decode(secret)
        );
    }

    public String generarToken(Map<String, Object> datos) {

        Date ahora = new Date();
        Date expiracion = new Date(
            ahora.getTime() + expiration
        );

        @SuppressWarnings("unchecked")
        List<String> permisos =
            (List<String>) datos.get("permisos_lista");

        return Jwts.builder()
            .subject(String.valueOf(datos.get("nombre_usuario")))
            .claim("rol", datos.get("rol"))
            .claim("permisos", permisos)
            .issuedAt(ahora)
            .expiration(expiracion)
            .signWith(obtenerClave())
            .compact();
    }
}
