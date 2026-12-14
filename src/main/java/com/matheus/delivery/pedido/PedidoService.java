package com.matheus.delivery.pedido;

import com.matheus.delivery.cardapio.ItemCardapioRepository;
import com.matheus.delivery.common.ApiException;
import com.matheus.delivery.restaurante.RestauranteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
@Transactional
public class PedidoService {
    public record Linha(@NotNull Long itemId, @Min(1) @Max(99) int quantidade) {}
    public record NovoPedido(@NotNull Long restauranteId, @NotBlank @Size(max = 250) String enderecoEntrega,
                             @NotEmpty @Size(max = 50) List<@Valid @NotNull Linha> itens) {}
    public record ItemResposta(Long itemId, String nome, BigDecimal precoUnitario, int quantidade) {}
    public record Resposta(Long id, Long restauranteId, StatusPedido status, BigDecimal total,
                           String enderecoEntrega, Instant criadoEm, List<ItemResposta> itens) {
        static Resposta de(Pedido p) {
            return new Resposta(p.getId(), p.getRestauranteId(), p.getStatus(), p.getTotal(),
                    p.getEnderecoEntrega(), p.getCriadoEm(), p.getItens().stream()
                    .map(i -> new ItemResposta(i.getItemCardapioId(), i.getNome(), i.getPrecoUnitario(), i.getQuantidade()))
                    .toList());
        }
    }

    private final PedidoRepository pedidos;
    private final ItemCardapioRepository itens;
    private final RestauranteService restaurantes;
    private final PedidoEventos eventos;
    private final ApplicationEventPublisher publisher;

    PedidoService(PedidoRepository pedidos, ItemCardapioRepository itens, RestauranteService restaurantes,
                  PedidoEventos eventos, ApplicationEventPublisher publisher) {
        this.pedidos = pedidos;
        this.itens = itens;
        this.restaurantes = restaurantes;
        this.eventos = eventos;
        this.publisher = publisher;
    }

    public Resposta criar(Long clienteId, NovoPedido novo) {
        var restaurante = restaurantes.obter(novo.restauranteId());
        if (!restaurante.isAberto()) throw ApiException.conflito("Restaurante fechado");
        var pedido = new Pedido(clienteId, restaurante.getId(), novo.enderecoEntrega());
        for (var linha : novo.itens()) {
            var item = itens.findById(linha.itemId())
                    .filter(i -> i.getRestauranteId().equals(restaurante.getId()) && i.isDisponivel() && !i.isRemovido())
                    .orElseThrow(() -> ApiException.invalido("Item indisponível: " + linha.itemId()));
            pedido.adicionar(new ItemPedido(item.getId(), item.getNome(), item.getPreco(), linha.quantidade()));
        }
        return Resposta.de(pedidos.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<Resposta> doCliente(Long clienteId) {
        return pedidos.findTop50ByClienteIdOrderByIdDesc(clienteId).stream().map(Resposta::de).toList();
    }

    @Transactional(readOnly = true)
    public List<Resposta> doRestaurante(Long restauranteId, Long usuarioId) {
        restaurantes.doDono(restauranteId, usuarioId);
        return pedidos.findTop50ByRestauranteIdOrderByIdDesc(restauranteId).stream().map(Resposta::de).toList();
    }

    @Transactional(readOnly = true)
    public Resposta buscar(Long id, Long usuarioId) { return Resposta.de(acessivel(id, usuarioId)); }

    public Resposta avancar(Long id, Long usuarioId, StatusPedido novo) {
        var pedido = obter(id);
        restaurantes.doDono(pedido.getRestauranteId(), usuarioId);
        if (!pedido.getStatus().podeAvancarPara(novo)) {
            throw ApiException.conflito("Não é possível ir de " + pedido.getStatus() + " para " + novo);
        }
        return mudar(pedido, novo);
    }

    public Resposta cancelar(Long id, Long usuarioId) {
        var pedido = acessivel(id, usuarioId);
        boolean peloRestaurante = !pedido.getClienteId().equals(usuarioId);
        if (!pedido.getStatus().podeCancelar(peloRestaurante)) {
            throw ApiException.conflito("Pedido não pode mais ser cancelado");
        }
        return mudar(pedido, StatusPedido.CANCELADO);
    }

    @Transactional(readOnly = true)
    public SseEmitter acompanhar(Long id, Long usuarioId) {
        acessivel(id, usuarioId);
        var emitter = eventos.abrir(id);
        // relê após registrar a conexão, para não perder uma mudança no intervalo
        eventos.enviar(emitter, pedidos.findStatus(id));
        return emitter;
    }

    private Resposta mudar(Pedido pedido, StatusPedido novo) {
        pedido.mudarStatus(novo);
        publisher.publishEvent(new StatusAlterado(pedido.getId(), novo));
        return Resposta.de(pedido);
    }

    private Pedido obter(Long id) {
        return pedidos.findById(id).orElseThrow(() -> ApiException.naoEncontrado("Pedido não encontrado"));
    }

    private Pedido acessivel(Long id, Long usuarioId) {
        var pedido = obter(id);
        if (!pedido.getClienteId().equals(usuarioId)) {
            restaurantes.doDono(pedido.getRestauranteId(), usuarioId);
        }
        return pedido;
    }
}
