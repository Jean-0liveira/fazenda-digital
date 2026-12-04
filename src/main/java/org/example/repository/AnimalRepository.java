package org.example.repository;

import jakarta.persistence.EntityManager;
import org.example.config.JpaConfig;
import org.example.model.*;

import java.util.List;

public class AnimalRepository {

    public void salvar(Animal animal) {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            em.getTransaction().begin();
            em.persist(animal);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public Animal buscarPorId(Long id) {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            return em.find(Animal.class, id);
        } finally {
            em.close();
        }
    }

    public Animal buscarPorNome(String nome) {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT a FROM Animal a " +
                                    "WHERE a.nome = :nome " +
                                    "AND a.status = :status",
                            Animal.class
                    )
                    .setParameter("nome", nome)
                    .setParameter("status", StatusAnimal.ATIVO)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        } finally {
            em.close();
        }
    }

    public Animal buscarPorBrinco(String brinco) {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT a FROM Animal a " +
                                    "WHERE a.brinco = :brinco " +
                                    "AND a.status = :status",
                            Animal.class
                    )
                    .setParameter("brinco", brinco)
                    .setParameter("status", StatusAnimal.ATIVO)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        } finally {
            em.close();
        }
    }

    public Animal buscarPorBrincoExcetoId(
            String brinco,
            Long id
    ) {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT a FROM Animal a " +
                                    "WHERE a.brinco = :brinco " +
                                    "AND a.status = :status " +
                                    "AND a.id <> :id",
                            Animal.class
                    )
                    .setParameter("brinco", brinco)
                    .setParameter("status", StatusAnimal.ATIVO)
                    .setParameter("id", id)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        } finally {
            em.close();
        }
    }

    public void atualizar(Animal animal) {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            em.getTransaction().begin();
            em.merge(animal);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public void excluir(Long id) {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            em.getTransaction().begin();

            Animal animal = em.find(Animal.class, id);

            if (animal == null) {
                throw new IllegalArgumentException(
                        "Animal não encontrado."
                );
            }

            em.remove(animal);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Animal> listar(
            String busca,
            boolean mostrarNaoAtivos
    ) {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            String textoBusca = busca == null ? "" : busca.trim();

            String jpql = "SELECT a FROM Animal a " +
                    "WHERE (LOWER(a.nome) LIKE LOWER(:busca) " +
                    "OR LOWER(a.brinco) LIKE LOWER(:busca))";

            if (!mostrarNaoAtivos) {
                jpql += " AND a.status = :statusAtivo";
            }

            jpql += " ORDER BY a.nome";

            var query = em.createQuery(jpql, Animal.class);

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

    public List<Animal> listarVacasEmLactacao() {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT a FROM Animal a " +
                                    "WHERE a.status = :status " +
                                    "AND a.sexo = :sexo " +
                                    "AND a.categoria = :categoria " +
                                    "AND a.statusLactacao = :statusLactacao",
                            Animal.class
                    )
                    .setParameter("status", StatusAnimal.ATIVO)
                    .setParameter("sexo", Sexo.FEMEA)
                    .setParameter("categoria", Categoria.ADULTO)
                    .setParameter("statusLactacao", StatusLactacao.EM_LACTACAO)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Animal> listarVacasAtivas() {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            return em.createQuery(
                    "SELECT a FROM Animal a WHERE a.status = :status AND a.sexo = :sexo " +
                            "AND a.categoria = :categoria ORDER BY a.nome",
                    Animal.class
            ).setParameter("status", StatusAnimal.ATIVO)
             .setParameter("sexo", Sexo.FEMEA)
             .setParameter("categoria", Categoria.ADULTO)
             .getResultList();
        }
    }
}
