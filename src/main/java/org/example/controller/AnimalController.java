package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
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

    @FXML
    public void initialize() {
        campoCategoria.getItems().addAll(Categoria.values());
        campoSexo.getItems().addAll(Sexo.values());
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
}