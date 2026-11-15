package org.example.service;

import org.example.model.ColetaTanque;
import org.example.model.Animal;
import org.example.model.StatusAnimal;
import org.example.model.StatusLactacao;
import org.example.model.Sexo;
import org.example.model.Categoria;
import org.example.repository.AnimalRepository;
import org.example.model.TurnoColeta;
import org.example.repository.ColetaTanqueRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

public class ColetaTanqueService {

    private final ColetaTanqueRepository repository;
    private final AnimalRepository animalRepository;

    public ColetaTanqueService() {
        this(new ColetaTanqueRepository(), new AnimalRepository());
    }

    public ColetaTanqueService(ColetaTanqueRepository repository) {
        this(repository, new AnimalRepository());
    }

    public ColetaTanqueService(ColetaTanqueRepository repository, AnimalRepository animalRepository) {
        this.repository = repository;
        this.animalRepository = animalRepository;
    }

    public void registrar(Long animalId, LocalDate data, TurnoColeta turno, BigDecimal litros, String observacao) {
        if (data == null) {
            throw new IllegalArgumentException("A data da coleta é obrigatória.");
        }
        validarTurno(turno);
        Animal animal = validarVacaEmLactacao(animalId);
        validarLitros(litros);
        String obs = normalizarObservacao(observacao);

        if (repository.existePorAnimalDataETurno(animalId, data, turno, null)) {
            throw new IllegalArgumentException("Já existe uma coleta desta vaca neste turno e data.");
        }

        ColetaTanque coleta = new ColetaTanque();
        coleta.setDataColeta(data);
        coleta.setTurno(turno);
        coleta.setAnimal(animal);
        coleta.setLitrosDia(litros);
        coleta.setObservacao(obs);
        repository.salvar(coleta);
    }

    public void atualizar(Long id, Long animalId, TurnoColeta turno, BigDecimal litros, String observacao) {
        if (id == null) {
            throw new IllegalArgumentException("Coleta inválida.");
        }
        validarTurno(turno);
        Animal animal = validarVacaEmLactacao(animalId);
        validarLitros(litros);
        String obs = normalizarObservacao(observacao);

        ColetaTanque coleta = repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Coleta não encontrada."));

        if (repository.existePorAnimalDataETurno(animalId, coleta.getDataColeta(), turno, id))
            throw new IllegalArgumentException("Já existe uma coleta desta vaca neste turno e data.");

        coleta.setAnimal(animal);
        coleta.setLitrosDia(litros);
        coleta.setTurno(turno);
        coleta.setObservacao(obs);
        repository.atualizar(coleta);
    }

    public List<Animal> listarVacasEmLactacao() {
        return animalRepository.listarVacasEmLactacao();
    }

    private Animal validarVacaEmLactacao(Long animalId) {
        if (animalId == null) throw new IllegalArgumentException("Selecione a vaca da coleta.");
        Animal animal = animalRepository.buscarPorId(animalId);
        if (animal == null || animal.getStatus() != StatusAnimal.ATIVO || animal.getSexo() != Sexo.FEMEA ||
                animal.getCategoria() != Categoria.ADULTO || animal.getStatusLactacao() != StatusLactacao.EM_LACTACAO) {
            throw new IllegalArgumentException("A coleta só pode ser registrada para vacas ativas em lactação.");
        }
        return animal;
    }

    public List<ColetaTanque> listar(LocalDate inicio, LocalDate fim) {
        validarPeriodo(inicio, fim);
        return repository.listarPorPeriodo(inicio, fim);
    }

    public BigDecimal totalLitros(LocalDate inicio, LocalDate fim) {
        validarPeriodo(inicio, fim);
        return repository.somarLitros(inicio, fim);
    }

    public BigDecimal calcularFaturamento(BigDecimal totalLitros, BigDecimal precoPorLitro) {
        validarPreco(precoPorLitro);
        BigDecimal total = totalLitros == null ? BigDecimal.ZERO : totalLitros;
        return total.multiply(precoPorLitro).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal buscarPrecoLitro() {
        return repository.buscarPrecoLitro();
    }

    public void atualizarPrecoLitro(BigDecimal preco) {
        validarPreco(preco);
        repository.atualizarPrecoLitro(preco.setScale(2, RoundingMode.UNNECESSARY));
    }

    private void validarLitros(BigDecimal litros) {
        if (litros == null || litros.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("A quantidade de litros deve ser maior que zero.");
        }
        if (litros.scale() > 2 || litros.precision() - litros.scale() > 8) {
            throw new IllegalArgumentException("A quantidade deve ter até 8 dígitos inteiros e 2 decimais.");
        }
    }

    private void validarTurno(TurnoColeta turno) {
        if (turno == null) {
            throw new IllegalArgumentException("Selecione o turno da coleta.");
        }
    }

    private void validarPreco(BigDecimal preco) {
        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O preço por litro deve ser maior que zero.");
        }
        if (preco.scale() > 2 || preco.precision() - preco.scale() > 8) {
            throw new IllegalArgumentException("O preço deve ter até 8 dígitos inteiros e 2 decimais.");
        }
    }

    private void validarPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null) {
            throw new IllegalArgumentException("Informe a data inicial e a data final.");
        }
        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException("A data inicial não pode ser posterior à data final.");
        }
    }

    private String normalizarObservacao(String observacao) {
        if (observacao == null || observacao.isBlank()) {
            return null;
        }
        String texto = observacao.trim();
        if (texto.length() > 255) {
            throw new IllegalArgumentException("A observação deve ter no máximo 255 caracteres.");
        }
        return texto;
    }
}
