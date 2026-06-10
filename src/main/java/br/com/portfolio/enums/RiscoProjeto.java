package br.com.portfolio.enums;

public enum RiscoProjeto {
    BAIXO("baixo risco"),
    MEDIO("médio risco"),
    ALTO("alto risco");

    private final String descricao;

    RiscoProjeto(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
