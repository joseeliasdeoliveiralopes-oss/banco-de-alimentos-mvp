package br.com.bancoalimentos;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Garante que o contexto da aplicacao sobe com todos os beans ligados. */
@SpringBootTest
@ActiveProfiles("test")
class ApplicationTest {

    @Test
    @DisplayName("contexto do Spring sobe sem erros")
    void contextoCarrega() {
        // falha automaticamente caso algum bean nao possa ser criado
    }
}
