package org.example.service;

import org.example.model.*;
import org.example.repository.DespesaRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DespesaService {
    private final DespesaRepository repository = new DespesaRepository();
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
        List<ApropriacaoCusto> itens = new ArrayList<>();
        if (rateioGeral) {
            List<Animal> vacas = repository.listarVacasAtivas();
            if (vacas.isEmpty()) throw new IllegalArgumentException("Não há vacas adultas ativas para receber o rateio.");
            despesa.setAnimal(null);
            BigDecimal parcela = despesa.getValor().divide(BigDecimal.valueOf(vacas.size()), 2, RoundingMode.DOWN);
            BigDecimal distribuido = BigDecimal.ZERO;
            for (int i = 0; i < vacas.size(); i++) {
                BigDecimal valor = i == vacas.size() - 1 ? despesa.getValor().subtract(distribuido) : parcela;
                distribuido = distribuido.add(valor);
                itens.add(new ApropriacaoCusto(despesa, vacas.get(i), valor));
            }
        } else {
            if (despesa.getAnimal() == null || despesa.getAnimal().getId() == null) throw new IllegalArgumentException("Selecione o animal vinculado à despesa.");
            itens.add(new ApropriacaoCusto(despesa, despesa.getAnimal(), despesa.getValor()));
        }
        repository.salvar(despesa, itens);
    }
}
