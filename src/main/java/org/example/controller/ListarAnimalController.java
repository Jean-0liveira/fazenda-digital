package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.model.Animal;
import org.example.service.AnimalService;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ListarAnimalController {

    @FXML
    private TableView<Animal> tabelaAnimais;

    @FXML
    private TableColumn<Animal, String> colunaNome;

    @FXML
    private TableColumn<Animal, String> colunaBrinco;

    @FXML
    private TableColumn<Animal, String> colunaCategoria;

    @FXML
    private TableColumn<Animal, String> colunaSexo;

    @FXML
    private TableColumn<Animal, String> colunaNascimento;

    @FXML
    private TableColumn<Animal, String> colunaStatus;

    private final AnimalService animalService = new AnimalService();

    @FXML
    public void initialize() {

        colunaNome.setCellValueFactory(
                new PropertyValueFactory<>("nome")
        );

        colunaBrinco.setCellValueFactory(
                new PropertyValueFactory<>("brinco")
        );

        colunaCategoria.setCellValueFactory(
                new PropertyValueFactory<>("categoria")
        );

        colunaSexo.setCellValueFactory(
                new PropertyValueFactory<>("sexo")
        );

        colunaNascimento.setCellValueFactory(
                new PropertyValueFactory<>("dataNascimento")
        );

        colunaStatus.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );

        tabelaAnimais.getItems().addAll(
                animalService.listarTodos()
        );
    }

    @FXML
    private void abrirCadastro() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/animal.fxml")
            );

            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Cadastrar Animal");
            stage.setScene(new Scene(root));

            stage.initModality(Modality.APPLICATION_MODAL);

            stage.showAndWait();

            tabelaAnimais.getItems().clear();
            tabelaAnimais.getItems().addAll(
                    animalService.listarTodos()
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}