
package org.example.repository;

import jakarta.persistence.EntityManager;
import org.example.config.JpaConfig;
import org.example.model.Configuracao;

import java.math.BigDecimal;

public class ConfiguracaoRepository {

    private static final String CHAVE_PRECO = "preco_por_litro";

    public BigDecimal buscarPrecoPorLitro() {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            Configuracao configuracao = em.find(
                    Configuracao.class,
                    CHAVE_PRECO
            );

            if (configuracao == null) {
                throw new IllegalStateException(
                        "Preço por litro não configurado."
                );
            }

            return new BigDecimal(configuracao.getValor());
        } finally {
            em.close();
        }
    }

    public void atualizarPrecoPorLitro(BigDecimal novoPreco) {
        EntityManager em = JpaConfig.getEntityManager();

        try {
            em.getTransaction().begin();

            Configuracao configuracao = em.find(
                    Configuracao.class,
                    CHAVE_PRECO
            );

            if (configuracao == null) {
                configuracao = new Configuracao();
                configuracao.setChave(CHAVE_PRECO);
                configuracao.setValor(novoPreco.toPlainString());
                em.persist(configuracao);
            } else {
                configuracao.setValor(novoPreco.toPlainString());
            }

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
