
package com.example.demo.auth;

import com.example.demo.dto.RegistroRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import com.example.demo.exception.UsuarioJaExisteException;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final AuthService authService;

    public AuthController(
            AuthenticationManager authenticationManager,
            TokenService tokenService,
            AuthService authService) {

        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.authService = authService;
    }

    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(
            @RequestBody @Valid RegistroRequest body) {

        try {
            UsuarioSistema usuario = authService.registrarUsuarioComum(
                    body.username(),
                    body.senha()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    Map.of(
                            "username", usuario.username(),
                            "perfil", usuario.perfil().name()
                    )
            );

        } catch (UsuarioJaExisteException erro) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(
                        Map.of("message", erro.getMessage())
                );
            } catch (IllegalArgumentException erro) {
                return ResponseEntity.badRequest().body(
                        Map.of("message", erro.getMessage())
                );
            }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest body) {

        try {
            Authentication autenticacao = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            body.username(),
                            body.senha()
                    )
            );

            UsuarioSistema usuario = (UsuarioSistema) autenticacao.getPrincipal();

            String token = tokenService.gerarToken(usuario);

            return ResponseEntity.ok(
                    new LoginResponse(
                            token,
                            usuario.username(),
                            usuario.perfil()
                    )
            );

        } catch (AuthenticationException erro) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("message", "Usuário ou senha inválidos.")
            );
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {

        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        UsuarioSistema usuario = (UsuarioSistema) autenticacao.getPrincipal();

        return ResponseEntity.ok(
                Map.of(
                        "username", usuario.username(),
                        "perfil", usuario.perfil().name()
                )
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().build();
    }
}
