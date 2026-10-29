package org.example.service;

import org.example.model.ColetaTanque;
import org.example.model.TurnoColeta;
import org.example.repository.ColetaTanqueRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

public class ColetaTanqueService {

    private final ColetaTanqueRepository repository;

    public ColetaTanqueService() {
        this(new ColetaTanqueRepository());
    }

    public ColetaTanqueService(ColetaTanqueRepository repository) {
        this.repository = repository;
    }

    public void registrar(LocalDate data, TurnoColeta turno, BigDecimal litros, String observacao) {
        if (data == null) {
            throw new IllegalArgumentException("A data da coleta é obrigatória.");
        }
        validarTurno(turno);
        validarLitros(litros);
        String obs = normalizarObservacao(observacao);

        if (repository.buscarPorDataETurno(data, turno).isPresent()) {
            throw new IllegalArgumentException(
                    "Já existe uma coleta lançada para este turno nesta data. Edite o lançamento existente."
            );
        }

        ColetaTanque coleta = new ColetaTanque();
        coleta.setDataColeta(data);
        coleta.setTurno(turno);
        coleta.setLitrosDia(litros);
        coleta.setObservacao(obs);
        repository.salvar(coleta);
    }

    public void atualizar(Long id, TurnoColeta turno, BigDecimal litros, String observacao) {
        if (id == null) {
            throw new IllegalArgumentException("Coleta inválida.");
        }
        validarTurno(turno);
        validarLitros(litros);
        String obs = normalizarObservacao(observacao);

        ColetaTanque coleta = repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Coleta não encontrada."));

        repository.buscarPorDataETurno(coleta.getDataColeta(), turno)
                .filter(existente -> !existente.getId().equals(id))
                .ifPresent(existente -> {
                    throw new IllegalArgumentException(
                            "Já existe uma coleta lançada para este turno nesta data."
                    );
                });

        coleta.setLitrosDia(litros);
        coleta.setTurno(turno);
        coleta.setObservacao(obs);
        repository.atualizar(coleta);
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
