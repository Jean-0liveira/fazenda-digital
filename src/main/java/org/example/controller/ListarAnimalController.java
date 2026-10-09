package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.model.Animal;
import org.example.model.StatusAnimal;
import org.example.service.AnimalService;

import java.util.Optional;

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

    @FXML
    private TableColumn<Animal, Void> colunaAcoes;

    @FXML
    private TextField campoBusca;

    @FXML
    private CheckBox mostrarNaoAtivos;

    private final AnimalService animalService = new AnimalService();

    @FXML
    public void initialize() {
        colunaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colunaBrinco.setCellValueFactory(new PropertyValueFactory<>("brinco"));
        colunaCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colunaSexo.setCellValueFactory(new PropertyValueFactory<>("sexo"));
        colunaNascimento.setCellValueFactory(new PropertyValueFactory<>("dataNascimento"));
        colunaStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        configurarColunaAcoes();

        campoBusca.textProperty().addListener((observable, oldValue, newValue) -> carregarAnimais());
        mostrarNaoAtivos.selectedProperty().addListener((observable, oldValue, newValue) -> carregarAnimais());

        carregarAnimais();
    }

    private void carregarAnimais() {
        String busca = campoBusca.getText();
        if (busca == null) {
            busca = "";
        }

        tabelaAnimais.getItems().clear();
        tabelaAnimais.getItems().addAll(
                animalService.listar(busca, mostrarNaoAtivos.isSelected())
        );
    }

    private void configurarColunaAcoes() {
        colunaAcoes.setCellFactory(param -> new TableCell<>() {

            // Botões em texto para evitar quadrados no Windows
            private final Button botaoEditar = new Button("Editar");
            private final Button botaoRemover = new Button("Remover");
            private final ComboBox<StatusAnimal> comboStatus = new ComboBox<>();
            private final HBox container = new HBox(8);

            {
                // Aplicam a classe CSS que criámos anteriormente
                botaoEditar.getStyleClass().add("botao-secundario");
                botaoRemover.getStyleClass().add("botao-secundario");
                comboStatus.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D1D5DB; -fx-border-radius: 4px;");

                // Impede que os botões fiquem cortados
                botaoEditar.setMinWidth(Region.USE_PREF_SIZE);
                botaoRemover.setMinWidth(Region.USE_PREF_SIZE);
                comboStatus.setMinWidth(Region.USE_PREF_SIZE);

                comboStatus.getItems().addAll(StatusAnimal.values());
                container.getChildren().addAll(botaoEditar, botaoRemover, comboStatus);

                botaoEditar.setOnAction(event -> {
                    Animal animal = getTableRow().getItem();
                    if (animal != null) abrirEdicao(animal);
                });

                botaoRemover.setOnAction(event -> {
                    Animal animal = getTableRow().getItem();
                    if (animal != null) removerAnimal(animal);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                // proteção contra IndexOutOfBounds e ecrã limpo
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Animal animal = getTableRow().getItem();

                    // desliga temporariamente a ação da ComboBox para que o JavaFX a atualize sem conflitos
                    comboStatus.setOnAction(null);

                    // define o status visual
                    comboStatus.setValue(animal.getStatus());

                    // religa a ação, para reagir apenas quando o utilizador interagir
                    comboStatus.setOnAction(event -> {
                        Animal a = getTableRow().getItem();
                        if (a != null && a.getStatus() != comboStatus.getValue()) {
                            alterarStatus(a, comboStatus.getValue());
                        }
                    });

                    setGraphic(container);
                }
            }
        });
    }

    private void abrirEdicao(Animal animal) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/animal-edicao.fxml"));
            Parent root = loader.load();
            AnimalController controller = loader.getController();
            controller.carregarAnimal(animal);

            Stage stage = new Stage();
            stage.setTitle("Editar Animal");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            carregarAnimais();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void removerAnimal(Animal animal) {
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Remover animal");
        confirmacao.setHeaderText("Remover o animal " + animal.getNome() + "?");
        confirmacao.setContentText("Essa ação excluirá o animal definitivamente do banco de dados.");

        Optional<ButtonType> resultado = confirmacao.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                animalService.excluir(animal);
                carregarAnimais();
            } catch (IllegalArgumentException e) {
                mostrarErro(e.getMessage());
            }
        }
    }

    private void alterarStatus(Animal animal, StatusAnimal novoStatus) {
        StatusAnimal statusAnterior = animal.getStatus();
        if (statusAnterior == novoStatus) return;

        String mensagem = novoStatus == StatusAnimal.ATIVO
                ? "O animal voltará a ser considerado ativo."
                : "O animal será marcado como " + novoStatus + ".\n\nO brinco será removido e ficará disponível para outro animal.";

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Alterar status");
        confirmacao.setHeaderText("Alterar o status de " + animal.getNome() + "?");
        confirmacao.setContentText("De " + statusAnterior + " para " + novoStatus + ".\n\n" + mensagem);

        Optional<ButtonType> resultado = confirmacao.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                animalService.alterarStatus(animal, novoStatus);
            } catch (IllegalArgumentException e) {
                mostrarErro(e.getMessage());
            }
        }
        carregarAnimais();
    }

    private void mostrarErro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Erro");
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    @FXML
    private void abrirCadastro() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/animal.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Cadastrar Animal");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            carregarAnimais();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}