
package com.example.demo.auth;

import com.example.demo.repository.UsuarioRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.exception.UsuarioJaExisteException;

import java.util.List;

@Service
public class AuthService implements ApplicationRunner {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UsuarioRepository usuarios,
            PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usuarios.count() == 0) {
            usuarios.save(new UsuarioSistema(
                    "admin",
                    passwordEncoder.encode("Admin@12345"),
                    Perfil.ADM
            ));

            usuarios.save(new UsuarioSistema(
                    "usuario",
                    passwordEncoder.encode("Usuario@12345"),
                    Perfil.UC
            ));
        }
    }

    @Transactional(readOnly = true)
    public UsuarioSistema autenticar(String username, String senha) {
        if (username == null || senha == null) {
            throw new BadCredentialsException("Usuário ou senha inválidos.");
        }

        UsuarioSistema usuario = usuarios.findById(username.trim())
                .orElseThrow(() ->
                        new BadCredentialsException("Usuário ou senha inválidos."));

        if (!passwordEncoder.matches(senha, usuario.senhaHash())) {
            throw new BadCredentialsException("Usuário ou senha inválidos.");
        }

        return usuario;
    }

    @Transactional
    public UsuarioSistema cadastrar(
            String username,
            String senha,
            Perfil perfil) {

        if (username == null
                || !username.matches("[A-Za-z0-9_.-]{3,10}")) {
            throw new IllegalArgumentException(
                    "O usuário deve ter de 3 a 10 caracteres "
                    + "(letras, números, ponto, hífen ou _).");
        }

        if (senha == null || senha.length() < 8) {
            throw new IllegalArgumentException(
                    "A senha deve ter pelo menos 8 caracteres.");
        }

        if (perfil == null) {
            throw new IllegalArgumentException(
                    "Selecione o perfil do usuário.");
        }

        String chave = username.trim();

        if (usuarios.existsById(chave)) {
            throw new UsuarioJaExisteException(
                    "Este usuário já existe.");
        }

        return usuarios.save(new UsuarioSistema(
                chave,
                passwordEncoder.encode(senha),
                perfil
        ));
    }

    @Transactional
    public UsuarioSistema registrarUsuarioComum(String username, String senha) {
        return cadastrar(username, senha, Perfil.UC);
    }

    @Transactional(readOnly = true)
    public List<UsuarioSistema> listarUsuarios() {
        return usuarios.findAll();
    }
}