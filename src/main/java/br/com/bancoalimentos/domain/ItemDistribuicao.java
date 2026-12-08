package br.com.bancoalimentos.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Quantidade de um alimento entregue dentro de uma distribuicao. */
@Entity
@Table(name = "item_distribuicao")
public class ItemDistribuicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Alimento alimento;

    private BigDecimal quantidade;

    protected ItemDistribuicao() {
        // exigido pelo JPA
    }

    public ItemDistribuicao(Alimento alimento, BigDecimal quantidade) {
        this.alimento = alimento;
        this.quantidade = quantidade;
    }

    public Long getId() {
        return id;
    }

    public Alimento getAlimento() {
        return alimento;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }
}
