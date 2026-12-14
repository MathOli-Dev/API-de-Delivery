package com.matheus.delivery.pedido;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/** Conexões SSE em memória: funciona com uma única instância da API. */
@Component
class PedidoEventos {
    private final Map<Long, List<SseEmitter>> conexoes = new ConcurrentHashMap<>();

    SseEmitter abrir(Long pedidoId) {
        var emitter = new SseEmitter(30 * 60 * 1000L);
        conexoes.computeIfAbsent(pedidoId, id -> new CopyOnWriteArrayList<>()).add(emitter);
        Runnable remover = () -> conexoes.computeIfPresent(pedidoId, (id, lista) -> {
            lista.remove(emitter);
            return lista.isEmpty() ? null : lista;
        });
        emitter.onCompletion(remover);
        emitter.onTimeout(remover);
        emitter.onError(e -> remover.run());
        return emitter;
    }

    /** Só avisa depois que a mudança foi gravada. */
    @TransactionalEventListener
    void aoAlterar(StatusAlterado evento) {
        conexoes.getOrDefault(evento.pedidoId(), List.of()).forEach(e -> enviar(e, evento.status()));
    }

    void enviar(SseEmitter emitter, StatusPedido status) {
        try {
            emitter.send(SseEmitter.event().name("status").data(status.name(), MediaType.TEXT_PLAIN));
            if (status.finalizado()) emitter.complete();
        } catch (IOException | IllegalStateException e) {
            emitter.completeWithError(e); // cliente desconectou
        }
    }
}
