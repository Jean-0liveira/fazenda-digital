
package org.example.service;

import org.example.repository.ConfiguracaoRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ConfiguracaoService {

    private final ConfiguracaoRepository repository =
            new ConfiguracaoRepository();

    public BigDecimal buscarPrecoPorLitro() {
        return repository.buscarPrecoPorLitro();
    }

    public void atualizarPrecoPorLitro(BigDecimal preco) {
        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "O preço deve ser maior que zero."
            );
        }

        try {
            preco = preco.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    "O preço deve ter no máximo duas casas decimais."
            );
        }

        if (preco.precision() - preco.scale() > 8) {
            throw new IllegalArgumentException(
                    "O preço informado é muito alto."
            );
        }

        repository.atualizarPrecoPorLitro(preco);
    }
}
