package org.example.service;

import org.example.model.ItemRankingLeite;
import org.example.repository.MedicaoLeiteRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class RankingLeiteService {
    private final MedicaoLeiteRepository repository = new MedicaoLeiteRepository();

    public List<ItemRankingLeite> gerarRanking(int mes, int ano) {
        if (mes < 1 || mes > 12) throw new IllegalArgumentException("Selecione um mês válido.");
        if (ano < 1900 || ano > 9999) throw new IllegalArgumentException("Selecione um ano válido.");

        List<ItemRankingLeite> ranking = new ArrayList<>();
        List<ItemRankingLeite> resultados = repository.rankingPorPeriodo(mes, ano);
        for (int i = 0; i < resultados.size(); i++) {
            ItemRankingLeite item = resultados.get(i);
            ranking.add(new ItemRankingLeite(i + 1, item.animalId(), item.nomeAnimal(), item.brinco(), item.litros()));
        }
        return List.copyOf(ranking);
    }

    public BigDecimal totalProduzido(List<ItemRankingLeite> ranking) {
        return ranking.stream().map(ItemRankingLeite::litros).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
