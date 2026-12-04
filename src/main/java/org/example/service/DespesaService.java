package org.example.service;

import org.example.model.*;
import org.example.repository.DespesaRepository;
import org.example.strategy.ApropriacaoCustoStrategy;
import org.example.strategy.CustoDiretoStrategy;
import org.example.strategy.RateioProporcionalStrategy;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class DespesaService {
    private final DespesaRepository repository;
    private final ApropriacaoCustoStrategy custoDiretoStrategy;
    private final ApropriacaoCustoStrategy rateioStrategy;

    public DespesaService() {
        this(new DespesaRepository());
    }

    public DespesaService(DespesaRepository repository) {
        this.repository = Objects.requireNonNull(repository);
        this.custoDiretoStrategy = new CustoDiretoStrategy();
        this.rateioStrategy = new RateioProporcionalStrategy(repository);
    }

    public List<Animal> listarAnimaisAtivos() { return repository.listarAnimaisAtivos(); }
    public List<Animal> listarVacasAtivas() { return repository.listarVacasAtivas(); }
    public List<Despesa> listarHistorico(String categoria, LocalDate inicio, LocalDate fim, String atribuicao, String busca) {
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            throw new IllegalArgumentException("A data inicial deve ser anterior ou igual à data final.");
        }
        return repository.listarHistorico(categoria, inicio, fim, atribuicao, busca);
    }

    public void excluir(Long despesaId) {
        if (despesaId == null) throw new IllegalArgumentException("A despesa selecionada é inválida.");
        repository.excluir(despesaId);
    }

    public void registrar(Despesa despesa, boolean rateioGeral) {
        if (despesa == null || despesa.getDataLancamento() == null) throw new IllegalArgumentException("Informe a data da despesa.");
        if (despesa.getDescricao() == null || despesa.getDescricao().isBlank()) throw new IllegalArgumentException("Informe a descrição da despesa.");
        if (despesa.getCategoria() == null || despesa.getCategoria().isBlank()) throw new IllegalArgumentException("Selecione a categoria da despesa.");
        if (despesa.getValor() == null || despesa.getValor().compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Informe um valor maior que zero.");
        despesa.setValor(despesa.getValor().setScale(2, RoundingMode.HALF_UP));
        despesa.setRateioGeral(rateioGeral);
        ApropriacaoCustoStrategy estrategia = rateioGeral ? rateioStrategy : custoDiretoStrategy;
        List<ApropriacaoCusto> itens = estrategia.apropriar(despesa);
        repository.salvar(despesa, itens);
    }
}
