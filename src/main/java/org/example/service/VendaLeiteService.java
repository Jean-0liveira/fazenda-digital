package org.example.service;

import org.example.model.VendaLeite;
import org.example.repository.ConfiguracaoRepository;
import org.example.repository.VendaLeiteRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

public class VendaLeiteService {

    private final VendaLeiteRepository vendaRepository;
    private final ConfiguracaoRepository configuracaoRepository;

    public VendaLeiteService() {
        this.vendaRepository = new VendaLeiteRepository();
        this.configuracaoRepository = new ConfiguracaoRepository();
    }

    public void registrarVenda(
            LocalDate dataVenda,
            String cliente,
            BigDecimal litros
    ) {
        if (dataVenda == null) {
            throw new IllegalArgumentException(
                    "A data da venda é obrigatória."
            );
        }

        if (litros == null || litros.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade de litros deve ser maior que zero."
            );
        }

        if (litros.scale() > 2
                || litros.precision() - litros.scale() > 8) {
            throw new IllegalArgumentException(
                    "A quantidade deve ter até 8 dígitos inteiros e 2 decimais."
            );
        }

        BigDecimal precoPorLitro =
                configuracaoRepository.buscarPrecoPorLitro();

        if (precoPorLitro == null
                || precoPorLitro.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException(
                    "O preço por litro deve ser maior que zero."
            );
        }

        if (precoPorLitro.scale() > 2
                || precoPorLitro.precision() - precoPorLitro.scale() > 8) {
            throw new IllegalStateException(
                    "O preço por litro possui um formato inválido."
            );
        }

        precoPorLitro = precoPorLitro.setScale(
                2,
                RoundingMode.UNNECESSARY
        );

        BigDecimal valorTotal = litros
                .multiply(precoPorLitro)
                .setScale(2, RoundingMode.HALF_UP);

        VendaLeite venda = new VendaLeite();
        venda.setDataVenda(dataVenda);
        venda.setCliente(
                cliente == null || cliente.isBlank()
                        ? null
                        : cliente.trim()
        );
        venda.setLitros(litros);
        venda.setPrecoPorLitro(precoPorLitro);
        venda.setValorTotal(valorTotal);

        vendaRepository.salvar(venda);
    }

    public List<VendaLeite> listarVendas() {
        return vendaRepository.listarTodos();
    }

    public void excluirVenda(Long id) {
        if (id == null) {
            throw new IllegalArgumentException(
                    "O identificador da venda é inválido."
            );
        }

        vendaRepository.excluirPorId(id);
    }
}
