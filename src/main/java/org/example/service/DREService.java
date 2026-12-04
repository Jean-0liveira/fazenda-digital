package org.example.service;

import org.example.model.Animal;
import org.example.model.DREIndividual;
import org.example.model.DREItemCusto;
import org.example.model.ApropriacaoCusto;
import org.example.repository.AnimalRepository;
import org.example.repository.ColetaTanqueRepository;
import org.example.repository.ConfiguracaoRepository;
import org.example.repository.DespesaRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;

public class DREService {
    private final AnimalRepository animalRepository = new AnimalRepository();
    private final ColetaTanqueRepository coletaRepository = new ColetaTanqueRepository();
    private final ConfiguracaoRepository configuracaoRepository = new ConfiguracaoRepository();
    private final DespesaRepository despesaRepository = new DespesaRepository();

    public List<Animal> listarVacasAtivas() {
        return animalRepository.listarVacasAtivas();
    }

    public DREIndividual gerar(Long animalId, int mes, int ano) {
        if (animalId == null) throw new IllegalArgumentException("Selecione uma vaca.");
        YearMonth periodo;
        try {
            periodo = YearMonth.of(ano, mes);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Selecione um mês e ano válidos.");
        }

        Animal animal = animalRepository.buscarPorId(animalId);
        if (animal == null) throw new IllegalArgumentException("A vaca selecionada não foi encontrada.");

        var inicio = periodo.atDay(1);
        var fim = periodo.atEndOfMonth();
        BigDecimal litros = coletaRepository.somarLitrosPorAnimal(animalId, inicio, fim);
        BigDecimal preco = configuracaoRepository.buscarPrecoPorLitro().setScale(2, RoundingMode.HALF_UP);
        BigDecimal receita = litros.multiply(preco).setScale(2, RoundingMode.HALF_UP);
        List<ApropriacaoCusto> itensDiretos = despesaRepository.listarCustosApropriados(animalId, inicio, fim, false);
        List<ApropriacaoCusto> itensRateados = despesaRepository.listarCustosApropriados(animalId, inicio, fim, true);
        BigDecimal custosDiretos = somar(itensDiretos);
        BigDecimal custosRateados = somar(itensRateados);
        BigDecimal custosTotais = custosDiretos.add(custosRateados).setScale(2, RoundingMode.HALF_UP);
        BigDecimal margem = receita.subtract(custosTotais).setScale(2, RoundingMode.HALF_UP);

        return new DREIndividual(animal, periodo, litros, preco, receita, custosDiretos,
                custosRateados, custosTotais, margem, mapear(itensDiretos), mapear(itensRateados));
    }

    private BigDecimal somar(List<ApropriacaoCusto> itens) {
        return itens.stream().map(ApropriacaoCusto::getValor).reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private List<DREItemCusto> mapear(List<ApropriacaoCusto> itens) {
        return itens.stream().map(item -> new DREItemCusto(
                item.getDespesa().getDescricao() == null ? item.getDespesa().getCategoria() : item.getDespesa().getDescricao(),
                item.getDespesa().getDataLancamento(), item.getValor())).toList();
    }
}
