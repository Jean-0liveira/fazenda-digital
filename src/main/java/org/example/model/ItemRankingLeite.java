package org.example.model;

import java.math.BigDecimal;

public record ItemRankingLeite(
        int posicao,
        Long animalId,
        String nomeAnimal,
        String brinco,
        BigDecimal litros) {
}
