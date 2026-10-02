package org.example.service;

import org.example.model.Animal;
import org.example.model.StatusAnimal;
import org.example.repository.AnimalRepository;

import java.util.List;

public class AnimalService {

    private final AnimalRepository animalRepository;

    public AnimalService() {
        this.animalRepository = new AnimalRepository();
    }

    public void cadastrar(Animal animal) {

        normalizarBrinco(animal);

        if (animalRepository.buscarPorNome(animal.getNome()) != null) {
            throw new IllegalArgumentException(
                    "Já existe um animal ativo com esse nome."
            );
        }

        if (animal.getBrinco() != null &&
                !animal.getBrinco().isBlank() &&
                animalRepository.buscarPorBrinco(animal.getBrinco()) != null) {

            throw new IllegalArgumentException(
                    "Já existe um animal ativo com esse brinco."
            );
        }

        animal.setStatus(StatusAnimal.ATIVO);

        animalRepository.salvar(animal);
    }

    public void editar(Animal animal) {

        normalizarBrinco(animal);

        if (animal.getStatus() == StatusAnimal.INATIVO) {
            animal.setBrinco(null);
        }

        if (animal.getBrinco() != null) {

            Animal outroAnimal =
                    animalRepository.buscarPorBrincoExcetoId(
                            animal.getBrinco(),
                            animal.getId()
                    );

            if (outroAnimal != null) {
                throw new IllegalArgumentException(
                        "Já existe outro animal ativo com esse brinco."
                );
            }
        }

        animalRepository.atualizar(animal);
    }

    public Animal buscarPorId(Long id) {
        return animalRepository.buscarPorId(id);
    }

    private void normalizarBrinco(Animal animal) {

        if (animal.getBrinco() != null &&
                animal.getBrinco().isBlank()) {

            animal.setBrinco(null);
        }
    }
    public List<Animal> listarTodos() {
        return animalRepository.listarTodos();
    }
}