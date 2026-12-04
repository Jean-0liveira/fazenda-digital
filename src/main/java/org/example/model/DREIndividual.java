package org.example.model;

import java.math.BigDecimal;
import java.time.YearMonth;

public record DREIndividual(
        Animal animal,
        YearMonth periodo,
        BigDecimal litrosProduzidos,
        BigDecimal precoPorLitro,
        BigDecimal receita,
        BigDecimal custosDiretos,
        BigDecimal custosRateados,
        BigDecimal custosTotais,
        BigDecimal margemLiquida
) {
    public boolean isPrejuizo() {
        return margemLiquida.compareTo(BigDecimal.ZERO) < 0;
    }
}
