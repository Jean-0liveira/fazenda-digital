package org.example.repository;

import jakarta.persistence.EntityManager;
import org.example.config.JpaConfig;
import org.example.model.Cobertura;
import org.example.model.StatusGestacao;

import java.util.List;

public class CoberturaRepository {
    public boolean possuiGestacaoAtiva(Long animalId) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT COUNT(c) FROM Cobertura c WHERE c.animal.id = :animalId AND c.statusGestacao = :status",
                            Long.class)
                    .setParameter("animalId", animalId)
                    .setParameter("status", StatusGestacao.ATIVA)
                    .getSingleResult() > 0;
        } finally {
            em.close();
        }
    }

    public void salvar(Cobertura cobertura) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(cobertura);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Cobertura> listar() {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Cobertura c JOIN FETCH c.animal ORDER BY c.dataCobertura DESC", Cobertura.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
