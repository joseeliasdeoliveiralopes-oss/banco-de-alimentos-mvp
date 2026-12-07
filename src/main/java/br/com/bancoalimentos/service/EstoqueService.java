package br.com.bancoalimentos.service;

import br.com.bancoalimentos.domain.Alimento;
import br.com.bancoalimentos.domain.Distribuicao;
import br.com.bancoalimentos.domain.Doacao;
import br.com.bancoalimentos.domain.ItemDistribuicao;
import br.com.bancoalimentos.domain.ItemDoacao;
import br.com.bancoalimentos.domain.Unidade;
import br.com.bancoalimentos.repository.DistribuicaoRepository;
import br.com.bancoalimentos.repository.DoacaoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consolida doacoes e distribuicoes em um saldo de estoque por alimento.
 *
 * <p>O saldo nao e persistido: ele e derivado do historico de movimentacoes,
 * o que mantem a auditoria completa de onde cada quilo entrou e saiu.</p>
 */
@Service
@Transactional(readOnly = true)
public class EstoqueService {

    static final int DIAS_CRITICO = 7;
    static final int DIAS_ATENCAO = 30;

    private final DoacaoRepository doacaoRepository;
    private final DistribuicaoRepository distribuicaoRepository;

    public EstoqueService(DoacaoRepository doacaoRepository, DistribuicaoRepository distribuicaoRepository) {
        this.doacaoRepository = doacaoRepository;
        this.distribuicaoRepository = distribuicaoRepository;
    }

    /** Saldo de todos os alimentos que ja passaram pelo banco, do maior para o menor risco. */
    public List<SaldoAlimento> saldos() {
        return saldosEm(LocalDate.now());
    }

    /** Saldo calculado para uma data de referencia, usado tambem pelos testes. */
    public List<SaldoAlimento> saldosEm(LocalDate referencia) {
        Map<Long, Acumulador> porAlimento = new LinkedHashMap<>();

        for (Doacao doacao : doacaoRepository.findAll()) {
            for (ItemDoacao item : doacao.getItens()) {
                Acumulador acumulador = acumuladorDe(porAlimento, item.getAlimento());
                acumulador.somar(item.getQuantidade(), item.getValidade());
            }
        }

        for (Distribuicao distribuicao : distribuicaoRepository.findAll()) {
            for (ItemDistribuicao item : distribuicao.getItens()) {
                Acumulador acumulador = acumuladorDe(porAlimento, item.getAlimento());
                acumulador.subtrair(item.getQuantidade());
            }
        }

        List<SaldoAlimento> saldos = new ArrayList<>();
        for (Acumulador acumulador : porAlimento.values()) {
            saldos.add(acumulador.paraSaldo(referencia));
        }
        saldos.sort(Comparator.comparing(SaldoAlimento::situacao).thenComparing(SaldoAlimento::nome));
        return saldos;
    }

    /** Saldo disponivel de um unico alimento na data de hoje. */
    public BigDecimal saldoDe(Long alimentoId) {
        return saldos().stream()
                .filter(saldo -> saldo.alimentoId().equals(alimentoId))
                .map(SaldoAlimento::quantidadeDisponivel)
                .findFirst()
                .orElse(BigDecimal.ZERO);
    }

    /** Alimentos vencidos ou proximos do vencimento, que precisam sair primeiro. */
    public List<SaldoAlimento> alertas() {
        return saldos().stream()
                .filter(saldo -> saldo.situacao() == SituacaoValidade.VENCIDO
                        || saldo.situacao() == SituacaoValidade.CRITICO)
                .toList();
    }

    /** Numeros gerais do painel, tambem lidos em voz alta pelo recurso de acessibilidade. */
    public ResumoEstoque resumo() {
        List<SaldoAlimento> saldos = saldos();

        BigDecimal totalKg = BigDecimal.ZERO;
        BigDecimal totalLitros = BigDecimal.ZERO;
        BigDecimal totalUnidades = BigDecimal.ZERO;
        long emEstoque = 0;

        for (SaldoAlimento saldo : saldos) {
            if (saldo.quantidadeDisponivel().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            emEstoque++;
            if (Unidade.KG.getSigla().equals(saldo.unidade())) {
                totalKg = totalKg.add(saldo.quantidadeDisponivel());
            } else if (Unidade.LITRO.getSigla().equals(saldo.unidade())) {
                totalLitros = totalLitros.add(saldo.quantidadeDisponivel());
            } else {
                totalUnidades = totalUnidades.add(saldo.quantidadeDisponivel());
            }
        }

        return new ResumoEstoque(
                emEstoque,
                totalKg,
                totalLitros,
                totalUnidades,
                alertas().size(),
                distribuicaoRepository.count());
    }

    private Acumulador acumuladorDe(Map<Long, Acumulador> mapa, Alimento alimento) {
        return mapa.computeIfAbsent(alimento.getId(), ignorado -> new Acumulador(alimento));
    }

    /** Agrega as movimentacoes de um alimento enquanto o saldo e percorrido. */
    private static final class Acumulador {

        private final Alimento alimento;
        private BigDecimal quantidade = BigDecimal.ZERO;
        private LocalDate proximaValidade;

        private Acumulador(Alimento alimento) {
            this.alimento = alimento;
        }

        private void somar(BigDecimal valor, LocalDate validade) {
            quantidade = quantidade.add(valor);
            if (validade != null && (proximaValidade == null || validade.isBefore(proximaValidade))) {
                proximaValidade = validade;
            }
        }

        private void subtrair(BigDecimal valor) {
            quantidade = quantidade.subtract(valor);
        }

        private SaldoAlimento paraSaldo(LocalDate referencia) {
            return new SaldoAlimento(
                    alimento.getId(),
                    alimento.getNome(),
                    alimento.getCategoria().name(),
                    alimento.getUnidade().getSigla(),
                    quantidade,
                    proximaValidade,
                    situacao(referencia));
        }

        private SituacaoValidade situacao(LocalDate referencia) {
            if (proximaValidade == null || quantidade.compareTo(BigDecimal.ZERO) <= 0) {
                return SituacaoValidade.OK;
            }
            long dias = ChronoUnit.DAYS.between(referencia, proximaValidade);
            if (dias < 0) {
                return SituacaoValidade.VENCIDO;
            }
            if (dias <= DIAS_CRITICO) {
                return SituacaoValidade.CRITICO;
            }
            if (dias <= DIAS_ATENCAO) {
                return SituacaoValidade.ATENCAO;
            }
            return SituacaoValidade.OK;
        }
    }
}
