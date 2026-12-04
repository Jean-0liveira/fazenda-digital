package org.example.command;

import org.example.service.DespesaService;

import java.util.Objects;

public final class ExcluirDespesaCommand implements DespesaCommand {
    private final DespesaService service;
    private final Long despesaId;

    public ExcluirDespesaCommand(DespesaService service, Long despesaId) {
        this.service = Objects.requireNonNull(service);
        this.despesaId = Objects.requireNonNull(despesaId);
    }

    @Override public void executar() {
        service.excluir(despesaId);
    }
}
