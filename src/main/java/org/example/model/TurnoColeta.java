package org.example.model;

public enum TurnoColeta {
    MANHA("Manhã"),
    TARDE("Tarde");

    private final String descricao;

    TurnoColeta(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
