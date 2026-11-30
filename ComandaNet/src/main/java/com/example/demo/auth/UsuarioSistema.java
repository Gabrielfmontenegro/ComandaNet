package com.example.demo.auth;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "usuarios")
public class UsuarioSistema implements UserDetails {
    @Id
    @Column(name = "username", nullable = false, length = 60)
    private String username;

    @Column(name = "senha_hash", nullable = false, length = 300)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Perfil perfil;

    protected UsuarioSistema() {}

    public UsuarioSistema(String username, String senhaHash, Perfil perfil) {
        this.username = username;
        this.senhaHash = senhaHash;
        this.perfil = perfil;
    }

    public String username() { return username; }
    public String senhaHash() { return senhaHash; }
    public Perfil perfil() { return perfil; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Mantém os perfis existentes do ComandaNet e os converte em roles do Spring.
        String role = perfil == Perfil.ADM ? "ROLE_ADMIN" : "ROLE_USER";
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override public String getPassword() { return senhaHash; }
    @Override public String getUsername() { return username; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
