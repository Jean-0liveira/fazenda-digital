package org.example.repository;

import jakarta.persistence.EntityManager;
import org.example.config.JpaConfig;
import org.example.model.Animal;

public class AnimalRepository {

    private final EntityManager entityManager;

    public AnimalRepository() {
        this.entityManager = JpaConfig.getEntityManager();
    }

    public void salvar(Animal animal) {
        entityManager.getTransaction().begin();

        entityManager.persist(animal);

        entityManager.getTransaction().commit();
    }

    public Animal buscarPorNome(String nome) {
        return entityManager
                .createQuery(
                        "SELECT a FROM Animal a WHERE a.nome = :nome",
                        Animal.class
                )
                .setParameter("nome", nome)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public Animal buscarPorBrinco(String brinco) {
        return entityManager
                .createQuery(
                        "SELECT a FROM Animal a WHERE a.brinco = :brinco",
                        Animal.class
                )
                .setParameter("brinco", brinco)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

}