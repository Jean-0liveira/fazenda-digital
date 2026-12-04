package org.example.service;

import org.example.model.Animal;
import org.example.model.MedicaoLeite;
import org.example.model.Sexo;
import org.example.model.StatusAnimal;
import org.example.model.StatusLactacao;
import org.example.repository.AnimalRepository;
import org.example.repository.MedicaoLeiteRepository;
import org.example.repository.ColetaTanqueRepository;
import org.example.model.ColetaTanque;
import org.example.model.Categoria;

import java.math.BigDecimal;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.time.YearMonth;
import java.time.LocalDate;

public class MedicaoLeiteService {
    private final MedicaoLeiteRepository medicaoRepository = new MedicaoLeiteRepository();
    private final AnimalRepository animalRepository = new AnimalRepository();
    private final ColetaTanqueRepository coletaRepository = new ColetaTanqueRepository();

    public List<MedicaoLeite> listar(int mes, int ano) {
        validarPeriodo(mes, ano);
        LocalDate inicio = YearMonth.of(ano, mes).atDay(1);
        LocalDate fim = YearMonth.of(ano, mes).atEndOfMonth();
        return agregar(coletaRepository.listarPorPeriodo(inicio, fim), mes, ano);
    }

    public List<MedicaoLeite> historico(Long animalId) {
        if (animalId == null) {
            throw new IllegalArgumentException("Selecione um animal.");
        }
        List<ColetaTanque> coletas = coletaRepository.listarPorPeriodo(
                LocalDate.of(2000, 1, 1), LocalDate.of(2200, 12, 31));
        Map<YearMonth, BigDecimal> totais = new java.util.TreeMap<>();
        for (ColetaTanque coleta : coletas) {
            if (coleta.getAnimal() != null && animalId.equals(coleta.getAnimal().getId())) {
                YearMonth periodo = YearMonth.from(coleta.getDataColeta());
                totais.merge(periodo, coleta.getLitrosDia(), BigDecimal::add);
            }
        }
        return totais.entrySet().stream().map(entry -> {
            MedicaoLeite medicao = new MedicaoLeite();
            medicao.setAnimal(animalRepository.buscarPorId(animalId));
            medicao.setMes(entry.getKey().getMonthValue());
            medicao.setAno(entry.getKey().getYear());
            medicao.setLitros(entry.getValue());
            return medicao;
        }).toList();
    }

    public long contar(int mes, int ano) {
        validarPeriodo(mes, ano);
        return listar(mes, ano).size();
    }

    public void registrar(Long animalId, int mes, int ano, BigDecimal litros) {
        throw new UnsupportedOperationException("A medição mensal é calculada automaticamente pelas coletas diárias.");
        /*
        validarPeriodo(mes, ano);

        if (animalId == null) {
            throw new IllegalArgumentException("Selecione uma vaca.");
        }
        if (litros == null || litros.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("A quantidade de litros deve ser maior que zero.");
        }

        Animal animal = animalRepository.buscarPorId(animalId);

        if (animal == null) {
            throw new IllegalArgumentException("Animal não encontrado.");
        }
        if (animal.getStatus() != StatusAnimal.ATIVO) {
            throw new IllegalArgumentException("Só é possível medir animais ativos.");
        }
        if (animal.getSexo() != Sexo.FEMEA) {
            throw new IllegalArgumentException("A medição só pode ser registrada para animais fêmeas.");

        }

        if (animal.getCategoria() != Categoria.ADULTO) {
            throw new IllegalArgumentException(
                    "A medição só pode ser registrada para fêmeas adultas."
            );
        }

        if (animal.getStatusLactacao() != StatusLactacao.EM_LACTACAO) {
            throw new IllegalArgumentException("A medição só pode ser registrada para fêmeas em lactação.");
        }
        if (medicaoRepository.buscar(animalId, mes, ano).isPresent()) {
            throw new IllegalArgumentException("Já existe uma medição para esse animal nesse mês e ano.");
        }

        MedicaoLeite medicao = new MedicaoLeite();
        medicao.setAnimal(animal);
        medicao.setMes(mes);
        medicao.setAno(ano);
        medicao.setLitros(litros);
        medicaoRepository.salvarEEncerrarLactacao(medicao);
        */
    }

    public void excluir(Long id) {
        throw new UnsupportedOperationException("A medição mensal é calculada automaticamente pelas coletas diárias.");
    }

    private List<MedicaoLeite> agregar(List<ColetaTanque> coletas, int mes, int ano) {
        Map<Long, MedicaoLeite> totais = new LinkedHashMap<>();
        for (ColetaTanque coleta : coletas) {
            Animal animal = coleta.getAnimal();
            if (animal == null) continue;
            MedicaoLeite medicao = totais.computeIfAbsent(animal.getId(), id -> {
                MedicaoLeite nova = new MedicaoLeite();
                nova.setAnimal(animal);
                nova.setMes(mes);
                nova.setAno(ano);
                nova.setLitros(BigDecimal.ZERO);
                return nova;
            });
            medicao.setLitros(medicao.getLitros().add(coleta.getLitrosDia()));
        }
        return totais.values().stream()
                .sorted(java.util.Comparator.comparing(m -> m.getAnimal().getNome(), String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private void validarPeriodo(int mes, int ano) {
        if (mes < 1 || mes > 12) {
            throw new IllegalArgumentException("Selecione um mês válido.");
        }
        if (ano < 2000 || ano > 2200) {
            throw new IllegalArgumentException("Informe um ano válido.");
        }
    }
}
