package org.example.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.example.config.JpaConfig;
import org.example.model.ColetaTanque;
import org.example.model.Configuracao;
import org.example.model.TurnoColeta;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ColetaTanqueRepository {

    private static final String CHAVE_PRECO = "preco_litro_coleta";
    private static final BigDecimal PRECO_PADRAO = new BigDecimal("2.15");

    public void salvar(ColetaTanque coleta) {
        EntityManager em = JpaConfig.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(coleta);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void atualizar(ColetaTanque coleta) {
        EntityManager em = JpaConfig.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(coleta);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<ColetaTanque> buscarPorId(Long id) {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            return Optional.ofNullable(em.find(ColetaTanque.class, id));
        }
    }

    public Optional<ColetaTanque> buscarPorDataETurno(LocalDate data, TurnoColeta turno) {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            return em.createQuery(
                    "SELECT c FROM ColetaTanque c WHERE c.dataColeta = :data AND c.turno = :turno",
                    ColetaTanque.class
            ).setParameter("data", data).setParameter("turno", turno).getResultStream().findFirst();
        }
    }

    public List<ColetaTanque> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            return em.createQuery(
                    "SELECT c FROM ColetaTanque c WHERE c.dataColeta BETWEEN :inicio AND :fim ORDER BY c.dataColeta DESC",
                    ColetaTanque.class
            ).setParameter("inicio", inicio).setParameter("fim", fim).getResultList();
        }
    }

    public BigDecimal somarLitros(LocalDate inicio, LocalDate fim) {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            BigDecimal soma = em.createQuery(
                    "SELECT SUM(c.litrosDia) FROM ColetaTanque c WHERE c.dataColeta BETWEEN :inicio AND :fim",
                    BigDecimal.class
            ).setParameter("inicio", inicio).setParameter("fim", fim).getSingleResult();
            return soma == null
                    ? BigDecimal.ZERO.setScale(2)
                    : soma.setScale(2, RoundingMode.HALF_UP);
        }
    }

    public BigDecimal buscarPrecoLitro() {
        try (EntityManager em = JpaConfig.getEntityManager()) {
            Configuracao configuracao = em.find(Configuracao.class, CHAVE_PRECO);
            return configuracao == null ? PRECO_PADRAO : new BigDecimal(configuracao.getValor());
        }
    }

    public void atualizarPrecoLitro(BigDecimal preco) {
        EntityManager em = JpaConfig.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Configuracao configuracao = em.find(Configuracao.class, CHAVE_PRECO);
            if (configuracao == null) {
                configuracao = new Configuracao();
                configuracao.setChave(CHAVE_PRECO);
                configuracao.setValor(preco.toPlainString());
                em.persist(configuracao);
            } else {
                configuracao.setValor(preco.toPlainString());
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
