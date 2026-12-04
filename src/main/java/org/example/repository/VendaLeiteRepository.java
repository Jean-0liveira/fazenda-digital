package org.example.repository;

import jakarta.persistence.EntityManager;
import org.example.config.JpaConfig;
import org.example.model.VendaLeite;

import java.util.List;

public class VendaLeiteRepository {

    public void salvar(VendaLeite venda) {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            em.getTransaction().begin();
            em.persist(venda);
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

    public VendaLeite buscarPorId(Long id) {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            return em.find(VendaLeite.class, id);

        } finally {
            em.close();
        }
    }

    public List<VendaLeite> listarTodos() {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT v FROM VendaLeite v ORDER BY v.dataVenda DESC, v.id DESC",
                    VendaLeite.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    public void excluirPorId(Long id) {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            em.getTransaction().begin();

            VendaLeite venda = em.find(VendaLeite.class, id);

            if (venda == null) {
                throw new IllegalArgumentException(
                        "A venda selecionada não foi encontrada."
                );
            }

            em.remove(venda);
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
}
