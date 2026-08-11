package br.com.portfolio.domain;

public enum ProjectStatus {
    EM_ANALISE,
    ANALISE_REALIZADA,
    ANALISE_APROVADA,
    INICIADO,
    PLANEJADO,
    EM_ANDAMENTO,
    ENCERRADO,
    CANCELADO;

    public boolean canTransitionTo(ProjectStatus target) {
        if (target == null || target == this || this == CANCELADO) {
            return false;
        }
        if (target == CANCELADO) {
            return true;
        }
        return ordinal() + 1 == target.ordinal() && target != CANCELADO;
    }

    public boolean isActive() {
        return this != ENCERRADO && this != CANCELADO;
    }

    public boolean blocksDeletion() {
        return this == INICIADO || this == EM_ANDAMENTO || this == ENCERRADO;
    }
}

