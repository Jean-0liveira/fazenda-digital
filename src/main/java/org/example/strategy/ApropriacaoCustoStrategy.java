package org.example.strategy;

import org.example.model.ApropriacaoCusto;
import org.example.model.Despesa;

import java.util.List;

/** Defines how a recorded expense is assigned to one or more animals. */
public interface ApropriacaoCustoStrategy {
    List<ApropriacaoCusto> apropriar(Despesa despesa);
}
