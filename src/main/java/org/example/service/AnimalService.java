package org.example.service;

import org.example.model.Animal;
import org.example.model.Categoria;
import org.example.model.Sexo;
import org.example.model.StatusAnimal;
import org.example.model.StatusLactacao;
import org.example.repository.AnimalRepository;

import java.util.List;

public class AnimalService {

    private final AnimalRepository animalRepository = new AnimalRepository();

    public void cadastrar(Animal animal) {
        validarDadosBasicos(animal);
        normalizarBrinco(animal);

        if (animalRepository.buscarPorNome(animal.getNome()) != null) {
            throw new IllegalArgumentException("Já existe um animal ativo com esse nome.");
        }

        if (animal.getBrinco() != null && animalRepository.buscarPorBrinco(animal.getBrinco()) != null) {
            throw new IllegalArgumentException("Já existe um animal ativo com esse brinco.");
        }

        animal.setStatus(StatusAnimal.ATIVO);
        animal.setStatusLactacao(StatusLactacao.NAO_SE_APLICA);
        animalRepository.salvar(animal);
    }

    public void editar(Animal animal) {
        validarDadosBasicos(animal);
        normalizarBrinco(animal);
        validarStatusLactacao(animal);

        if (animal.getStatus() != StatusAnimal.ATIVO) {
            animal.setStatusLactacao(StatusLactacao.NAO_SE_APLICA);
        }

        if (animal.getBrinco() != null) {
            Animal outroAnimal = animalRepository.buscarPorBrincoExcetoId(
                    animal.getBrinco(),
                    animal.getId()
            );
            if (outroAnimal != null) {
                throw new IllegalArgumentException("Já existe outro animal ativo com esse brinco.");
            }
        }

        animalRepository.atualizar(animal);
    }

    public List<Animal> listar(String busca, boolean mostrarNaoAtivos) {
        return animalRepository.listar(busca, mostrarNaoAtivos);
    }

    public Animal buscarPorId(Long id) {
        return animalRepository.buscarPorId(id);
    }

    public void alterarStatus(Animal animal, StatusAnimal novoStatus) {
        if (animal == null || animal.getId() == null) {
            throw new IllegalArgumentException("Selecione um animal válido.");
        }
        if (novoStatus == null) {
            throw new IllegalArgumentException("Selecione o motivo da inativação.");
        }

        Animal existente = animalRepository.buscarPorId(animal.getId());
        if (existente == null) {
            throw new IllegalArgumentException("Animal não encontrado.");
        }

        existente.setStatus(novoStatus);
        if (novoStatus != StatusAnimal.ATIVO) {
            existente.setStatusLactacao(StatusLactacao.NAO_SE_APLICA);
        }
        animalRepository.atualizar(existente);
        animal.setStatus(existente.getStatus());
        animal.setStatusLactacao(existente.getStatusLactacao());
    }

    public void excluir(Animal animal) {
        if (animal == null || animal.getId() == null) {
            throw new IllegalArgumentException("Selecione um animal válido para remover.");
        }
        animalRepository.excluir(animal.getId());
    }

    private void validarDadosBasicos(Animal animal) {
        if (animal == null) {
            throw new IllegalArgumentException("Dados do animal inválidos.");
        }
        if (animal.getNome() == null || animal.getNome().isBlank()) {
            throw new IllegalArgumentException("Informe o nome do animal.");
        }
        if (animal.getCategoria() == null) {
            throw new IllegalArgumentException("Selecione a categoria do animal.");
        }
        if (animal.getSexo() == null) {
            throw new IllegalArgumentException("Selecione o sexo do animal.");
        }
    }

    private void validarStatusLactacao(Animal animal) {
        if (animal.getCategoria() != Categoria.ADULTO || animal.getSexo() != Sexo.FEMEA) {
            animal.setStatusLactacao(StatusLactacao.NAO_SE_APLICA);
            return;
        }

        if (animal.getStatusLactacao() == null) {
            animal.setStatusLactacao(StatusLactacao.NAO_SE_APLICA);
        }
    }

    private void normalizarBrinco(Animal animal) {
        if (animal.getBrinco() != null && animal.getBrinco().isBlank()) {
            animal.setBrinco(null);
        }
    }

    public List<Animal> listarVacasEmLactacao() {
        return animalRepository.listarVacasEmLactacao();
    }

    public void alterarStatusLactacao(Long animalId, StatusLactacao statusLactacao) {
        if (animalId == null || statusLactacao == null || statusLactacao == StatusLactacao.NAO_SE_APLICA) {
            throw new IllegalArgumentException("Selecione um status de lactação válido.");
        }
        Animal animal = animalRepository.buscarPorId(animalId);
        if (animal == null || animal.getStatus() != StatusAnimal.ATIVO
                || animal.getSexo() != Sexo.FEMEA || animal.getCategoria() != Categoria.ADULTO) {
            throw new IllegalArgumentException("Apenas fêmeas adultas ativas podem ser administradas na lactação.");
        }
        animal.setStatusLactacao(statusLactacao);
        animalRepository.atualizar(animal);
    }
}
