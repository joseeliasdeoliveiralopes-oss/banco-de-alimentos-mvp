package br.com.bancoalimentos.web;

import br.com.bancoalimentos.service.EstoqueService;
import br.com.bancoalimentos.service.ResumoEstoque;
import br.com.bancoalimentos.service.SaldoAlimento;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Consulta do saldo de estoque e dos alertas de validade. */
@RestController
@RequestMapping("/api/estoque")
public class EstoqueController {

    private final EstoqueService estoqueService;

    public EstoqueController(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @GetMapping
    public List<SaldoAlimento> saldos() {
        return estoqueService.saldos();
    }

    @GetMapping("/alertas")
    public List<SaldoAlimento> alertas() {
        return estoqueService.alertas();
    }

    @GetMapping("/resumo")
    public ResumoEstoque resumo() {
        return estoqueService.resumo();
    }
}
