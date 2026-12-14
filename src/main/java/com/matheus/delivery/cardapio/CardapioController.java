package com.matheus.delivery.cardapio;

import com.matheus.delivery.cardapio.CardapioService.Dados;
import com.matheus.delivery.cardapio.CardapioService.Resposta;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/restaurantes/{restauranteId}/cardapio")
class CardapioController {
    private final CardapioService service;

    CardapioController(CardapioService service) { this.service = service; }

    @GetMapping
    List<Resposta> listar(@PathVariable Long restauranteId) { return service.listar(restauranteId); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('RESTAURANTE')")
    Resposta criar(@PathVariable Long restauranteId, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Dados dados) {
        return service.criar(restauranteId, Long.valueOf(jwt.getSubject()), dados);
    }

    @PutMapping("/{itemId}")
    @PreAuthorize("hasRole('RESTAURANTE')")
    Resposta atualizar(@PathVariable Long restauranteId, @PathVariable Long itemId,
                       @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Dados dados) {
        return service.atualizar(restauranteId, itemId, Long.valueOf(jwt.getSubject()), dados);
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('RESTAURANTE')")
    void remover(@PathVariable Long restauranteId, @PathVariable Long itemId, @AuthenticationPrincipal Jwt jwt) {
        service.remover(restauranteId, itemId, Long.valueOf(jwt.getSubject()));
    }

    @PutMapping(path = "/{itemId}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('RESTAURANTE')")
    Resposta imagem(@PathVariable Long restauranteId, @PathVariable Long itemId,
                    @AuthenticationPrincipal Jwt jwt, @RequestPart("arquivo") MultipartFile arquivo) {
        return service.trocarImagem(restauranteId, itemId, Long.valueOf(jwt.getSubject()), arquivo);
    }
}
