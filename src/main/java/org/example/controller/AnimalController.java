package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.model.Animal;
import org.example.model.Categoria;
import org.example.model.Sexo;
import org.example.model.StatusAnimal;
import org.example.model.StatusLactacao;
import org.example.service.AnimalService;

public class AnimalController {

    @FXML private TextField campoNome;
    @FXML private TextField campoBrinco;
    @FXML private ComboBox<Categoria> campoCategoria;
    @FXML private ComboBox<Sexo> campoSexo;
    @FXML private DatePicker campoDataNascimento;
    @FXML private ComboBox<StatusAnimal> campoStatus;
    @FXML private ComboBox<StatusLactacao> campoStatusLactacao;
    @FXML private ComboBox<StatusAnimal> comboStatus;
    @FXML private Label mensagem;
    @FXML private Label labelAnimal;

    private final AnimalService animalService = new AnimalService();
    private Animal animalEmEdicao;

    @FXML
    public void initialize() {
        if (campoCategoria != null) {
            campoCategoria.getItems().setAll(Categoria.values());
            campoCategoria.valueProperty().addListener((obs, oldValue, newValue) -> atualizarDisponibilidadeLactacao());
        }
        if (campoSexo != null) {
            campoSexo.getItems().setAll(Sexo.values());
            campoSexo.valueProperty().addListener((obs, oldValue, newValue) -> atualizarDisponibilidadeLactacao());
        }
        if (campoStatus != null) {
            campoStatus.getItems().setAll(StatusAnimal.values());
        }
        if (campoStatusLactacao != null) {
            campoStatusLactacao.getItems().setAll(StatusLactacao.values());
            atualizarDisponibilidadeLactacao();
        }
        if (comboStatus != null) {
            comboStatus.getItems().setAll(StatusAnimal.VENDA, StatusAnimal.MORTE, StatusAnimal.DESCARTE);
        }
    }

    @FXML
    private void cadastrarAnimal() {
        try {
            Animal animal = new Animal();
            animal.setNome(campoNome.getText());
            animal.setBrinco(campoBrinco.getText());
            animal.setCategoria(campoCategoria.getValue());
            animal.setSexo(campoSexo.getValue());
            animal.setDataNascimento(campoDataNascimento.getValue());
            animalService.cadastrar(animal);
            mostrarMensagem("Animal cadastrado com sucesso!");
            fecharJanela();
        } catch (RuntimeException e) {
            mostrarMensagem(mensagemErro(e));
        }
    }

    public void carregarAnimal(Animal animal) {
        this.animalEmEdicao = animal;

        if (campoNome != null) campoNome.setText(animal.getNome());
        if (campoBrinco != null) campoBrinco.setText(animal.getBrinco() == null ? "" : animal.getBrinco());
        if (campoCategoria != null) campoCategoria.setValue(animal.getCategoria());
        if (campoSexo != null) campoSexo.setValue(animal.getSexo());
        if (campoDataNascimento != null) campoDataNascimento.setValue(animal.getDataNascimento());
        if (campoStatus != null) campoStatus.setValue(animal.getStatus());
        if (campoStatusLactacao != null) {
            campoStatusLactacao.setValue(
                    animal.getStatusLactacao() == null
                            ? StatusLactacao.NAO_SE_APLICA
                            : animal.getStatusLactacao()
            );
            atualizarDisponibilidadeLactacao();
        }
        if (labelAnimal != null) {
            labelAnimal.setText("Animal: " + animal.getNome() + " — motivo da inativação");
        }
    }

    @FXML
    private void editarAnimal() {
        if (animalEmEdicao == null) {
            mostrarMensagem("Nenhum animal selecionado.");
            return;
        }

        try {
            animalEmEdicao.setNome(campoNome.getText());
            animalEmEdicao.setBrinco(campoBrinco.getText());
            animalEmEdicao.setCategoria(campoCategoria.getValue());
            animalEmEdicao.setSexo(campoSexo.getValue());
            animalEmEdicao.setDataNascimento(campoDataNascimento.getValue());

            if (campoStatus != null && campoStatus.getValue() != null) {
                animalEmEdicao.setStatus(campoStatus.getValue());
            }
            if (campoStatusLactacao != null && !campoStatusLactacao.isDisabled()) {
                animalEmEdicao.setStatusLactacao(campoStatusLactacao.getValue());
            } else {
                animalEmEdicao.setStatusLactacao(StatusLactacao.NAO_SE_APLICA);
            }

            animalService.editar(animalEmEdicao);
            mostrarMensagem("Animal atualizado com sucesso!");
            fecharJanela();
        } catch (RuntimeException e) {
            mostrarMensagem(mensagemErro(e));
        }
    }

    private void atualizarDisponibilidadeLactacao() {
        if (campoStatusLactacao == null || campoCategoria == null || campoSexo == null) return;

        boolean elegivel = campoCategoria.getValue() == Categoria.ADULTO
                && campoSexo.getValue() == Sexo.FEMEA;

        campoStatusLactacao.setDisable(!elegivel);

        if (!elegivel) {
            campoStatusLactacao.setValue(StatusLactacao.NAO_SE_APLICA);
        } else if (campoStatusLactacao.getValue() == null) {
            campoStatusLactacao.setValue(StatusLactacao.NAO_SE_APLICA);
        }
    }

    @FXML
    private void confirmarInativacao() {
        if (animalEmEdicao == null) {
            mostrarMensagem("Nenhum animal selecionado.");
            return;
        }
        if (comboStatus == null || comboStatus.getValue() == null) {
            mostrarMensagem("Selecione o motivo da inativação.");
            return;
        }

        try {
            animalService.alterarStatus(animalEmEdicao, comboStatus.getValue());
            fecharJanela();
        } catch (RuntimeException e) {
            mostrarMensagem(mensagemErro(e));
        }
    }

    @FXML
    private void cancelar() {
        fecharJanela();
    }

    private void mostrarMensagem(String texto) {
        if (mensagem != null) {
            mensagem.setText(texto);
        } else {
            javafx.scene.control.Alert alerta = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR
            );
            alerta.setHeaderText(null);
            alerta.setContentText(texto);
            alerta.showAndWait();
        }
    }

    private String mensagemErro(RuntimeException e) {
        return e.getMessage() == null ? "Não foi possível salvar as alterações." : e.getMessage();
    }

    private void fecharJanela() {
        if (mensagem != null && mensagem.getScene() != null) {
            ((Stage) mensagem.getScene().getWindow()).close();
        } else if (comboStatus != null && comboStatus.getScene() != null) {
            ((Stage) comboStatus.getScene().getWindow()).close();
        }
    }
}
