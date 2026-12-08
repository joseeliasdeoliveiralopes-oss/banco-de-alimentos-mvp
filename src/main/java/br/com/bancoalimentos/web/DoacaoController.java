package br.com.bancoalimentos.web;

import br.com.bancoalimentos.domain.Doacao;
import br.com.bancoalimentos.service.DoacaoService;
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

/** Recebimento de doacoes no balcao do banco de alimentos. */
@RestController
@RequestMapping("/api/doacoes")
public class DoacaoController {

    private final DoacaoService doacaoService;

    public DoacaoController(DoacaoService doacaoService) {
        this.doacaoService = doacaoService;
    }

    @GetMapping
    public List<DoacaoResponse> listar() {
        return doacaoService.listar().stream().map(DoacaoResponse::de).toList();
    }

    @PostMapping
    public ResponseEntity<DoacaoResponse> registrar(@Valid @RequestBody NovaDoacaoRequest request) {
        Doacao doacao = doacaoService.registrar(
                request.nomeDoador(),
                request.dataRecebimento(),
                request.itens().stream()
                        .map(item -> new DoacaoService.ItemRecebido(
                                item.alimentoId(), item.quantidade(), item.validade()))
                        .toList());
        return ResponseEntity.status(HttpStatus.CREATED).body(DoacaoResponse.de(doacao));
    }

    /** Doacao informada pela equipe de recebimento. */
    public record NovaDoacaoRequest(
            @NotBlank(message = "Informe o nome do doador.") String nomeDoador,
            LocalDate dataRecebimento,
            @NotEmpty(message = "A doacao precisa ter ao menos um item.") List<ItemRequest> itens) {
    }

    /** Item de uma doacao. */
    public record ItemRequest(
            @NotNull(message = "Informe o alimento.") Long alimentoId,
            @NotNull(message = "Informe a quantidade.") BigDecimal quantidade,
            LocalDate validade) {
    }

    /** Doacao como exibida na API. */
    public record DoacaoResponse(Long id, String nomeDoador, LocalDate dataRecebimento, List<ItemResponse> itens) {

        static DoacaoResponse de(Doacao doacao) {
            return new DoacaoResponse(
                    doacao.getId(),
                    doacao.getNomeDoador(),
                    doacao.getDataRecebimento(),
                    doacao.getItens().stream()
                            .map(item -> new ItemResponse(
                                    item.getAlimento().getId(),
                                    item.getAlimento().getNome(),
                                    item.getQuantidade(),
                                    item.getAlimento().getUnidade().getSigla(),
                                    item.getValidade()))
                            .toList());
        }
    }

    /** Item de doacao como exibido na API. */
    public record ItemResponse(
            Long alimentoId, String alimento, BigDecimal quantidade, String unidade, LocalDate validade) {
    }
}
