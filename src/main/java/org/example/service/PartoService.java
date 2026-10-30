package org.example.service;

import jakarta.persistence.EntityManager;
import org.example.config.JpaConfig;
import org.example.model.*;
import org.example.repository.PartoRepository;

import java.time.LocalDate;
import java.util.List;

public class PartoService {
    private final PartoRepository partoRepository = new PartoRepository();

    public List<Parto> listar() { return partoRepository.listar(); }

    public List<Cobertura> listarGestacoesAtivas() {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Cobertura c JOIN FETCH c.animal WHERE c.statusGestacao = :status ORDER BY c.dataCobertura", Cobertura.class)
                    .setParameter("status", StatusGestacao.ATIVA).getResultList();
        } finally { em.close(); }
    }

    public Parto registrar(Cobertura cobertura, LocalDate dataParto, TipoParto tipo) {
        if (cobertura == null || cobertura.getId() == null) throw new IllegalArgumentException("Selecione uma gestação ativa.");
        if (dataParto == null || tipo == null) throw new IllegalArgumentException("Informe a data e o tipo do parto.");

        EntityManager em = JpaConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            Cobertura gestacao = em.find(Cobertura.class, cobertura.getId());
            if (gestacao == null || gestacao.getStatusGestacao() != StatusGestacao.ATIVA)
                throw new IllegalArgumentException("A cobertura selecionada não está mais ativa.");
            Animal mae = gestacao.getAnimal();
            if (dataParto.isBefore(gestacao.getDataCobertura()))
                throw new IllegalArgumentException("A data do parto não pode ser anterior à cobertura.");

            Parto parto = new Parto();
            parto.setCobertura(gestacao);
            parto.setDataParto(dataParto);
            parto.setTipoParto(tipo);
            em.persist(parto);
            gestacao.setStatusGestacao(StatusGestacao.CONCLUIDA);
            mae.setStatusLactacao(StatusLactacao.EM_LACTACAO);
            em.getTransaction().commit();
            return parto;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public void registrarBezerro(Long partoId, String nomeBezerro, String brinco, Sexo sexoBezerro) {
        if (partoId == null) throw new IllegalArgumentException("Parto não encontrado.");
        if (nomeBezerro == null || nomeBezerro.isBlank()) throw new IllegalArgumentException("Informe o nome do bezerro.");
        if (sexoBezerro == null) throw new IllegalArgumentException("Selecione o sexo do bezerro.");

        EntityManager em = JpaConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            Parto parto = em.find(Parto.class, partoId);
            if (parto == null) throw new IllegalArgumentException("Parto não encontrado.");
            if (parto.getBezerro() != null) throw new IllegalArgumentException("Este parto já possui um bezerro vinculado.");

            Animal mae = parto.getCobertura().getAnimal();
            Animal bezerro = new Animal();
            bezerro.setNome(nomeBezerro.trim());
            bezerro.setBrinco(brinco == null || brinco.isBlank() ? null : brinco.trim());
            if (bezerro.getBrinco() != null) {
                boolean brincoEmUso = em.createQuery("SELECT COUNT(a) FROM Animal a WHERE a.brinco = :brinco", Long.class)
                        .setParameter("brinco", bezerro.getBrinco()).getSingleResult() > 0;
                if (brincoEmUso) throw new IllegalArgumentException("Já existe um animal com esse brinco.");
            }
            bezerro.setSexo(sexoBezerro);
            bezerro.setCategoria(Categoria.BEZERRO);
            bezerro.setDataNascimento(parto.getDataParto());
            bezerro.setStatus(StatusAnimal.ATIVO);
            bezerro.setStatusLactacao(StatusLactacao.NAO_SE_APLICA);
            bezerro.setMae(mae);
            em.persist(bezerro);
            parto.setBezerro(bezerro);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }
}
