package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.model.Animal;
import org.example.model.StatusAnimal;
import org.example.service.AnimalService;

import java.util.Optional;

public class ListarAnimalController {

    @FXML private TableView<Animal> tabelaAnimais;
    @FXML private TableColumn<Animal, String> colunaNome;
    @FXML private TableColumn<Animal, String> colunaBrinco;
    @FXML private TableColumn<Animal, String> colunaCategoria;
    @FXML private TableColumn<Animal, String> colunaSexo;
    @FXML private TableColumn<Animal, String> colunaNascimento;
    @FXML private TableColumn<Animal, String> colunaStatus;
    @FXML private TableColumn<Animal, Void> colunaAcoes;
    @FXML private TextField campoBusca;
    @FXML private CheckBox mostrarNaoAtivos;

    private final AnimalService animalService = new AnimalService();

    @FXML
    public void initialize() {
        colunaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colunaBrinco.setCellValueFactory(new PropertyValueFactory<>("brinco"));
        colunaCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colunaSexo.setCellValueFactory(new PropertyValueFactory<>("sexo"));
        colunaNascimento.setCellValueFactory(new PropertyValueFactory<>("dataNascimento"));
        colunaStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        centralizarColunas();
        configurarColunaAcoes();

        campoBusca.textProperty().addListener(
                (observable, oldValue, newValue) -> carregarAnimais()
        );

        mostrarNaoAtivos.selectedProperty().addListener(
                (observable, oldValue, newValue) -> carregarAnimais()
        );

        carregarAnimais();
    }

    private void centralizarColunas() {
        centralizar(colunaNome);
        centralizar(colunaBrinco);
        centralizar(colunaCategoria);
        centralizar(colunaSexo);
        centralizar(colunaNascimento);
        centralizar(colunaStatus);
        centralizar(colunaAcoes);
    }

    private void centralizar(TableColumn<Animal, ?> coluna) {
        coluna.setStyle("-fx-alignment: CENTER;");
    }

    private void carregarAnimais() {
        String busca = campoBusca.getText();

        if (busca == null) {
            busca = "";
        }

        tabelaAnimais.getItems().setAll(
                animalService.listar(busca, mostrarNaoAtivos.isSelected())
        );
    }

    private void configurarColunaAcoes() {
        colunaAcoes.setCellFactory(param -> new TableCell<>() {
            private final Button botaoEditar = new Button("✎");
            private final Button botaoOpcoes = new Button("⋮");

            private final MenuItem itemStatus = new MenuItem();
            private final MenuItem itemRemover = new MenuItem("Remover");

            private final ContextMenu menu =
                    new ContextMenu(itemStatus, itemRemover);

            private final HBox container =
                    new HBox(10, botaoEditar, botaoOpcoes);

            {
                botaoEditar.getStyleClass().add("botao-secundario");
                botaoOpcoes.getStyleClass().add("botao-secundario");

                botaoEditar.setOnAction(event -> {
                    Animal animal = getTableRow().getItem();

                    if (animal != null) {
                        abrirEdicao(animal);
                    }
                });

                botaoOpcoes.setOnAction(event -> {
                    Animal animal = getTableRow().getItem();

                    if (animal == null) {
                        return;
                    }

                    itemStatus.setText(
                            animal.getStatus() == StatusAnimal.ATIVO
                                    ? "Inativar"
                                    : "Ativar"
                    );

                    menu.show(botaoOpcoes, Side.BOTTOM, 0, 0);
                });

                itemStatus.setOnAction(event -> {
                    Animal animal = getTableRow().getItem();

                    if (animal == null) {
                        return;
                    }

                    if (animal.getStatus() == StatusAnimal.ATIVO) {
                        abrirInativacao(animal);
                    } else {
                        confirmarAtivacao(animal);
                    }
                });

                itemRemover.setOnAction(event -> {
                    Animal animal = getTableRow().getItem();

                    if (animal != null) {
                        removerAnimal(animal);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || getTableRow() == null
                        || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    setGraphic(container);
                }
            }
        });
    }

    private void abrirInativacao(Animal animal) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/animal-inativacao.fxml")
            );

            Parent root = loader.load();

            AnimalController controller = loader.getController();
            controller.carregarAnimal(animal);

            Stage stage = new Stage();
            stage.setTitle("Inativar animal");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();

            carregarAnimais();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Não foi possível abrir a tela de inativação.");
        }
    }

    private void confirmarAtivacao(Animal animal) {
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Ativar animal");
        confirmacao.setHeaderText("Ativar " + animal.getNome() + "?");
        confirmacao.setContentText(
                "O animal voltará a ser considerado ativo."
        );

        Optional<ButtonType> resultado = confirmacao.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                animalService.alterarStatus(animal, StatusAnimal.ATIVO);
                carregarAnimais();
            } catch (Exception e) {
                mostrarErro("Não foi possível ativar o animal.");
                e.printStackTrace();
            }
        }
    }

    private void abrirEdicao(Animal animal) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/animal-edicao.fxml")
            );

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
            mostrarErro("Não foi possível abrir a edição do animal.");
        }
    }

    private void removerAnimal(Animal animal) {
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Remover animal");
        confirmacao.setHeaderText(
                "Remover o animal " + animal.getNome() + "?"
        );
        confirmacao.setContentText(
                "Essa ação excluirá o animal permanentemente."
        );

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
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/animal.fxml")
            );

            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Cadastrar Animal");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            carregarAnimais();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Não foi possível abrir o cadastro do animal.");
        }
    }

    @FXML
    private void abrirVendas() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/vendas-leite.fxml")
            );

            Parent root = loader.load();

            Stage stage = (Stage) tabelaAnimais.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("Fazenda Digital - Vendas");

        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Não foi possível abrir a tela de vendas.");
        }
    }
}
