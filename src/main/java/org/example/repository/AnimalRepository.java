package org.example.repository;

import jakarta.persistence.EntityManager;
import org.example.config.JpaConfig;
import org.example.model.Animal;
import org.example.model.StatusAnimal;

import java.util.List;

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
                        "SELECT a FROM Animal a WHERE a.nome = :nome AND a.status = :status",
                        Animal.class
                )
                .setParameter("nome", nome)
                .setParameter("status", StatusAnimal.ATIVO)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public Animal buscarPorBrinco(String brinco) {
        return entityManager
                .createQuery(
                        "SELECT a FROM Animal a WHERE a.brinco = :brinco AND a.status = :status",
                        Animal.class
                )
                .setParameter("brinco", brinco)
                .setParameter("status", StatusAnimal.ATIVO)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public List<Animal> listarTodos() {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT a FROM Animal a",
                    Animal.class
            ).getResultList();
        } finally {
            em.close();
        }
    }


}