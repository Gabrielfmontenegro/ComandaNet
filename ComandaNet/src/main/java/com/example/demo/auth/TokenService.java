package com.example.demo.auth;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class TokenService {
    @Value("${api.security.token.secret}")
    private String segredo;

    public String gerarToken(UsuarioSistema usuario) {
        try {
            return JWT.create()
                    .withIssuer("comandanet")
                    .withSubject(usuario.getUsername())
                    .withClaim("perfil", usuario.perfil().name())
                    .withExpiresAt(Instant.now().plus(2, ChronoUnit.HOURS))
                    .sign(Algorithm.HMAC256(segredo));
        } catch (RuntimeException erro) {
            throw new IllegalStateException("Não foi possível gerar o token.", erro);
        }
    }

    public String validarToken(String token) {
        try {
            return JWT.require(Algorithm.HMAC256(segredo))
                    .withIssuer("comandanet")
                    .build()
                    .verify(token)
                    .getSubject();
        } catch (JWTVerificationException | IllegalArgumentException erro) {
            return null;
        }
    }
}
