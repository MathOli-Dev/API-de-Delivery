package com.matheus.delivery.pedido;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.BatchSize;

@Entity
public class Pedido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long clienteId;
    private Long restauranteId;
    @Enumerated(EnumType.STRING)
    private StatusPedido status;
    private BigDecimal total = BigDecimal.ZERO;
    private String enderecoEntrega;
    private Instant criadoEm;
    @Version
    private Long versao;
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "pedido_id", nullable = false)
    @BatchSize(size = 50)
    private List<ItemPedido> itens = new ArrayList<>();

    protected Pedido() {}

    Pedido(Long clienteId, Long restauranteId, String enderecoEntrega) {
        this.clienteId = clienteId;
        this.restauranteId = restauranteId;
        this.enderecoEntrega = enderecoEntrega;
        this.status = StatusPedido.RECEBIDO;
        this.criadoEm = Instant.now();
    }
    void adicionar(ItemPedido item) {
        itens.add(item);
        total = total.add(item.subtotal());
    }
    void mudarStatus(StatusPedido novo) { this.status = novo; }

    public Long getId() { return id; }
    public Long getClienteId() { return clienteId; }
    public Long getRestauranteId() { return restauranteId; }
    public StatusPedido getStatus() { return status; }
    public BigDecimal getTotal() { return total; }
    public String getEnderecoEntrega() { return enderecoEntrega; }
    public Instant getCriadoEm() { return criadoEm; }
    public List<ItemPedido> getItens() { return itens; }
}
