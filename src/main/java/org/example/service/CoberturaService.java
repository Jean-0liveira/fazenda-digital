package org.example.service;

import org.example.model.Animal;
import org.example.model.Cobertura;
import org.example.model.Sexo;
import org.example.model.StatusGestacao;
import org.example.repository.AnimalRepository;
import org.example.repository.CoberturaRepository;

import java.time.LocalDate;
import java.util.List;

public class CoberturaService {
    private static final int DURACAO_GESTACAO_DIAS = 283;

    private final AnimalRepository animalRepository = new AnimalRepository();
    private final CoberturaRepository coberturaRepository = new CoberturaRepository();

    public LocalDate calcularDataPrevistaParto(LocalDate dataCobertura) {
        if (dataCobertura == null) {
            throw new IllegalArgumentException("Informe a data da cobertura.");
        }
        return dataCobertura.plusDays(DURACAO_GESTACAO_DIAS);
    }

    public void registrar(Cobertura cobertura) {
        if (cobertura == null || cobertura.getAnimal() == null || cobertura.getAnimal().getId() == null) {
            throw new IllegalArgumentException("Selecione um animal válido.");
        }
        if (cobertura.getDataCobertura() == null || cobertura.getTipoCobertura() == null) {
            throw new IllegalArgumentException("Informe a data e o tipo da cobertura.");
        }

        Animal animal = animalRepository.buscarPorId(cobertura.getAnimal().getId());
        if (animal == null) {
            throw new IllegalArgumentException("Animal não encontrado.");
        }
        if (animal.getSexo() == Sexo.MACHO) {
            throw new IllegalArgumentException("Não é possível registrar cobertura para animais do sexo masculino.");
        }
        if (coberturaRepository.possuiGestacaoAtiva(animal.getId())) {
            throw new IllegalArgumentException("Esta fêmea já possui uma gestação ativa.");
        }

        cobertura.setAnimal(animal);
        cobertura.setStatusGestacao(StatusGestacao.ATIVA);
        coberturaRepository.salvar(cobertura);
    }

    public List<Cobertura> listar() {
        return coberturaRepository.listar();
    }
}
