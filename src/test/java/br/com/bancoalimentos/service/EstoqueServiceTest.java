package br.com.bancoalimentos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import br.com.bancoalimentos.domain.Alimento;
import br.com.bancoalimentos.domain.Categoria;
import br.com.bancoalimentos.domain.Distribuicao;
import br.com.bancoalimentos.domain.Doacao;
import br.com.bancoalimentos.domain.ItemDistribuicao;
import br.com.bancoalimentos.domain.ItemDoacao;
import br.com.bancoalimentos.domain.Unidade;
import br.com.bancoalimentos.repository.DistribuicaoRepository;
import br.com.bancoalimentos.repository.DoacaoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Testes unitarios do calculo de saldo, alertas de validade e resumo. */
@ExtendWith(MockitoExtension.class)
@DisplayName("EstoqueService")
class EstoqueServiceTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 5, 10);

    @Mock
    private DoacaoRepository doacaoRepository;

    @Mock
    private DistribuicaoRepository distribuicaoRepository;

    @InjectMocks
    private EstoqueService estoqueService;

    @Test
    @DisplayName("subtrai as distribuicoes das doacoes para chegar ao saldo")
    void calculaSaldoDescontandoDistribuicoes() {
        Alimento arroz = alimento(1L, "Arroz", Unidade.KG);

        when(doacaoRepository.findAll()).thenReturn(List.of(
                doacaoCom(arroz, "100", HOJE.plusMonths(6)),
                doacaoCom(arroz, "50", HOJE.plusMonths(4))));
        when(distribuicaoRepository.findAll()).thenReturn(List.of(
                distribuicaoCom(arroz, "30")));

        List<SaldoAlimento> saldos = estoqueService.saldosEm(HOJE);

        assertThat(saldos).hasSize(1);
        assertThat(saldos.get(0).quantidadeDisponivel()).isEqualByComparingTo("120");
    }

    @Test
    @DisplayName("usa a validade mais proxima entre os lotes recebidos")
    void mantemAValidadeMaisProxima() {
        Alimento leite = alimento(2L, "Leite", Unidade.LITRO);

        when(doacaoRepository.findAll()).thenReturn(List.of(
                doacaoCom(leite, "40", HOJE.plusMonths(3)),
                doacaoCom(leite, "20", HOJE.plusDays(4))));
        when(distribuicaoRepository.findAll()).thenReturn(List.of());

        SaldoAlimento saldo = estoqueService.saldosEm(HOJE).get(0);

        assertThat(saldo.proximaValidade()).isEqualTo(HOJE.plusDays(4));
        assertThat(saldo.situacao()).isEqualTo(SituacaoValidade.CRITICO);
    }

    @Test
    @DisplayName("classifica a situacao de validade por faixa de dias")
    void classificaSituacaoDeValidade() {
        Alimento vencido = alimento(3L, "Iogurte", Unidade.UNIDADE);
        Alimento atencao = alimento(4L, "Macarrao", Unidade.KG);
        Alimento emDia = alimento(5L, "Feijao", Unidade.KG);

        when(doacaoRepository.findAll()).thenReturn(List.of(
                doacaoCom(vencido, "5", HOJE.minusDays(1)),
                doacaoCom(atencao, "5", HOJE.plusDays(20)),
                doacaoCom(emDia, "5", HOJE.plusDays(200))));
        when(distribuicaoRepository.findAll()).thenReturn(List.of());

        List<SaldoAlimento> saldos = estoqueService.saldosEm(HOJE);

        assertThat(saldos)
                .extracting(SaldoAlimento::nome, SaldoAlimento::situacao)
                .containsExactlyInAnyOrder(
                        org.assertj.core.api.Assertions.tuple("Iogurte", SituacaoValidade.VENCIDO),
                        org.assertj.core.api.Assertions.tuple("Macarrao", SituacaoValidade.ATENCAO),
                        org.assertj.core.api.Assertions.tuple("Feijao", SituacaoValidade.OK));
    }

    @Test
    @DisplayName("trata item sem validade como sem risco de perda")
    void itemSemValidadeNaoGeraAlerta() {
        Alimento sabonete = alimento(6L, "Sabonete", Unidade.UNIDADE);

        when(doacaoRepository.findAll()).thenReturn(List.of(doacaoCom(sabonete, "80", null)));
        when(distribuicaoRepository.findAll()).thenReturn(List.of());

        SaldoAlimento saldo = estoqueService.saldosEm(HOJE).get(0);

        assertThat(saldo.proximaValidade()).isNull();
        assertThat(saldo.situacao()).isEqualTo(SituacaoValidade.OK);
    }

    @Test
    @DisplayName("devolve zero para alimento que nunca entrou no estoque")
    void saldoDeAlimentoDesconhecidoEhZero() {
        when(doacaoRepository.findAll()).thenReturn(List.of());
        when(distribuicaoRepository.findAll()).thenReturn(List.of());

        assertThat(estoqueService.saldoDe(99L)).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("soma os totais por unidade de medida no resumo do painel")
    void resumoSeparaTotaisPorUnidade() {
        Alimento arroz = alimento(1L, "Arroz", Unidade.KG);
        Alimento leite = alimento(2L, "Leite", Unidade.LITRO);
        Alimento oleo = alimento(3L, "Oleo", Unidade.UNIDADE);

        when(doacaoRepository.findAll()).thenReturn(List.of(
                doacaoCom(arroz, "100", HOJE.plusMonths(6)),
                doacaoCom(leite, "40", HOJE.plusMonths(2)),
                doacaoCom(oleo, "25", HOJE.plusMonths(5))));
        when(distribuicaoRepository.findAll()).thenReturn(List.of());
        when(distribuicaoRepository.count()).thenReturn(2L);

        ResumoEstoque resumo = estoqueService.resumo();

        assertThat(resumo.alimentosEmEstoque()).isEqualTo(3);
        assertThat(resumo.totalKg()).isEqualByComparingTo("100");
        assertThat(resumo.totalLitros()).isEqualByComparingTo("40");
        assertThat(resumo.totalUnidades()).isEqualByComparingTo("25");
        assertThat(resumo.beneficiariosAtendidos()).isEqualTo(2L);
    }

    /* ---------- apoio ---------- */

    private static Alimento alimento(Long id, String nome, Unidade unidade) {
        Alimento alimento = new Alimento(nome, Categoria.OUTROS, unidade);
        org.springframework.test.util.ReflectionTestUtils.setField(alimento, "id", id);
        return alimento;
    }

    private static Doacao doacaoCom(Alimento alimento, String quantidade, LocalDate validade) {
        Doacao doacao = new Doacao("Doador", HOJE);
        doacao.adicionarItem(new ItemDoacao(alimento, new BigDecimal(quantidade), validade));
        return doacao;
    }

    private static Distribuicao distribuicaoCom(Alimento alimento, String quantidade) {
        Distribuicao distribuicao = new Distribuicao("Familia", HOJE);
        distribuicao.adicionarItem(new ItemDistribuicao(alimento, new BigDecimal(quantidade)));
        return distribuicao;
    }
}
