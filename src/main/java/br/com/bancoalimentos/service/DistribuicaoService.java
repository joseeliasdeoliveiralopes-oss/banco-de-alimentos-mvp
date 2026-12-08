package br.com.bancoalimentos.service;

import br.com.bancoalimentos.domain.Alimento;
import br.com.bancoalimentos.domain.Distribuicao;
import br.com.bancoalimentos.domain.ItemDistribuicao;
import br.com.bancoalimentos.domain.RegraNegocioException;
import br.com.bancoalimentos.repository.AlimentoRepository;
import br.com.bancoalimentos.repository.DistribuicaoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registra a saida de alimentos, impedindo que o estoque fique negativo. */
@Service
public class DistribuicaoService {

    private final DistribuicaoRepository distribuicaoRepository;
    private final AlimentoRepository alimentoRepository;
    private final EstoqueService estoqueService;

    public DistribuicaoService(DistribuicaoRepository distribuicaoRepository,
                               AlimentoRepository alimentoRepository,
                               EstoqueService estoqueService) {
        this.distribuicaoRepository = distribuicaoRepository;
        this.alimentoRepository = alimentoRepository;
        this.estoqueService = estoqueService;
    }

    /**
     * Registra uma distribuicao apos conferir o saldo disponivel de cada item.
     *
     * @throws RegraNegocioException quando falta saldo ou os dados sao invalidos
     */
    @Transactional
    public Distribuicao registrar(String beneficiario, LocalDate data, List<ItemEntregue> itens) {
        if (beneficiario == null || beneficiario.isBlank()) {
            throw new RegraNegocioException("Informe quem vai receber a cesta.");
        }
        if (itens == null || itens.isEmpty()) {
            throw new RegraNegocioException("A distribuicao precisa ter ao menos um item.");
        }

        Distribuicao distribuicao = new Distribuicao(beneficiario.trim(), data != null ? data : LocalDate.now());

        for (ItemEntregue entregue : itens) {
            Alimento alimento = alimentoRepository.findById(entregue.alimentoId())
                    .orElseThrow(() -> new RegraNegocioException(
                            "Alimento %d nao esta no catalogo.".formatted(entregue.alimentoId())));

            if (entregue.quantidade() == null || entregue.quantidade().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RegraNegocioException(
                        "A quantidade de %s precisa ser maior que zero.".formatted(alimento.getNome()));
            }

            BigDecimal disponivel = estoqueService.saldoDe(entregue.alimentoId());
            if (entregue.quantidade().compareTo(disponivel) > 0) {
                throw new RegraNegocioException(
                        "Saldo insuficiente de %s: disponivel %s %s.".formatted(
                                alimento.getNome(), disponivel.toPlainString(), alimento.getUnidade().getSigla()));
            }

            distribuicao.adicionarItem(new ItemDistribuicao(alimento, entregue.quantidade()));
        }

        return distribuicaoRepository.save(distribuicao);
    }

    public List<Distribuicao> listar() {
        return distribuicaoRepository.findAll();
    }

    /**
     * Item entregue a uma familia ou organizacao parceira.
     *
     * @param alimentoId alimento do catalogo
     * @param quantidade quantidade entregue, na unidade do alimento
     */
    public record ItemEntregue(Long alimentoId, BigDecimal quantidade) {
    }
}
