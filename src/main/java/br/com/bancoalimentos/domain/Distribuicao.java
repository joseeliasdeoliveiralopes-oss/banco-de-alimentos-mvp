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

/** Saida de alimentos do estoque para uma familia ou organizacao atendida. */
@Entity
@Table(name = "distribuicao")
public class Distribuicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String beneficiario;

    private LocalDate data;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "distribuicao_id")
    private List<ItemDistribuicao> itens = new ArrayList<>();

    protected Distribuicao() {
        // exigido pelo JPA
    }

    public Distribuicao(String beneficiario, LocalDate data) {
        this.beneficiario = beneficiario;
        this.data = data;
    }

    public void adicionarItem(ItemDistribuicao item) {
        itens.add(item);
    }

    public Long getId() {
        return id;
    }

    public String getBeneficiario() {
        return beneficiario;
    }

    public LocalDate getData() {
        return data;
    }

    public List<ItemDistribuicao> getItens() {
        return Collections.unmodifiableList(itens);
    }
}
