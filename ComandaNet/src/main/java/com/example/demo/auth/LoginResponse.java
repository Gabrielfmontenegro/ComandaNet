
package com.example.demo.auth;

public record LoginResponse(
        String token,
        String username,
        Perfil perfil
) {
}
