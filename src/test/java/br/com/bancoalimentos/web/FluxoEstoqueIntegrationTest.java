package br.com.bancoalimentos.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Teste de integracao do fluxo completo: catalogo, doacao, estoque e entrega,
 * passando por controller, servico, repositorio e banco H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("Fluxo de doacao, estoque e entrega")
class FluxoEstoqueIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper json;

    @Test
    @DisplayName("doacao entra no estoque e a entrega reduz o saldo")
    void doacaoEntregaEstoque() throws Exception {
        long arroz = cadastrarAlimento("Arroz tipo 1", "GRAOS", "KG");

        mockMvc.perform(post("/api/doacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(doacao("Mercado Central", arroz, "120",
                                LocalDate.now().plusMonths(8))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.itens[0].quantidade").value(120));

        mockMvc.perform(get("/api/estoque"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].quantidadeDisponivel").value(120))
                .andExpect(jsonPath("$[0].situacao").value("OK"));

        mockMvc.perform(post("/api/distribuicoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entrega("Familia Souza", arroz, "45")))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/estoque"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].quantidadeDisponivel").value(75));
    }

    @Test
    @DisplayName("recusa doacao de lote vencido com mensagem de negocio")
    void recusaLoteVencido() throws Exception {
        long leite = cadastrarAlimento("Leite integral", "LATICINIOS", "LITRO");

        mockMvc.perform(post("/api/doacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(doacao("Doador", leite, "10",
                                LocalDate.now().minusDays(2))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value(org.hamcrest.Matchers.containsString("vencido")));
    }

    @Test
    @DisplayName("bloqueia entrega acima do saldo disponivel")
    void bloqueiaEntregaAcimaDoSaldo() throws Exception {
        long feijao = cadastrarAlimento("Feijao carioca", "GRAOS", "KG");

        mockMvc.perform(post("/api/doacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(doacao("Paroquia", feijao, "10",
                                LocalDate.now().plusMonths(5))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/distribuicoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entrega("Casa de Apoio", feijao, "25")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value(org.hamcrest.Matchers.containsString("Saldo insuficiente")));
    }

    @Test
    @DisplayName("lote proximo do vencimento aparece nos alertas")
    void loteProximoDoVencimentoViraAlerta() throws Exception {
        long iogurte = cadastrarAlimento("Iogurte natural", "LATICINIOS", "UNIDADE");

        mockMvc.perform(post("/api/doacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(doacao("Laticinios Vale", iogurte, "60",
                                LocalDate.now().plusDays(3))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/estoque/alertas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Iogurte natural"))
                .andExpect(jsonPath("$[0].situacao").value("CRITICO"));
    }

    @Test
    @DisplayName("resumo soma os totais por unidade para o painel e a leitura por voz")
    void resumoConsolidaTotais() throws Exception {
        long arroz = cadastrarAlimento("Arroz parboilizado", "GRAOS", "KG");
        long suco = cadastrarAlimento("Suco de uva", "BEBIDAS", "LITRO");

        mockMvc.perform(post("/api/doacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(doacao("Doador", arroz, "80",
                                LocalDate.now().plusMonths(10))))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/doacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(doacao("Doador", suco, "35",
                                LocalDate.now().plusMonths(3))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/estoque/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alimentosEmEstoque").value(2))
                .andExpect(jsonPath("$.totalKg").value(80))
                .andExpect(jsonPath("$.totalLitros").value(35));
    }

    @Test
    @DisplayName("devolve erro de validacao quando o formulario chega incompleto")
    void validaCamposObrigatorios() throws Exception {
        mockMvc.perform(post("/api/doacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomeDoador\":\"\",\"itens\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes").isArray());
    }

    /* ---------- apoio ---------- */

    private long cadastrarAlimento(String nome, String categoria, String unidade) throws Exception {
        String corpo = mockMvc.perform(post("/api/alimentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"%s","categoria":"%s","unidade":"%s"}
                                """.formatted(nome, categoria, unidade)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long id = json.readTree(corpo).get("id").asLong();
        assertThat(id).isPositive();
        return id;
    }

    private String doacao(String doador, long alimentoId, String quantidade, LocalDate validade) {
        return """
                {"nomeDoador":"%s","dataRecebimento":"%s","itens":[{"alimentoId":%d,"quantidade":%s,"validade":"%s"}]}
                """.formatted(doador, LocalDate.now(), alimentoId, quantidade, validade);
    }

    private String entrega(String beneficiario, long alimentoId, String quantidade) {
        return """
                {"beneficiario":"%s","data":"%s","itens":[{"alimentoId":%d,"quantidade":%s}]}
                """.formatted(beneficiario, LocalDate.now(), alimentoId, quantidade);
    }
}
