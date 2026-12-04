package org.example.strategy;

import org.example.model.Animal;
import org.example.model.ApropriacaoCusto;
import org.example.model.Despesa;
import org.example.repository.DespesaRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public final class RateioProporcionalStrategy implements ApropriacaoCustoStrategy {
    private final DespesaRepository repository;

    public RateioProporcionalStrategy(DespesaRepository repository) {
        this.repository = repository;
    }

    @Override public List<ApropriacaoCusto> apropriar(Despesa despesa) {
        List<Animal> vacasAtivas = repository.listarVacasAtivas();
        if (vacasAtivas.isEmpty()) {
            throw new IllegalArgumentException("Não há vacas adultas ativas para receber o rateio.");
        }

        despesa.setAnimal(null);
        BigDecimal parcela = despesa.getValor().divide(BigDecimal.valueOf(vacasAtivas.size()), 2, RoundingMode.DOWN);
        BigDecimal distribuido = BigDecimal.ZERO;
        List<ApropriacaoCusto> apropriacoes = new ArrayList<>(vacasAtivas.size());
        for (int i = 0; i < vacasAtivas.size(); i++) {
            BigDecimal valor = i == vacasAtivas.size() - 1
                    ? despesa.getValor().subtract(distribuido)
                    : parcela;
            distribuido = distribuido.add(valor);
            apropriacoes.add(new ApropriacaoCusto(despesa, vacasAtivas.get(i), valor));
        }
        return apropriacoes;
    }
}
