package com.matheus.delivery.pedido;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** Copia nome e preço do cardápio no momento da compra. */
@Entity
public class ItemPedido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long itemCardapioId;
    private String nome;
    private BigDecimal precoUnitario;
    private int quantidade;

    protected ItemPedido() {}

    ItemPedido(Long itemCardapioId, String nome, BigDecimal precoUnitario, int quantidade) {
        this.itemCardapioId = itemCardapioId;
        this.nome = nome;
        this.precoUnitario = precoUnitario;
        this.quantidade = quantidade;
    }
    BigDecimal subtotal() { return precoUnitario.multiply(BigDecimal.valueOf(quantidade)); }
    public Long getItemCardapioId() { return itemCardapioId; }
    public String getNome() { return nome; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public int getQuantidade() { return quantidade; }
}
