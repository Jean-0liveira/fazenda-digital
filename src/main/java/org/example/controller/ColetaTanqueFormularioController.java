package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import javafx.collections.FXCollections;
import org.example.model.Animal;
import org.example.model.ColetaTanque;
import org.example.model.TurnoColeta;
import org.example.service.ColetaTanqueService;
import org.example.ui.JanelaPopup;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ColetaTanqueFormularioController {
    @FXML private DatePicker campoData;
    @FXML private ComboBox<TurnoColeta> campoTurno;
    @FXML private ComboBox<Animal> campoAnimal;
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
        campoAnimal.setItems(FXCollections.observableArrayList(service.listarVacasEmLactacao()));
        campoAnimal.setConverter(new StringConverter<>() {
            @Override public String toString(Animal animal) {
                if (animal == null) return "";
                return animal.getNome() + (animal.getBrinco() == null || animal.getBrinco().isBlank()
                        ? "" : " (" + animal.getBrinco() + ")");
            }
            @Override public Animal fromString(String value) { return null; }
        });
    }

    public void carregarColeta(ColetaTanque coleta) {
        coletaEmEdicao = coleta;
        if (coleta == null) return;
        tituloFormulario.setText("Editar coleta");
        campoData.setValue(coleta.getDataColeta());
        campoData.setDisable(true);
        campoTurno.setValue(coleta.getTurno());
        if (coleta.getAnimal() != null) {
            if (!campoAnimal.getItems().contains(coleta.getAnimal())) campoAnimal.getItems().add(coleta.getAnimal());
            campoAnimal.setValue(coleta.getAnimal());
        }
        campoLitros.setText(coleta.getLitrosDia().toPlainString().replace('.', ','));
        campoObservacao.setText(coleta.getObservacao() == null ? "" : coleta.getObservacao());
    }

    @FXML
    private void salvar() {
        try {
            BigDecimal litros = new BigDecimal(campoLitros.getText().trim().replace(',', '.'));
            if (coletaEmEdicao == null) {
                service.registrar(campoAnimal.getValue() == null ? null : campoAnimal.getValue().getId(),
                        campoData.getValue(), campoTurno.getValue(), litros, campoObservacao.getText());
            } else {
                service.atualizar(coletaEmEdicao.getId(), campoAnimal.getValue() == null ? null : campoAnimal.getValue().getId(),
                        campoTurno.getValue(), litros, campoObservacao.getText());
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
