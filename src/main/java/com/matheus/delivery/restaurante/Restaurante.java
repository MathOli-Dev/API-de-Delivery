package com.matheus.delivery.restaurante;

import jakarta.persistence.*;

@Entity
public class Restaurante {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long donoId;
    private String nome;
    private String descricao;
    private String endereco;
    private boolean aberto;
    private String imagemChave;

    protected Restaurante() {}

    Restaurante(Long donoId) { this.donoId = donoId; }

    void atualizar(String nome, String descricao, String endereco, boolean aberto) {
        this.nome = nome;
        this.descricao = descricao;
        this.endereco = endereco;
        this.aberto = aberto;
    }
    void setImagemChave(String chave) { this.imagemChave = chave; }

    public Long getId() { return id; }
    public Long getDonoId() { return donoId; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public String getEndereco() { return endereco; }
    public boolean isAberto() { return aberto; }
    public String getImagemChave() { return imagemChave; }
}
