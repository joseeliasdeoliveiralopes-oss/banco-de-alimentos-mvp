package br.com.bancoalimentos.service;

import br.com.bancoalimentos.domain.Alimento;
import br.com.bancoalimentos.domain.Doacao;
import br.com.bancoalimentos.domain.ItemDoacao;
import br.com.bancoalimentos.domain.RegraNegocioException;
import br.com.bancoalimentos.repository.AlimentoRepository;
import br.com.bancoalimentos.repository.DoacaoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registra a entrada de doacoes, recusando lotes que nao podem ser distribuidos. */
@Service
public class DoacaoService {

    private final DoacaoRepository doacaoRepository;
    private final AlimentoRepository alimentoRepository;

    public DoacaoService(DoacaoRepository doacaoRepository, AlimentoRepository alimentoRepository) {
        this.doacaoRepository = doacaoRepository;
        this.alimentoRepository = alimentoRepository;
    }

    /**
     * Registra uma doacao apos validar doador, itens, quantidades e validade.
     *
     * @throws RegraNegocioException quando a doacao nao pode entrar no estoque
     */
    @Transactional
    public Doacao registrar(String nomeDoador, LocalDate dataRecebimento, List<ItemRecebido> itens) {
        if (nomeDoador == null || nomeDoador.isBlank()) {
            throw new RegraNegocioException("Informe o nome do doador.");
        }
        if (itens == null || itens.isEmpty()) {
            throw new RegraNegocioException("A doacao precisa ter ao menos um item.");
        }

        LocalDate recebimento = dataRecebimento != null ? dataRecebimento : LocalDate.now();
        Doacao doacao = new Doacao(nomeDoador.trim(), recebimento);

        for (ItemRecebido recebido : itens) {
            Alimento alimento = alimentoRepository.findById(recebido.alimentoId())
                    .orElseThrow(() -> new RegraNegocioException(
                            "Alimento %d nao esta no catalogo.".formatted(recebido.alimentoId())));

            validarQuantidade(recebido.quantidade(), alimento);
            validarValidade(recebido.validade(), recebimento, alimento);

            doacao.adicionarItem(new ItemDoacao(alimento, recebido.quantidade(), recebido.validade()));
        }

        return doacaoRepository.save(doacao);
    }

    public List<Doacao> listar() {
        return doacaoRepository.findAll();
    }

    private void validarQuantidade(BigDecimal quantidade, Alimento alimento) {
        if (quantidade == null || quantidade.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException(
                    "A quantidade de %s precisa ser maior que zero.".formatted(alimento.getNome()));
        }
    }

    private void validarValidade(LocalDate validade, LocalDate recebimento, Alimento alimento) {
        if (validade != null && validade.isBefore(recebimento)) {
            throw new RegraNegocioException(
                    "O lote de %s esta vencido e nao pode ser recebido.".formatted(alimento.getNome()));
        }
    }

    /**
     * Item informado por quem registra a doacao no balcao de recebimento.
     *
     * @param alimentoId alimento do catalogo
     * @param quantidade quantidade recebida, na unidade do alimento
     * @param validade   data de validade do lote, opcional para nao pereciveis
     */
    public record ItemRecebido(Long alimentoId, BigDecimal quantidade, LocalDate validade) {
    }
}
