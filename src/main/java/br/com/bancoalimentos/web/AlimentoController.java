package br.com.bancoalimentos.web;

import br.com.bancoalimentos.domain.Alimento;
import br.com.bancoalimentos.domain.Categoria;
import br.com.bancoalimentos.domain.Unidade;
import br.com.bancoalimentos.service.AlimentoService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Catalogo de alimentos aceitos pelo banco. */
@RestController
@RequestMapping("/api/alimentos")
public class AlimentoController {

    private final AlimentoService alimentoService;

    public AlimentoController(AlimentoService alimentoService) {
        this.alimentoService = alimentoService;
    }

    @GetMapping
    public List<AlimentoResponse> listar() {
        return alimentoService.listar().stream().map(AlimentoResponse::de).toList();
    }

    @PostMapping
    public ResponseEntity<AlimentoResponse> cadastrar(@Valid @RequestBody NovoAlimentoRequest request) {
        Alimento alimento = alimentoService.cadastrar(request.nome(), request.categoria(), request.unidade());
        return ResponseEntity.status(HttpStatus.CREATED).body(AlimentoResponse.de(alimento));
    }

    /** Dados necessarios para incluir um alimento no catalogo. */
    public record NovoAlimentoRequest(
            @NotBlank(message = "Informe o nome do alimento.") String nome,
            @NotNull(message = "Informe a categoria.") Categoria categoria,
            @NotNull(message = "Informe a unidade.") Unidade unidade) {
    }

    /** Alimento como exibido na API. */
    public record AlimentoResponse(Long id, String nome, String categoria, String unidade) {

        static AlimentoResponse de(Alimento alimento) {
            return new AlimentoResponse(
                    alimento.getId(),
                    alimento.getNome(),
                    alimento.getCategoria().name(),
                    alimento.getUnidade().getSigla());
        }
    }
}
