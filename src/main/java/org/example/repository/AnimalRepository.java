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

        try {

            entityManager.persist(animal);

            entityManager.getTransaction().commit();

        } catch (Exception e) {

            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }

            throw e;
        }
    }

    public Animal buscarPorId(Long id) {

        return entityManager.find(
                Animal.class,
                id
        );
    }

    public Animal buscarPorNome(String nome) {

        return entityManager
                .createQuery(
                        "SELECT a FROM Animal a " +
                                "WHERE a.nome = :nome " +
                                "AND a.status = :status",
                        Animal.class
                )
                .setParameter("nome", nome)
                .setParameter(
                        "status",
                        StatusAnimal.ATIVO
                )
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public Animal buscarPorBrinco(String brinco) {

        return entityManager
                .createQuery(
                        "SELECT a FROM Animal a " +
                                "WHERE a.brinco = :brinco " +
                                "AND a.status = :status",
                        Animal.class
                )
                .setParameter("brinco", brinco)
                .setParameter(
                        "status",
                        StatusAnimal.ATIVO
                )
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public Animal buscarPorBrincoExcetoId(
            String brinco,
            Long id
    ) {

        return entityManager
                .createQuery(
                        "SELECT a FROM Animal a " +
                                "WHERE a.brinco = :brinco " +
                                "AND a.status = :status " +
                                "AND a.id <> :id",
                        Animal.class
                )
                .setParameter("brinco", brinco)
                .setParameter(
                        "status",
                        StatusAnimal.ATIVO
                )
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public void atualizar(Animal animal) {

        entityManager.getTransaction().begin();

        try {

            entityManager.merge(animal);

            entityManager.getTransaction().commit();

        } catch (Exception e) {

            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }

            throw e;
        }
    }

    public void excluir(Long id) {

        entityManager.getTransaction().begin();

        try {

            Animal animal = entityManager.find(
                    Animal.class,
                    id
            );

            if (animal == null) {
                throw new IllegalArgumentException(
                        "Animal não encontrado."
                );
            }

            entityManager.remove(animal);

            entityManager.getTransaction().commit();

        } catch (Exception e) {

            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }

            throw e;
        }
    }

    public List<Animal> listar(
            String busca,
            boolean mostrarNaoAtivos
    ) {

        EntityManager em =
                JpaConfig.getEntityManager();

        try {

            String textoBusca =
                    busca == null
                            ? ""
                            : busca.trim();

            String jpql =
                    "SELECT a FROM Animal a " +
                            "WHERE (" +
                            "LOWER(a.nome) LIKE LOWER(:busca) " +
                            "OR LOWER(COALESCE(a.brinco, '')) " +
                            "LIKE LOWER(:busca)" +
                            ")";

            if (!mostrarNaoAtivos) {

                jpql +=
                        " AND a.status = :statusAtivo";
            }

            jpql += " ORDER BY a.nome";

            var query = em.createQuery(
                    jpql,
                    Animal.class
            );

            query.setParameter(
                    "busca",
                    "%" + textoBusca + "%"
            );

            if (!mostrarNaoAtivos) {

                query.setParameter(
                        "statusAtivo",
                        StatusAnimal.ATIVO
                );
            }

            return query.getResultList();

        } finally {

            em.close();
        }
    }
}