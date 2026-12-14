package com.matheus.delivery.cardapio;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class ItemCardapio {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long restauranteId;
    private String nome;
    private String descricao;
    private BigDecimal preco;
    private boolean disponivel;
    private boolean removido;
    private String imagemChave;

    protected ItemCardapio() {}

    ItemCardapio(Long restauranteId) { this.restauranteId = restauranteId; }

    void atualizar(String nome, String descricao, BigDecimal preco, boolean disponivel) {
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.disponivel = disponivel;
    }
    void remover() { this.removido = true; }
    void setImagemChave(String chave) { this.imagemChave = chave; }

    public Long getId() { return id; }
    public Long getRestauranteId() { return restauranteId; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public BigDecimal getPreco() { return preco; }
    public boolean isDisponivel() { return disponivel; }
    public boolean isRemovido() { return removido; }
    public String getImagemChave() { return imagemChave; }
}
