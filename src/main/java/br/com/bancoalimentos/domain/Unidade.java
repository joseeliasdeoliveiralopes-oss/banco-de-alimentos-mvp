package br.com.bancoalimentos.domain;

/** Unidade de medida aceita para itens doados e distribuidos. */
public enum Unidade {
    KG("kg"),
    LITRO("L"),
    UNIDADE("un");

    private final String sigla;

    Unidade(String sigla) {
        this.sigla = sigla;
    }

    public String getSigla() {
        return sigla;
    }
}
