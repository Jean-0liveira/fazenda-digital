package org.example.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.example.config.JpaConfig;
import org.example.model.MedicaoLeite;
import org.example.model.Animal;
import org.example.model.StatusLactacao;

import java.util.List;
import java.util.Optional;

public class MedicaoLeiteRepository {
    public void salvar(MedicaoLeite medicao) {
        EntityManager em = JpaConfig.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(medicao);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void salvarEEncerrarLactacao(MedicaoLeite medicao) {
        EntityManager em = JpaConfig.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Animal animal = em.find(Animal.class, medicao.getAnimal().getId());
            if (animal == null) {
                throw new IllegalArgumentException("Animal não encontrado.");
            }
            medicao.setAnimal(animal);
            em.persist(medicao);
            animal.setStatusLactacao(StatusLactacao.SECA);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void atualizar(MedicaoLeite medicao) {
        EntityManager em = JpaConfig.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(medicao);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<MedicaoLeite> listarPorMesAno(int mes, int ano) {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            return em.createQuery(
                "SELECT m FROM MedicaoLeite m JOIN FETCH m.animal WHERE m.mes = :mes AND m.ano = :ano ORDER BY m.animal.nome",
                MedicaoLeite.class
            ).setParameter("mes", mes).setParameter("ano", ano).getResultList();
        }
    }

    public List<MedicaoLeite> listarPorAnimal(Long animalId) {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            return em.createQuery(
                "SELECT m FROM MedicaoLeite m JOIN FETCH m.animal WHERE m.animal.id = :id ORDER BY m.ano, m.mes",
                MedicaoLeite.class
            ).setParameter("id", animalId).getResultList();
        }
    }

    public Optional<MedicaoLeite> buscar(Long animalId, int mes, int ano) {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            return em.createQuery(
                "SELECT m FROM MedicaoLeite m JOIN FETCH m.animal WHERE m.animal.id = :id AND m.mes = :mes AND m.ano = :ano",
                MedicaoLeite.class
            ).setParameter("id", animalId)
             .setParameter("mes", mes)
             .setParameter("ano", ano)
             .getResultStream().findFirst();
        }
    }

    public long contarPorMesAno(int mes, int ano) {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            return em.createQuery(
                "SELECT COUNT(m) FROM MedicaoLeite m WHERE m.mes = :mes AND m.ano = :ano",
                Long.class
            ).setParameter("mes", mes).setParameter("ano", ano).getSingleResult();
        }
    }

    public void excluir(Long id) {
        EntityManager em = JpaConfig.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            MedicaoLeite medicao = em.find(MedicaoLeite.class, id);
            if (medicao != null) em.remove(medicao);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
