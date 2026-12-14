package com.matheus.delivery.auth;

import com.matheus.delivery.common.ApiException;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder senhas;
    private final JwtEncoder jwt;

    AuthService(UsuarioRepository usuarios, PasswordEncoder senhas, JwtEncoder jwt) {
        this.usuarios = usuarios;
        this.senhas = senhas;
        this.jwt = jwt;
    }

    public String registrar(String nome, String email, String senha, Perfil perfil) {
        var usuario = new Usuario(nome, email.toLowerCase(Locale.ROOT), senhas.encode(senha), perfil);
        return token(usuarios.save(usuario)); // e-mail duplicado vira 409
    }

    public String login(String email, String senha) {
        var usuario = usuarios.findByEmail(email.toLowerCase(Locale.ROOT))
                .filter(u -> senhas.matches(senha, u.getSenhaHash()))
                .orElseThrow(ApiException::naoAutenticado);
        return token(usuario);
    }

    private String token(Usuario u) {
        var agora = Instant.now();
        var claims = JwtClaimsSet.builder()
                .subject(u.getId().toString())
                .claim("perfil", u.getPerfil().name())
                .issuedAt(agora)
                .expiresAt(agora.plus(Duration.ofHours(2)))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
