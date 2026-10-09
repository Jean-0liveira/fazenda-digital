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
import org.example.service.AnimalService;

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

    private final AnimalService animalService = new AnimalService();
    private Animal animalEmEdicao;

    @FXML
    public void initialize() {
        if (campoCategoria != null) {
            campoCategoria.getItems().addAll(Categoria.values());
        }
        if (campoSexo != null) {
            campoSexo.getItems().addAll(Sexo.values());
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

            // Opcional: Define a mensagem de sucesso (embora o popup vá fechar de seguida)
            mensagem.setText("Animal cadastrado com sucesso!");

            // COMANDO PARA FECHAR O POPUP AUTOMATICAMENTE APÓS O SUCESSO:
            Stage stage = (Stage) campoNome.getScene().getWindow();
            stage.close();

        } catch (IllegalArgumentException e) {
            mensagem.setText(e.getMessage());
        }
    }

    public void carregarAnimal(Animal animal) {
        this.animalEmEdicao = animal;
        campoNome.setText(animal.getNome());
        campoBrinco.setText(animal.getBrinco() != null ? animal.getBrinco() : "");
        campoCategoria.setValue(animal.getCategoria());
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

        try {
            animalService.editar(animalEmEdicao);
            mensagem.setText("Animal atualizado com sucesso!");
            fecharJanela();
        } catch (IllegalArgumentException e) {
            mensagem.setText(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        fecharJanela();
    }

    private void fecharJanela() {
        Stage stage = (Stage) campoNome.getScene().getWindow();
        stage.close();
    }
}