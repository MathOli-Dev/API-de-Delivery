package com.matheus.delivery.pedido;

import com.matheus.delivery.pedido.PedidoService.NovoPedido;
import com.matheus.delivery.pedido.PedidoService.Resposta;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
class PedidoController {
    record NovoStatus(@NotNull StatusPedido status) {}

    private final PedidoService service;

    PedidoController(PedidoService service) { this.service = service; }

    @PostMapping("/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CLIENTE')")
    Resposta criar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody NovoPedido novo) {
        return service.criar(usuario(jwt), novo);
    }

    @GetMapping("/pedidos/meus")
    @PreAuthorize("hasRole('CLIENTE')")
    List<Resposta> meus(@AuthenticationPrincipal Jwt jwt) { return service.doCliente(usuario(jwt)); }

    @GetMapping("/restaurantes/{restauranteId}/pedidos")
    @PreAuthorize("hasRole('RESTAURANTE')")
    List<Resposta> recebidos(@PathVariable Long restauranteId, @AuthenticationPrincipal Jwt jwt) {
        return service.doRestaurante(restauranteId, usuario(jwt));
    }

    @GetMapping("/pedidos/{id}")
    Resposta buscar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) { return service.buscar(id, usuario(jwt)); }

    @GetMapping(path = "/pedidos/{id}/eventos", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    SseEmitter eventos(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.acompanhar(id, usuario(jwt));
    }

    @PatchMapping("/pedidos/{id}/status")
    @PreAuthorize("hasRole('RESTAURANTE')")
    Resposta status(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody NovoStatus novo) {
        return service.avancar(id, usuario(jwt), novo.status());
    }

    @PostMapping("/pedidos/{id}/cancelamento")
    Resposta cancelar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) { return service.cancelar(id, usuario(jwt)); }

    private static Long usuario(Jwt jwt) { return Long.valueOf(jwt.getSubject()); }
}
