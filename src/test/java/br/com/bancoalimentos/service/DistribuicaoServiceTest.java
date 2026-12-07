package br.com.bancoalimentos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.bancoalimentos.domain.Alimento;
import br.com.bancoalimentos.domain.Categoria;
import br.com.bancoalimentos.domain.Distribuicao;
import br.com.bancoalimentos.domain.RegraNegocioException;
import br.com.bancoalimentos.domain.Unidade;
import br.com.bancoalimentos.repository.AlimentoRepository;
import br.com.bancoalimentos.repository.DistribuicaoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Testes unitarios das regras de saida de estoque. */
@ExtendWith(MockitoExtension.class)
@DisplayName("DistribuicaoService")
class DistribuicaoServiceTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 5, 10);

    @Mock
    private DistribuicaoRepository distribuicaoRepository;

    @Mock
    private AlimentoRepository alimentoRepository;

    @Mock
    private EstoqueService estoqueService;

    @InjectMocks
    private DistribuicaoService distribuicaoService;

    @BeforeEach
    void preparar() {
        Alimento arroz = new Alimento("Arroz", Categoria.GRAOS, Unidade.KG);
        lenient().when(alimentoRepository.findById(1L)).thenReturn(Optional.of(arroz));
        lenient().when(distribuicaoRepository.save(any(Distribuicao.class)))
                .thenAnswer(chamada -> chamada.getArgument(0));
    }

    @Test
    @DisplayName("registra entrega dentro do saldo disponivel")
    void registraEntregaDentroDoSaldo() {
        when(estoqueService.saldoDe(1L)).thenReturn(new BigDecimal("50"));

        Distribuicao distribuicao = distribuicaoService.registrar("Familia Souza", HOJE, List.of(
                new DistribuicaoService.ItemEntregue(1L, new BigDecimal("20"))));

        assertThat(distribuicao.getItens()).hasSize(1);
        assertThat(distribuicao.getBeneficiario()).isEqualTo("Familia Souza");
        verify(distribuicaoRepository).save(any(Distribuicao.class));
    }

    @Test
    @DisplayName("permite entregar exatamente todo o saldo restante")
    void permiteEntregarSaldoExato() {
        when(estoqueService.saldoDe(1L)).thenReturn(new BigDecimal("15"));

        Distribuicao distribuicao = distribuicaoService.registrar("Casa de Apoio", HOJE, List.of(
                new DistribuicaoService.ItemEntregue(1L, new BigDecimal("15"))));

        assertThat(distribuicao.getItens().get(0).getQuantidade()).isEqualByComparingTo("15");
    }

    @Test
    @DisplayName("bloqueia entrega acima do saldo e deixa o estoque intacto")
    void bloqueiaEntregaAcimaDoSaldo() {
        when(estoqueService.saldoDe(1L)).thenReturn(new BigDecimal("8"));

        assertThatThrownBy(() -> distribuicaoService.registrar("Familia Souza", HOJE, List.of(
                new DistribuicaoService.ItemEntregue(1L, new BigDecimal("20")))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Saldo insuficiente");

        verify(distribuicaoRepository, never()).save(any());
    }

    @Test
    @DisplayName("recusa entrega sem beneficiario")
    void recusaBeneficiarioEmBranco() {
        assertThatThrownBy(() -> distribuicaoService.registrar("", HOJE, List.of(
                new DistribuicaoService.ItemEntregue(1L, BigDecimal.ONE))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("receber");
    }

    @Test
    @DisplayName("recusa quantidade invalida na entrega")
    void recusaQuantidadeInvalida() {
        assertThatThrownBy(() -> distribuicaoService.registrar("Familia", HOJE, List.of(
                new DistribuicaoService.ItemEntregue(1L, new BigDecimal("-3")))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("maior que zero");
    }
}
