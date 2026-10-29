package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import org.example.model.ColetaTanque;
import org.example.model.TurnoColeta;
import org.example.service.ColetaTanqueService;
import org.example.ui.JanelaPopup;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ColetaTanqueFormularioController {
    @FXML private DatePicker campoData;
    @FXML private ComboBox<TurnoColeta> campoTurno;
    @FXML private TextField campoLitros;
    @FXML private TextArea campoObservacao;
    @FXML private Label tituloFormulario;
    @FXML private Label mensagem;

    private final ColetaTanqueService service = new ColetaTanqueService();
    private ColetaTanque coletaEmEdicao;

    @FXML
    private void initialize() {
        campoData.setValue(LocalDate.now());
        campoTurno.getItems().setAll(TurnoColeta.values());
        campoTurno.setValue(TurnoColeta.MANHA);
    }

    public void carregarColeta(ColetaTanque coleta) {
        coletaEmEdicao = coleta;
        if (coleta == null) return;
        tituloFormulario.setText("Editar coleta");
        campoData.setValue(coleta.getDataColeta());
        campoData.setDisable(true);
        campoTurno.setValue(coleta.getTurno());
        campoLitros.setText(coleta.getLitrosDia().toPlainString().replace('.', ','));
        campoObservacao.setText(coleta.getObservacao() == null ? "" : coleta.getObservacao());
    }

    @FXML
    private void salvar() {
        try {
            BigDecimal litros = new BigDecimal(campoLitros.getText().trim().replace(',', '.'));
            if (coletaEmEdicao == null) {
                service.registrar(campoData.getValue(), campoTurno.getValue(), litros, campoObservacao.getText());
            } else {
                service.atualizar(coletaEmEdicao.getId(), campoTurno.getValue(), litros, campoObservacao.getText());
            }
            JanelaPopup.close(mensagem);
        } catch (NumberFormatException e) {
            mensagem.setText("Informe uma quantidade válida. Ex.: 350,50.");
        } catch (IllegalArgumentException e) {
            mensagem.setText(e.getMessage());
        } catch (RuntimeException e) {
            mensagem.setText("Não foi possível salvar a coleta.");
        }
    }

    @FXML private void cancelar() { JanelaPopup.close(mensagem); }
}
