
package com.example.demo.auth;

import com.example.demo.auth.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AuthController(
            AuthenticationManager authenticationManager,
            TokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest body) {

        try {
            var credenciais = new UsernamePasswordAuthenticationToken(
                    body.username(),
                    body.senha()
            );

            Authentication autenticacao =
                    authenticationManager.authenticate(credenciais);

            UsuarioSistema usuario =
                    (UsuarioSistema) autenticacao.getPrincipal();

            String token = tokenService.gerarToken(usuario);

            return ResponseEntity.ok(
                    new LoginResponse(
                            token,
                            usuario.username(),
                            usuario.perfil()
                    )
            );

        } catch (AuthenticationException erro) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message",
                            "Usuário ou senha inválidos."
                    ));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {

        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacao == null
                || !autenticacao.isAuthenticated()
                || !(autenticacao.getPrincipal()
                instanceof UsuarioSistema usuario)) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message",
                            "Token ausente ou inválido."
                    ));
        }

        return ResponseEntity.ok(
                Map.of(
                        "username", usuario.username(),
                        "perfil", usuario.perfil().name()
                )
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        // Em uma API stateless, o cliente remove o token armazenado.
        // O token atual continua válido até sua expiração.
        return ResponseEntity.noContent().build();
    }
}
