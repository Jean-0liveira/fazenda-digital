package org.example.strategy;

import org.example.model.ApropriacaoCusto;
import org.example.model.Despesa;

import java.util.List;

public final class CustoDiretoStrategy implements ApropriacaoCustoStrategy {
    @Override public List<ApropriacaoCusto> apropriar(Despesa despesa) {
        if (despesa.getAnimal() == null || despesa.getAnimal().getId() == null) {
            throw new IllegalArgumentException("Selecione o animal vinculado à despesa.");
        }
        return List.of(new ApropriacaoCusto(despesa, despesa.getAnimal(), despesa.getValor()));
    }
}
