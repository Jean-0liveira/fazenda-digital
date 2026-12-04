package org.example.repository;

import jakarta.persistence.EntityManager;
import org.example.config.JpaConfig;
import org.example.model.Parto;

import java.util.List;

public class PartoRepository {
    public List<Parto> listar() {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Parto p JOIN FETCH p.cobertura c JOIN FETCH c.animal LEFT JOIN FETCH p.bezerro ORDER BY p.dataParto DESC", Parto.class).getResultList();
        } finally { em.close(); }
    }
}
