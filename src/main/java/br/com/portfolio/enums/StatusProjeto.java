package br.com.portfolio.enums;

public enum StatusProjeto {
    EM_ANALISE("em análise"),
    ANALISE_REALIZADA("análise realizada"),
    ANALISE_APROVADA("análise aprovada"),
    INICIADO("iniciado"),
    PLANEJADO("planejado"),
    EM_ANDAMENTO("em andamento"),
    ENCERRADO("encerrado"),
    CANCELADO("cancelado");

    private final String descricao;

    StatusProjeto(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean impedeExclusao() {
        return this == INICIADO || this == EM_ANDAMENTO || this == ENCERRADO;
    }

    public boolean finalizado() {
        return this == ENCERRADO || this == CANCELADO;
    }

    public StatusProjeto proximo() {
        return switch (this) {
            case EM_ANALISE -> ANALISE_REALIZADA;
            case ANALISE_REALIZADA -> ANALISE_APROVADA;
            case ANALISE_APROVADA -> INICIADO;
            case INICIADO -> PLANEJADO;
            case PLANEJADO -> EM_ANDAMENTO;
            case EM_ANDAMENTO -> ENCERRADO;
            case ENCERRADO, CANCELADO -> null;
        };
    }
}
