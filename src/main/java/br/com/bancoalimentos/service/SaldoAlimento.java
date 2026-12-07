package br.com.bancoalimentos.service;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Saldo consolidado de um alimento em estoque.
 *
 * @param alimentoId          identificador do alimento
 * @param nome                nome exibido do alimento
 * @param categoria           categoria do alimento
 * @param unidade             sigla da unidade de medida
 * @param quantidadeDisponivel saldo apos doacoes e distribuicoes
 * @param proximaValidade     menor validade entre os lotes ainda disponiveis
 * @param situacao            classificacao de risco de perda do lote
 */
public record SaldoAlimento(
        Long alimentoId,
        String nome,
        String categoria,
        String unidade,
        BigDecimal quantidadeDisponivel,
        LocalDate proximaValidade,
        SituacaoValidade situacao) {
}
