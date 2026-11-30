package com.example.demo.config;

import com.example.demo.auth.SenhaHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Compatibilidade temporária com hashes PBKDF2 criados por versões antigas do ComandaNet. */
public class ComandaPasswordEncoder implements PasswordEncoder {
    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    @Override
    public String encode(CharSequence rawPassword) {
        return bcrypt.encode(rawPassword);
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (encodedPassword != null && encodedPassword.contains(":")) {
            return SenhaHasher.verificar(rawPassword.toString(), encodedPassword);
        }
        return encodedPassword != null && bcrypt.matches(rawPassword, encodedPassword);
    }
}
