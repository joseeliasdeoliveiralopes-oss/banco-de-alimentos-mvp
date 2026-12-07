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
import br.com.bancoalimentos.domain.Doacao;
import br.com.bancoalimentos.domain.RegraNegocioException;
import br.com.bancoalimentos.domain.Unidade;
import br.com.bancoalimentos.repository.AlimentoRepository;
import br.com.bancoalimentos.repository.DoacaoRepository;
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

/** Testes unitarios das regras de recebimento de doacoes. */
@ExtendWith(MockitoExtension.class)
@DisplayName("DoacaoService")
class DoacaoServiceTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 5, 10);

    @Mock
    private DoacaoRepository doacaoRepository;

    @Mock
    private AlimentoRepository alimentoRepository;

    @InjectMocks
    private DoacaoService doacaoService;

    private Alimento arroz;

    @BeforeEach
    void preparar() {
        arroz = new Alimento("Arroz", Categoria.GRAOS, Unidade.KG);
        lenient().when(alimentoRepository.findById(1L)).thenReturn(Optional.of(arroz));
        lenient().when(doacaoRepository.save(any(Doacao.class))).thenAnswer(chamada -> chamada.getArgument(0));
    }

    @Test
    @DisplayName("registra doacao valida com os itens informados")
    void registraDoacaoValida() {
        Doacao doacao = doacaoService.registrar("Supermercado Bom Preco", HOJE, List.of(
                new DoacaoService.ItemRecebido(1L, new BigDecimal("30"), HOJE.plusMonths(6))));

        assertThat(doacao.getNomeDoador()).isEqualTo("Supermercado Bom Preco");
        assertThat(doacao.getItens()).hasSize(1);
        assertThat(doacao.getItens().get(0).getQuantidade()).isEqualByComparingTo("30");
        verify(doacaoRepository).save(any(Doacao.class));
    }

    @Test
    @DisplayName("recusa lote com validade anterior ao recebimento")
    void recusaLoteVencido() {
        assertThatThrownBy(() -> doacaoService.registrar("Doador", HOJE, List.of(
                new DoacaoService.ItemRecebido(1L, new BigDecimal("10"), HOJE.minusDays(1)))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("vencido");

        verify(doacaoRepository, never()).save(any());
    }

    @Test
    @DisplayName("recusa quantidade zerada ou negativa")
    void recusaQuantidadeInvalida() {
        assertThatThrownBy(() -> doacaoService.registrar("Doador", HOJE, List.of(
                new DoacaoService.ItemRecebido(1L, BigDecimal.ZERO, HOJE.plusMonths(1)))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("maior que zero");
    }

    @Test
    @DisplayName("recusa doacao sem itens")
    void recusaDoacaoSemItens() {
        assertThatThrownBy(() -> doacaoService.registrar("Doador", HOJE, List.of()))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("ao menos um item");
    }

    @Test
    @DisplayName("recusa doacao sem identificacao do doador")
    void recusaDoadorEmBranco() {
        assertThatThrownBy(() -> doacaoService.registrar("   ", HOJE, List.of(
                new DoacaoService.ItemRecebido(1L, BigDecimal.TEN, null))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("nome do doador");
    }

    @Test
    @DisplayName("recusa alimento que nao esta no catalogo")
    void recusaAlimentoDesconhecido() {
        when(alimentoRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> doacaoService.registrar("Doador", HOJE, List.of(
                new DoacaoService.ItemRecebido(404L, BigDecimal.TEN, null))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("catalogo");
    }

    @Test
    @DisplayName("aceita item sem validade, como produtos de higiene")
    void aceitaItemSemValidade() {
        Doacao doacao = doacaoService.registrar("Campanha", HOJE, List.of(
                new DoacaoService.ItemRecebido(1L, new BigDecimal("12"), null)));

        assertThat(doacao.getItens().get(0).getValidade()).isNull();
    }
}
