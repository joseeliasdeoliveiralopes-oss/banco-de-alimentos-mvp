package br.com.bancoalimentos.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Item de catalogo que pode ser doado, estocado e distribuido. */
@Entity
@Table(name = "alimento")
public class Alimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @Enumerated(EnumType.STRING)
    private Categoria categoria;

    @Enumerated(EnumType.STRING)
    private Unidade unidade;

    protected Alimento() {
        // exigido pelo JPA
    }

    public Alimento(String nome, Categoria categoria, Unidade unidade) {
        this.nome = nome;
        this.categoria = categoria;
        this.unidade = unidade;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public Unidade getUnidade() {
        return unidade;
    }
}
