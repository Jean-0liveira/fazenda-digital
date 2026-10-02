package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.Main;
import org.example.model.Animal;
import org.example.model.Categoria;
import org.example.model.Sexo;
import org.example.model.StatusAnimal;
import org.example.service.AnimalService;

import java.io.IOException;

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
    private ComboBox<StatusAnimal> campoStatus;

    @FXML
    private Label mensagem;

    private final AnimalService animalService = new AnimalService();

    private Animal animalEmEdicao;

    @FXML
    public void initialize() {

        campoCategoria.getItems().addAll(Categoria.values());
        campoSexo.getItems().addAll(Sexo.values());

        if (campoStatus != null) {
            campoStatus.getItems().addAll(StatusAnimal.values());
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

            mensagem.setText("Animal cadastrado com sucesso!");

        } catch (IllegalArgumentException e) {

            mensagem.setText(e.getMessage());

        }
    }

    public void carregarAnimal(Animal animal) {

        this.animalEmEdicao = animal;

        campoNome.setText(animal.getNome());

        campoBrinco.setText(
                animal.getBrinco() != null
                        ? animal.getBrinco()
                        : ""
        );

        campoCategoria.setValue(animal.getCategoria());
        campoSexo.setValue(animal.getSexo());
        campoDataNascimento.setValue(animal.getDataNascimento());

        if (campoStatus != null) {
            campoStatus.setValue(animal.getStatus());
        }
    }

    @FXML
    private void editarAnimal() {

        if (animalEmEdicao == null) {
            mensagem.setText("Nenhum animal selecionado.");
            return;
        }

        animalEmEdicao.setNome(campoNome.getText());
        animalEmEdicao.setBrinco(campoBrinco.getText());
        animalEmEdicao.setCategoria(campoCategoria.getValue());
        animalEmEdicao.setSexo(campoSexo.getValue());
        animalEmEdicao.setDataNascimento(campoDataNascimento.getValue());

        if (campoStatus != null) {
            animalEmEdicao.setStatus(campoStatus.getValue());
        }

        try {

            animalService.editar(animalEmEdicao);

            mensagem.setText("Animal atualizado com sucesso!");

        } catch (IllegalArgumentException e) {

            mensagem.setText(e.getMessage());

        }
    }

    @FXML
    private void abrirEdicao() throws IOException {

        FXMLLoader loader = new FXMLLoader(
                Main.class.getResource("/view/animal-edicao.fxml")
        );

        Parent root = loader.load();

        AnimalController controller = loader.getController();

        Animal animal = animalService.buscarPorId(1L);

        if (animal == null) {
            mensagem.setText("Nenhum animal com ID 1 foi encontrado.");
            return;
        }

        controller.carregarAnimal(animal);

        Stage stage = (Stage) mensagem.getScene().getWindow();

        stage.setScene(new Scene(root));
        stage.show();
    }
}