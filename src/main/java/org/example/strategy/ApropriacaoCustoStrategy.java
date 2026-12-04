package org.example.strategy;

import org.example.model.ApropriacaoCusto;
import org.example.model.Despesa;

import java.util.List;

public interface ApropriacaoCustoStrategy {
    List<ApropriacaoCusto> apropriar(Despesa despesa);
}
