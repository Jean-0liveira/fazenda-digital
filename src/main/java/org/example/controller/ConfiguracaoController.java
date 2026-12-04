package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.example.ui.JanelaPopup;
import org.example.service.ConfiguracaoService;

import java.math.BigDecimal;

public class ConfiguracaoController {

    @FXML
    private TextField campoPreco;

    @FXML
    private Label mensagem;

    private final ConfiguracaoService configuracaoService =
            new ConfiguracaoService();

    @FXML
    public void initialize() {
        try {
            campoPreco.setText(
                    configuracaoService.buscarPrecoPorLitro()
                            .toPlainString()
            );
        } catch (Exception e) {
            mensagem.setText(
                    "Não foi possível carregar o preço atual."
            );
        }
    }

    @FXML
    private void salvar() {
        try {
            String texto = campoPreco.getText();

            if (texto == null || texto.isBlank()) {
                throw new IllegalArgumentException(
                        "Informe o preço por litro."
                );
            }

            BigDecimal preco = new BigDecimal(
                    texto.trim().replace(",", ".")
            );

            configuracaoService.atualizarPrecoPorLitro(preco);

            JanelaPopup.showMessageAndWait(campoPreco, "Configurações",
                    "Preço por litro atualizado com sucesso!");

            fecharJanela();

        } catch (NumberFormatException e) {
            mensagem.setText(
                    "Informe um preço válido. Exemplo: 2,80."
            );
        } catch (IllegalArgumentException e) {
            mensagem.setText(e.getMessage());
        } catch (Exception e) {
            mensagem.setText(
                    "Não foi possível salvar o preço."
            );
            e.printStackTrace();
        }
    }

    @FXML
    private void cancelar() {
        fecharJanela();
    }

    private void fecharJanela() {
        JanelaPopup.close(campoPreco);
    }
}
