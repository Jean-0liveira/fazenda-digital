package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DREItemCusto(String descricao, LocalDate data, BigDecimal valor) { }
