package org.example.repository;

import jakarta.persistence.EntityManager;
import org.example.config.JpaConfig;
import org.example.model.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

public class DespesaRepository {
    public List<Animal> listarAnimaisAtivos() {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            return em.createQuery("SELECT a FROM Animal a WHERE a.status = :status ORDER BY a.nome", Animal.class)
                    .setParameter("status", StatusAnimal.ATIVO)
                    .getResultList();
        }
    }

    public List<Animal> listarVacasAtivas() {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            return em.createQuery("SELECT a FROM Animal a WHERE a.status = :status AND a.sexo = :sexo AND a.categoria = :categoria ORDER BY a.nome", Animal.class)
                    .setParameter("status", StatusAnimal.ATIVO)
                    .setParameter("sexo", Sexo.FEMEA)
                    .setParameter("categoria", Categoria.ADULTO)
                    .getResultList();
        }
    }

    public void salvar(Despesa despesa, List<ApropriacaoCusto> apropriacoes) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(despesa);
            for (ApropriacaoCusto apropriacao : apropriacoes) {
                em.persist(apropriacao);
            }
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public List<Despesa> listarHistorico(String categoria, LocalDate inicio, LocalDate fim) {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            String jpql = "SELECT d FROM Despesa d LEFT JOIN FETCH d.animal WHERE 1 = 1";
            if (categoria != null && !categoria.isBlank()) jpql += " AND d.categoria = :categoria";
            if (inicio != null) jpql += " AND d.dataLancamento >= :inicio";
            if (fim != null) jpql += " AND d.dataLancamento <= :fim";
            jpql += " ORDER BY d.dataLancamento DESC, d.id DESC";

            var query = em.createQuery(jpql, Despesa.class);
            if (categoria != null && !categoria.isBlank()) query.setParameter("categoria", categoria);
            if (inicio != null) query.setParameter("inicio", inicio);
            if (fim != null) query.setParameter("fim", fim);
            return query.getResultList();
        }
    }

    public BigDecimal somarCustosApropriados(Long animalId, LocalDate inicio, LocalDate fim, boolean rateioGeral) {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            BigDecimal soma = em.createQuery(
                    "SELECT SUM(ac.valor) FROM ApropriacaoCusto ac JOIN ac.despesa d " +
                            "WHERE ac.animal.id = :animalId AND d.dataLancamento BETWEEN :inicio AND :fim " +
                            "AND d.rateioGeral = :rateioGeral",
                    BigDecimal.class
            ).setParameter("animalId", animalId)
             .setParameter("inicio", inicio)
             .setParameter("fim", fim)
             .setParameter("rateioGeral", rateioGeral)
             .getSingleResult();
            return soma == null ? BigDecimal.ZERO.setScale(2) : soma;
        }
    }
}
