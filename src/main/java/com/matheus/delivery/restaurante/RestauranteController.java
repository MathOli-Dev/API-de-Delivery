package com.matheus.delivery.restaurante;

import com.matheus.delivery.restaurante.RestauranteService.Dados;
import com.matheus.delivery.restaurante.RestauranteService.Resposta;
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
@RequestMapping("/restaurantes")
class RestauranteController {
    private final RestauranteService service;

    RestauranteController(RestauranteService service) { this.service = service; }

    @GetMapping
    List<Resposta> listar(@RequestParam(defaultValue = "0") int pagina) { return service.listar(pagina); }

    @GetMapping("/{id}")
    Resposta buscar(@PathVariable Long id) { return service.buscar(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('RESTAURANTE')")
    Resposta criar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Dados dados) {
        return service.criar(Long.valueOf(jwt.getSubject()), dados);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RESTAURANTE')")
    Resposta atualizar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Dados dados) {
        return service.atualizar(id, Long.valueOf(jwt.getSubject()), dados);
    }

    @PutMapping(path = "/{id}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('RESTAURANTE')")
    Resposta imagem(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt, @RequestPart("arquivo") MultipartFile arquivo) {
        return service.trocarImagem(id, Long.valueOf(jwt.getSubject()), arquivo);
    }
}
