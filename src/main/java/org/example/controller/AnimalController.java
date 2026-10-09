package org.example.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.model.Animal;
import org.example.model.Categoria;
import org.example.model.Sexo;
import org.example.model.StatusAnimal;
import org.example.service.AnimalService;

import java.util.Arrays;

public class AnimalController {

    @FXML
    private TextField campoNome;

    @FXML
    private TextField campoBrinco;

    @FXML
    private ComboBox<Categoria> campoCategoria;

    @FXML
    private ComboBox<Sexo> campoSexo;

    @FXML
    private DatePicker campoDataNascimento;

    @FXML
    private Label mensagem;

    @FXML
    private Label labelAnimal;

    @FXML
    private ComboBox<StatusAnimal> comboStatus;

    private final AnimalService animalService = new AnimalService();

    private Animal animalEmEdicao;

    @FXML
    public void initialize() {
        if (campoCategoria != null) {
            campoCategoria.getItems().setAll(Categoria.values());
        }

        if (campoSexo != null) {
            campoSexo.getItems().setAll(Sexo.values());
        }

        if (comboStatus != null) {
            comboStatus.setItems(FXCollections.observableArrayList(
                    Arrays.stream(StatusAnimal.values())
                            .filter(status -> status != StatusAnimal.ATIVO)
                            .toList()
            ));

            comboStatus.setCellFactory(lista -> new javafx.scene.control.ListCell<>() {
                @Override
                protected void updateItem(StatusAnimal status, boolean empty) {
                    super.updateItem(status, empty);
                    setText(empty || status == null ? null : formatarStatus(status));
                }
            });

            comboStatus.setButtonCell(new javafx.scene.control.ListCell<>() {
                @Override
                protected void updateItem(StatusAnimal status, boolean empty) {
                    super.updateItem(status, empty);
                    setText(empty || status == null ? null : formatarStatus(status));
                }
            });
        }
    }

    @FXML
    private void cadastrarAnimal() {
        Animal animal = new Animal();
        animal.setNome(campoNome.getText());
        animal.setBrinco(campoBrinco.getText());
        animal.setCategoria(campoCategoria.getValue());
        animal.setSexo(campoSexo.getValue());
        animal.setDataNascimento(campoDataNascimento.getValue());

        try {
            animalService.cadastrar(animal);

            if (mensagem != null) {
                mensagem.setText("Animal cadastrado com sucesso!");
            }

            fecharJanela();
        } catch (IllegalArgumentException e) {
            if (mensagem != null) {
                mensagem.setText(e.getMessage());
            }
        }
    }

    public void carregarAnimal(Animal animal) {
        this.animalEmEdicao = animal;

        if (campoNome != null) {
            campoNome.setText(animal.getNome());
        }

        if (campoBrinco != null) {
            campoBrinco.setText(
                    animal.getBrinco() != null ? animal.getBrinco() : ""
            );
        }

        if (campoCategoria != null) {
            campoCategoria.setValue(animal.getCategoria());
        }

        if (campoSexo != null) {
            campoSexo.setValue(animal.getSexo());
        }

        if (campoDataNascimento != null) {
            campoDataNascimento.setValue(animal.getDataNascimento());
        }

        if (labelAnimal != null) {
            labelAnimal.setText(
                    "Você está prestes a inativar o animal "
                            + animal.getNome()
                            + (animal.getBrinco() == null || animal.getBrinco().isBlank()
                            ? ""
                            : " (Brinco " + animal.getBrinco() + ")")
                            + ". Ele não aparecerá mais na listagem de animais ativos."
            );
        }
    }

    @FXML
    private void editarAnimal() {
        if (animalEmEdicao == null) {
            exibirMensagem("Nenhum animal selecionado.");
            return;
        }

        animalEmEdicao.setNome(campoNome.getText());
        animalEmEdicao.setBrinco(campoBrinco.getText());
        animalEmEdicao.setCategoria(campoCategoria.getValue());

        try {
            animalService.editar(animalEmEdicao);
            fecharJanela();
        } catch (IllegalArgumentException e) {
            exibirMensagem(e.getMessage());
        }
    }

    @FXML
    private void confirmarInativacao() {
        if (animalEmEdicao == null) {
            exibirMensagem("Nenhum animal selecionado.");
            return;
        }

        if (comboStatus == null || comboStatus.getValue() == null) {
            exibirMensagem("Selecione o motivo da inativação.");
            return;
        }

        try {
            animalService.alterarStatus(
                    animalEmEdicao,
                    comboStatus.getValue()
            );

            fecharJanela();
        } catch (IllegalArgumentException e) {
            exibirMensagem(e.getMessage());
        } catch (Exception e) {
            exibirMensagem("Não foi possível inativar o animal.");
            e.printStackTrace();
        }
    }

    @FXML
    private void cancelar() {
        fecharJanela();
    }

    private String formatarStatus(StatusAnimal status) {
        return switch (status) {
            case ATIVO -> "Ativo";
            case VENDA -> "Venda";
            case MORTE -> "Morte";
            case DESCARTE -> "Descarte";
        };
    }

    private void exibirMensagem(String texto) {
        if (mensagem != null) {
            mensagem.setText(texto);
        } else {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Erro");
            alerta.setHeaderText(null);
            alerta.setContentText(texto);
            alerta.showAndWait();
        }
    }

    private void fecharJanela() {
        Stage stage;

        if (campoNome != null && campoNome.getScene() != null) {
            stage = (Stage) campoNome.getScene().getWindow();
        } else if (comboStatus != null && comboStatus.getScene() != null) {
            stage = (Stage) comboStatus.getScene().getWindow();
        } else if (labelAnimal != null && labelAnimal.getScene() != null) {
            stage = (Stage) labelAnimal.getScene().getWindow();
        } else {
            return;
        }

        stage.close();
    }
}
