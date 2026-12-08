package br.com.bancoalimentos.domain;

/** Violacao de uma regra de negocio do banco de alimentos. */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
