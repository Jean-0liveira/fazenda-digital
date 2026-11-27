package org.example.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import org.example.model.Animal;
import org.example.model.Categoria;
import org.example.model.Sexo;
import org.example.model.StatusLactacao;
import org.example.service.AnimalService;

import java.util.List;

public class LactacaoController {
    @FXML private Label totalEmLactacao;
    @FXML private Label totalSecas;
    @FXML private Label mensagem;
    @FXML private TableView<Animal> tabelaVacas;
    @FXML private TableColumn<Animal, String> colunaNome;
    @FXML private TableColumn<Animal, String> colunaBrinco;
    @FXML private TableColumn<Animal, String> colunaStatus;
    @FXML private TableColumn<Animal, Void> colunaAcao;
    @FXML private Button botaoAdicionar;

    private final AnimalService service = new AnimalService();

    @FXML
    private void initialize() {
        colunaNome.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getNome()));
        colunaBrinco.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().getBrinco() == null || d.getValue().getBrinco().isBlank()
                        ? "—" : d.getValue().getBrinco()));
        colunaStatus.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().getStatusLactacao() == StatusLactacao.EM_LACTACAO ? "Em lactação" : "Seca"));
        colunaAcao.setCellFactory(coluna -> new TableCell<>() {
            private final Button botao = new Button();
            {
                botao.getStyleClass().add("botao-secundario");
                botao.setOnAction(event -> alterarStatus(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Animal animal = getTableView().getItems().get(getIndex());
                botao.setText(animal.getStatusLactacao() == StatusLactacao.EM_LACTACAO
                        ? "Marcar seca" : "Iniciar lactação");
                setGraphic(botao);
            }
        });
        carregarVacas();
    }

    private void carregarVacas() {
        List<Animal> vacas = service.listar("", false).stream()
                .filter(a -> a.getSexo() == Sexo.FEMEA && a.getCategoria() == Categoria.ADULTO)
                .toList();
        tabelaVacas.setItems(FXCollections.observableArrayList(vacas));
        totalEmLactacao.setText(String.valueOf(vacas.stream()
                .filter(a -> a.getStatusLactacao() == StatusLactacao.EM_LACTACAO).count()));
        totalSecas.setText(String.valueOf(vacas.stream()
                .filter(a -> a.getStatusLactacao() == StatusLactacao.SECA).count()));
    }

    @FXML
    private void adicionarVaca() {
        List<Animal> disponiveis = service.listar("", false).stream()
                .filter(a -> a.getSexo() == Sexo.FEMEA && a.getCategoria() == Categoria.ADULTO
                        && a.getStatusLactacao() != StatusLactacao.EM_LACTACAO)
                .toList();
        if (disponiveis.isEmpty()) {
            mensagem.setText("Não há vacas adultas ativas disponíveis para iniciar a lactação.");
            return;
        }

        ComboBox<Animal> seletor = new ComboBox<>(FXCollections.observableArrayList(disponiveis));
        seletor.setMaxWidth(Double.MAX_VALUE);
        seletor.setPromptText("Selecione uma vaca");
        seletor.setConverter(new StringConverter<>() {
            @Override public String toString(Animal animal) {
                if (animal == null) return "";
                return animal.getNome() + (animal.getBrinco() == null || animal.getBrinco().isBlank()
                        ? "" : " (brinco " + animal.getBrinco() + ")");
            }
            @Override public Animal fromString(String value) { return null; }
        });
        Dialog<Animal> dialogo = new Dialog<>();
        dialogo.setTitle("Adicionar vaca à lactação");
        dialogo.setHeaderText("Selecione uma fêmea adulta ativa para iniciar a lactação.");
        dialogo.getDialogPane().setContent(seletor);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        dialogo.setResultConverter(botao -> botao == ButtonType.OK ? seletor.getValue() : null);
        dialogo.showAndWait().ifPresent(animal -> {
            try {
                service.alterarStatusLactacao(animal.getId(), StatusLactacao.EM_LACTACAO);
                mensagem.setText(animal.getNome() + " foi adicionada à lactação.");
                carregarVacas();
            } catch (RuntimeException e) {
                mensagem.setText(e.getMessage() == null
                        ? "Não foi possível adicionar a vaca à lactação." : e.getMessage());
            }
        });
    }

    private void alterarStatus(Animal animal) {
        StatusLactacao novoStatus = animal.getStatusLactacao() == StatusLactacao.EM_LACTACAO
                ? StatusLactacao.SECA : StatusLactacao.EM_LACTACAO;
        try {
            service.alterarStatusLactacao(animal.getId(), novoStatus);
            mensagem.setText(animal.getNome() + (novoStatus == StatusLactacao.SECA
                    ? " foi marcada como seca." : " entrou em lactação."));
            carregarVacas();
        } catch (IllegalArgumentException e) {
            mensagem.setText(e.getMessage());
        } catch (RuntimeException e) {
            mensagem.setText("Não foi possível atualizar o status de lactação.");
        }
    }
}
