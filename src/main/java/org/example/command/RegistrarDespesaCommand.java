package org.example.command;

import org.example.model.Despesa;
import org.example.service.DespesaService;

import java.util.Objects;

public final class RegistrarDespesaCommand implements DespesaCommand {
    private final DespesaService service;
    private final Despesa despesa;
    private final boolean rateioGeral;

    public RegistrarDespesaCommand(DespesaService service, Despesa despesa, boolean rateioGeral) {
        this.service = Objects.requireNonNull(service);
        this.despesa = Objects.requireNonNull(despesa);
        this.rateioGeral = rateioGeral;
    }

    @Override public void executar() {
        service.registrar(despesa, rateioGeral);
    }
}
