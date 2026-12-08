package br.com.bancoalimentos.service;

/** Classificacao de risco de perda de um lote em estoque. */
public enum SituacaoValidade {
    /** Lote ja passou da data de validade. */
    VENCIDO,
    /** Vence em ate 7 dias. */
    CRITICO,
    /** Vence em ate 30 dias. */
    ATENCAO,
    /** Sem risco imediato de perda. */
    OK
}
