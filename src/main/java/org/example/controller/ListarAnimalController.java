package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import org.example.ui.JanelaPopup;
import org.example.model.Animal;
import org.example.model.StatusAnimal;
import org.example.service.AnimalService;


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

            JanelaPopup.showAndWait(tabelaAnimais, root);

            carregarAnimais();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Não foi possível abrir a tela de inativação.");
        }
    }

    private void confirmarAtivacao(Animal animal) {
        if (JanelaPopup.showConfirmationAndWait(tabelaAnimais,
                "Ativar animal", "Ativar " + animal.getNome() + "? O animal voltará a ser considerado ativo.")) {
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

            JanelaPopup.showAndWait(tabelaAnimais, root);

            carregarAnimais();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Não foi possível abrir a edição do animal.");
        }
    }

    private void removerAnimal(Animal animal) {
        if (JanelaPopup.showConfirmationAndWait(tabelaAnimais,
                "Remover animal", "Remover o animal " + animal.getNome()
                        + "? Essa ação excluirá o animal permanentemente.")) {
            try {
                animalService.excluir(animal);
                carregarAnimais();
            } catch (IllegalArgumentException e) {
                mostrarErro(e.getMessage());
            }
        }
    }

    private void mostrarErro(String mensagem) {
        JanelaPopup.showMessageAndWait(tabelaAnimais, "Erro", mensagem);
    }

    @FXML
    private void abrirCadastro() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/animal.fxml")
            );

            Parent root = loader.load();

            JanelaPopup.showAndWait(tabelaAnimais, root);

            carregarAnimais();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Não foi possível abrir o cadastro do animal.");
        }
    }

}
