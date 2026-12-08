package br.com.bancoalimentos.web;

import br.com.bancoalimentos.domain.Distribuicao;
import br.com.bancoalimentos.service.DistribuicaoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Entrega de cestas para familias e organizacoes parceiras. */
@RestController
@RequestMapping("/api/distribuicoes")
public class DistribuicaoController {

    private final DistribuicaoService distribuicaoService;

    public DistribuicaoController(DistribuicaoService distribuicaoService) {
        this.distribuicaoService = distribuicaoService;
    }

    @GetMapping
    public List<DistribuicaoResponse> listar() {
        return distribuicaoService.listar().stream().map(DistribuicaoResponse::de).toList();
    }

    @PostMapping
    public ResponseEntity<DistribuicaoResponse> registrar(@Valid @RequestBody NovaDistribuicaoRequest request) {
        Distribuicao distribuicao = distribuicaoService.registrar(
                request.beneficiario(),
                request.data(),
                request.itens().stream()
                        .map(item -> new DistribuicaoService.ItemEntregue(item.alimentoId(), item.quantidade()))
                        .toList());
        return ResponseEntity.status(HttpStatus.CREATED).body(DistribuicaoResponse.de(distribuicao));
    }

    /** Distribuicao informada pela equipe de entrega. */
    public record NovaDistribuicaoRequest(
            @NotBlank(message = "Informe quem vai receber a cesta.") String beneficiario,
            LocalDate data,
            @NotEmpty(message = "A distribuicao precisa ter ao menos um item.") List<ItemRequest> itens) {
    }

    /** Item de uma distribuicao. */
    public record ItemRequest(
            @NotNull(message = "Informe o alimento.") Long alimentoId,
            @NotNull(message = "Informe a quantidade.") BigDecimal quantidade) {
    }

    /** Distribuicao como exibida na API. */
    public record DistribuicaoResponse(
            Long id, String beneficiario, LocalDate data, List<ItemResponse> itens) {

        static DistribuicaoResponse de(Distribuicao distribuicao) {
            return new DistribuicaoResponse(
                    distribuicao.getId(),
                    distribuicao.getBeneficiario(),
                    distribuicao.getData(),
                    distribuicao.getItens().stream()
                            .map(item -> new ItemResponse(
                                    item.getAlimento().getId(),
                                    item.getAlimento().getNome(),
                                    item.getQuantidade(),
                                    item.getAlimento().getUnidade().getSigla()))
                            .toList());
        }
    }

    /** Item de distribuicao como exibido na API. */
    public record ItemResponse(Long alimentoId, String alimento, BigDecimal quantidade, String unidade) {
    }
}
