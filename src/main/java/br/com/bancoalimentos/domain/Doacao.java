package br.com.bancoalimentos.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Entrada de alimentos no banco, registrada a partir de um doador. */
@Entity
@Table(name = "doacao")
public class Doacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomeDoador;

    private LocalDate dataRecebimento;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "doacao_id")
    private List<ItemDoacao> itens = new ArrayList<>();

    protected Doacao() {
        // exigido pelo JPA
    }

    public Doacao(String nomeDoador, LocalDate dataRecebimento) {
        this.nomeDoador = nomeDoador;
        this.dataRecebimento = dataRecebimento;
    }

    public void adicionarItem(ItemDoacao item) {
        itens.add(item);
    }

    public Long getId() {
        return id;
    }

    public String getNomeDoador() {
        return nomeDoador;
    }

    public LocalDate getDataRecebimento() {
        return dataRecebimento;
    }

    public List<ItemDoacao> getItens() {
        return Collections.unmodifiableList(itens);
    }
}
