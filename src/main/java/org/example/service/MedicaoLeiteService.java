package org.example.service;

import org.example.model.Animal;
import org.example.model.MedicaoLeite;
import org.example.model.Sexo;
import org.example.model.StatusAnimal;
import org.example.model.StatusLactacao;
import org.example.repository.AnimalRepository;
import org.example.repository.MedicaoLeiteRepository;
import org.example.model.Categoria;

import java.math.BigDecimal;
import java.util.List;

public class MedicaoLeiteService {
    private final MedicaoLeiteRepository medicaoRepository = new MedicaoLeiteRepository();
    private final AnimalRepository animalRepository = new AnimalRepository();

    public List<MedicaoLeite> listar(int mes, int ano) {
        validarPeriodo(mes, ano);
        return medicaoRepository.listarPorMesAno(mes, ano);
    }

    public List<MedicaoLeite> historico(Long animalId) {
        if (animalId == null) {
            throw new IllegalArgumentException("Selecione um animal.");
        }
        return medicaoRepository.listarPorAnimal(animalId);
    }

    public long contar(int mes, int ano) {
        validarPeriodo(mes, ano);
        return medicaoRepository.contarPorMesAno(mes, ano);
    }

    public void registrar(Long animalId, int mes, int ano, BigDecimal litros) {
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
    }

    public void excluir(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Medição inválida.");
        }
        medicaoRepository.excluir(id);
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
