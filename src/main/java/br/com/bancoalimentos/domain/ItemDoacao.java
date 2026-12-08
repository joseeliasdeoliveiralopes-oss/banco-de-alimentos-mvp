package br.com.bancoalimentos.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Quantidade de um alimento recebida dentro de uma doacao, com sua validade. */
@Entity
@Table(name = "item_doacao")
public class ItemDoacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Alimento alimento;

    private BigDecimal quantidade;

    private LocalDate validade;

    protected ItemDoacao() {
        // exigido pelo JPA
    }

    public ItemDoacao(Alimento alimento, BigDecimal quantidade, LocalDate validade) {
        this.alimento = alimento;
        this.quantidade = quantidade;
        this.validade = validade;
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

    public LocalDate getValidade() {
        return validade;
    }
}
