package br.com.bancoalimentos.service;

import java.math.BigDecimal;

/**
 * Numeros gerais do banco de alimentos, usados no painel e na leitura por voz.
 *
 * @param alimentosEmEstoque quantidade de alimentos com saldo maior que zero
 * @param totalKg            soma dos saldos medidos em quilos
 * @param totalLitros        soma dos saldos medidos em litros
 * @param totalUnidades      soma dos saldos medidos em unidades
 * @param itensEmAlerta      alimentos vencidos ou proximos do vencimento
 * @param beneficiariosAtendidos distribuicoes registradas ate o momento
 */
public record ResumoEstoque(
        long alimentosEmEstoque,
        BigDecimal totalKg,
        BigDecimal totalLitros,
        BigDecimal totalUnidades,
        long itensEmAlerta,
        long beneficiariosAtendidos) {
}
