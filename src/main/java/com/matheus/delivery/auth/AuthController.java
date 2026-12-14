package com.matheus.delivery.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
class AuthController {
    record Registro(@NotBlank @Size(max = 120) String nome, @NotBlank @Email @Size(max = 180) String email,
                    @NotBlank @Size(min = 8, max = 72) String senha, @NotNull Perfil perfil) {}
    record Login(@NotBlank String email, @NotBlank String senha) {}
    record Token(String token) {}

    private final AuthService service;

    AuthController(AuthService service) { this.service = service; }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    Token registro(@Valid @RequestBody Registro r) {
        return new Token(service.registrar(r.nome(), r.email(), r.senha(), r.perfil()));
    }

    @PostMapping("/login")
    Token login(@Valid @RequestBody Login l) {
        return new Token(service.login(l.email(), l.senha()));
    }
}
