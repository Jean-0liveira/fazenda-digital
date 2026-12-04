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

    public void excluir(Long despesaId) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            Despesa despesa = em.find(Despesa.class, despesaId);
            if (despesa == null) throw new IllegalArgumentException("A despesa selecionada não foi encontrada.");
            em.createQuery("DELETE FROM ApropriacaoCusto ac WHERE ac.despesa.id = :despesaId")
                    .setParameter("despesaId", despesaId)
                    .executeUpdate();
            em.remove(despesa);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Despesa> listarHistorico(String categoria, LocalDate inicio, LocalDate fim, String atribuicao, String busca) {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            String jpql = "SELECT d FROM Despesa d LEFT JOIN FETCH d.animal WHERE 1 = 1";
            if (categoria != null && !categoria.isBlank()) jpql += " AND d.categoria = :categoria";
            if (inicio != null) jpql += " AND d.dataLancamento >= :inicio";
            if (fim != null) jpql += " AND d.dataLancamento <= :fim";
            if ("Animal específico".equals(atribuicao)) jpql += " AND d.rateioGeral = false";
            if ("Rebanho".equals(atribuicao)) jpql += " AND d.rateioGeral = true";
            if (busca != null && !busca.isBlank()) {
                jpql += " AND (LOWER(COALESCE(d.descricao, '')) LIKE :busca " +
                        "OR LOWER(COALESCE(d.animal.nome, '')) LIKE :busca " +
                        "OR LOWER(COALESCE(d.animal.brinco, '')) LIKE :busca)";
            }
            jpql += " ORDER BY d.dataLancamento DESC, d.id DESC";

            var query = em.createQuery(jpql, Despesa.class);
            if (categoria != null && !categoria.isBlank()) query.setParameter("categoria", categoria);
            if (inicio != null) query.setParameter("inicio", inicio);
            if (fim != null) query.setParameter("fim", fim);
            if (busca != null && !busca.isBlank()) query.setParameter("busca", "%" + busca.trim().toLowerCase() + "%");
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

    public List<ApropriacaoCusto> listarCustosApropriados(Long animalId, LocalDate inicio, LocalDate fim, boolean rateioGeral) {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            return em.createQuery(
                    "SELECT ac FROM ApropriacaoCusto ac JOIN FETCH ac.despesa d " +
                            "WHERE ac.animal.id = :animalId AND d.dataLancamento BETWEEN :inicio AND :fim " +
                            "AND d.rateioGeral = :rateioGeral ORDER BY d.dataLancamento DESC, d.id DESC",
                    ApropriacaoCusto.class
            ).setParameter("animalId", animalId)
             .setParameter("inicio", inicio)
             .setParameter("fim", fim)
             .setParameter("rateioGeral", rateioGeral)
             .getResultList();
        }
    }
}
