package br.com.bancoalimentos.config;

import br.com.bancoalimentos.domain.Categoria;
import br.com.bancoalimentos.domain.Unidade;
import br.com.bancoalimentos.service.AlimentoService;
import br.com.bancoalimentos.service.DistribuicaoService;
import br.com.bancoalimentos.service.DoacaoService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Carga de demonstracao do MVP.
 *
 * <p>Fica fora do perfil de teste para que os testes de integracao partam
 * sempre de um banco vazio e deterministico.</p>
 */
@Configuration
@Profile("!test")
public class CargaInicial {

    @Bean
    CommandLineRunner popular(AlimentoService alimentoService,
                              DoacaoService doacaoService,
                              DistribuicaoService distribuicaoService) {
        return argumentos -> {
            if (!alimentoService.listar().isEmpty()) {
                return;
            }

            var arroz = alimentoService.cadastrar("Arroz tipo 1", Categoria.GRAOS, Unidade.KG);
            var feijao = alimentoService.cadastrar("Feijao carioca", Categoria.GRAOS, Unidade.KG);
            var leite = alimentoService.cadastrar("Leite integral", Categoria.LATICINIOS, Unidade.LITRO);
            var oleo = alimentoService.cadastrar("Oleo de soja", Categoria.OUTROS, Unidade.UNIDADE);
            var sabonete = alimentoService.cadastrar("Sabonete", Categoria.HIGIENE, Unidade.UNIDADE);

            LocalDate hoje = LocalDate.now();

            doacaoService.registrar("Supermercado Bom Preco", hoje.minusDays(6), List.of(
                    new DoacaoService.ItemRecebido(arroz.getId(), new BigDecimal("180"), hoje.plusMonths(8)),
                    new DoacaoService.ItemRecebido(feijao.getId(), new BigDecimal("120"), hoje.plusMonths(6))));

            doacaoService.registrar("Paroquia Sao Judas", hoje.minusDays(3), List.of(
                    new DoacaoService.ItemRecebido(leite.getId(), new BigDecimal("90"), hoje.plusDays(5)),
                    new DoacaoService.ItemRecebido(oleo.getId(), new BigDecimal("60"), hoje.plusMonths(4))));

            doacaoService.registrar("Campanha Natal Solidario", hoje.minusDays(1), List.of(
                    new DoacaoService.ItemRecebido(sabonete.getId(), new BigDecimal("150"), null),
                    new DoacaoService.ItemRecebido(arroz.getId(), new BigDecimal("45"), hoje.plusDays(20))));

            distribuicaoService.registrar("Familia Souza", hoje.minusDays(2), List.of(
                    new DistribuicaoService.ItemEntregue(arroz.getId(), new BigDecimal("10")),
                    new DistribuicaoService.ItemEntregue(feijao.getId(), new BigDecimal("8"))));

            distribuicaoService.registrar("Casa de Apoio Vila Nova", hoje, List.of(
                    new DistribuicaoService.ItemEntregue(leite.getId(), new BigDecimal("24")),
                    new DistribuicaoService.ItemEntregue(sabonete.getId(), new BigDecimal("30"))));
        };
    }
}
