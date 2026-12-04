package org.example.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import org.example.model.Animal;
import org.example.model.Despesa;
import org.example.service.DespesaService;
import org.example.command.ExcluirDespesaCommand;
import org.example.ui.JanelaPopup;

import java.io.IOException;
import java.net.URL;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DespesaController {
    @FXML private Button botaoNovaDespesa;
    @FXML private DatePicker filtroInicio;
    @FXML private DatePicker filtroFim;
    @FXML private ComboBox<String> filtroAtribuicao;
    @FXML private ComboBox<String> filtroCategoria;
    @FXML private TextField campoBusca;
    @FXML private Label mensagem;
    @FXML private TableView<Despesa> tabelaDespesas;
    @FXML private TableColumn<Despesa, LocalDate> colunaData;
    @FXML private TableColumn<Despesa, String> colunaDescricao;
    @FXML private TableColumn<Despesa, String> colunaCategoria;
    @FXML private TableColumn<Despesa, String> colunaAtribuicao;
    @FXML private TableColumn<Despesa, BigDecimal> colunaValor;
    @FXML private TableColumn<Despesa, Despesa> colunaAcoes;

    private final DespesaService service = new DespesaService();
    private Stage janelaDespesa;
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final DateTimeFormatter dataFormatada = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML public void initialize() {
        filtroAtribuicao.setItems(FXCollections.observableArrayList("Todos", "Animal específico", "Rebanho"));
        filtroCategoria.setItems(FXCollections.observableArrayList("Todas as categorias", "Ração", "Medicamento", "Mão de obra", "Medicamentos", "Outros"));
        filtroAtribuicao.getSelectionModel().selectFirst();
        filtroCategoria.getSelectionModel().selectFirst();
        configurarTabela();
        observarFiltros();
        carregarHistorico();
    }

    private void observarFiltros() {
        // JavaFX properties notify these observers whenever the user changes a filter.
        filtroInicio.valueProperty().addListener((obs, anterior, atual) -> recarregarHistoricoAutomatico());
        filtroFim.valueProperty().addListener((obs, anterior, atual) -> recarregarHistoricoAutomatico());
        filtroAtribuicao.valueProperty().addListener((obs, anterior, atual) -> recarregarHistoricoAutomatico());
        filtroCategoria.valueProperty().addListener((obs, anterior, atual) -> recarregarHistoricoAutomatico());
        campoBusca.textProperty().addListener((obs, anterior, atual) -> recarregarHistoricoAutomatico());
    }

    private void configurarTabela() {
        colunaData.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().getDataLancamento()));
        colunaDescricao.setCellValueFactory(row -> new ReadOnlyStringWrapper(row.getValue().getDescricao() == null ? "—" : row.getValue().getDescricao()));
        colunaCategoria.setCellValueFactory(row -> new ReadOnlyStringWrapper(row.getValue().getCategoria()));
        colunaAtribuicao.setCellValueFactory(row -> new ReadOnlyStringWrapper(
                row.getValue().isRateioGeral() ? "Rateio geral" : nomeAnimal(row.getValue().getAnimal())));
        colunaValor.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().getValor()));
        colunaAcoes.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue()));

        colunaData.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty); setText(empty || item == null ? null : item.format(dataFormatada));
            }
        });
        colunaCategoria.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                Label badge = new Label(item);
                badge.getStyleClass().add("categoria-pill");
                if (item.toLowerCase().contains("ração")) badge.getStyleClass().add("categoria-racao");
                else if (item.toLowerCase().contains("medic")) badge.getStyleClass().add("categoria-medicamento");
                else badge.getStyleClass().add("categoria-mao-obra");
                setGraphic(badge);
            }
        });
        colunaValor.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty); setText(empty || item == null ? null : moeda.format(item));
                if (!empty) setStyle("-fx-font-weight: bold;");
            }
        });
        colunaAcoes.setCellFactory(col -> new TableCell<>() {
            private final Button menu = new Button("⋮");
            {
                menu.getStyleClass().add("menu-acoes-despesa");
                menu.setOnAction(event -> {
                    Despesa item = getItem();
                    if (item == null) return;
                    MenuItem detalhe = new MenuItem("Ver detalhes");
                    detalhe.setOnAction(action -> JanelaPopup.showMessageAndWait(menu, "Detalhes da despesa",
                            item.getDescricao() + "\n" + item.getCategoria() + " • " + item.getDataLancamento().format(dataFormatada)
                                    + "\nAtribuição: " + (item.isRateioGeral() ? "Rebanho" : nomeAnimal(item.getAnimal()))
                                    + "\nValor: " + moeda.format(item.getValor())));
                    MenuItem excluir = new MenuItem("Excluir");
                    excluir.setOnAction(action -> excluirDespesa(item, menu));
                    ContextMenu contextMenu = new ContextMenu(detalhe, excluir);
                    contextMenu.show(menu, javafx.geometry.Side.BOTTOM, 0, 0);
                });
            }
            @Override protected void updateItem(Despesa item, boolean empty) {
                super.updateItem(item, empty); setGraphic(empty ? null : menu); setAlignment(Pos.CENTER);
            }
        });
    }

    private void excluirDespesa(Despesa despesa, Button origem) {
        boolean confirmar = JanelaPopup.showConfirmationAndWait(origem, "Excluir despesa",
                "Deseja apagar \"" + despesa.getDescricao() + "\"? As apropriações desta despesa também serão removidas.");
        if (!confirmar) return;
        try {
            new ExcluirDespesaCommand(service, despesa.getId()).executar();
            carregarHistorico();
            mensagem.setText("");
        } catch (RuntimeException e) {
            JanelaPopup.showMessageAndWait(origem, "Erro ao excluir", e.getMessage() == null
                    ? "Não foi possível excluir a despesa." : e.getMessage());
        }
    }

    private String nomeAnimal(Animal animal) {
        return animal == null ? "—" : animal.getNome() + (animal.getBrinco() == null ? "" : " - " + animal.getBrinco());
    }

    @FXML private void aplicarFiltros() {
        try { carregarHistorico(); mensagem.setText(""); }
        catch (IllegalArgumentException e) { mensagem.setText(e.getMessage()); }
    }

    private void recarregarHistoricoAutomatico() {
        if (tabelaDespesas == null) return;
        try { carregarHistorico(); mensagem.setText(""); }
        catch (IllegalArgumentException e) { mensagem.setText(e.getMessage()); }
    }

    @FXML private void limparFiltros() {
        filtroInicio.setValue(null);
        filtroFim.setValue(null);
        filtroAtribuicao.getSelectionModel().selectFirst();
        filtroCategoria.getSelectionModel().selectFirst();
        campoBusca.clear();
        aplicarFiltros();
    }

    private void carregarHistorico() {
        String atribuicao = filtroAtribuicao.getValue();
        if ("Todos".equals(atribuicao)) atribuicao = null;
        String categoria = filtroCategoria.getValue();
        if ("Todas as categorias".equals(categoria)) categoria = null;
        tabelaDespesas.setItems(FXCollections.observableArrayList(service.listarHistorico(
                categoria, filtroInicio.getValue(), filtroFim.getValue(), atribuicao, campoBusca.getText())));
    }

    @FXML private void novaDespesa() {
        if (janelaDespesa != null && janelaDespesa.isShowing()) {
            janelaDespesa.toFront();
            janelaDespesa.requestFocus();
            return;
        }
        try {
            URL recurso = getClass().getResource("/view/despesa-formulario.fxml");
            if (recurso == null) throw new IOException("O arquivo do formulário não está disponível no classpath.");
            FXMLLoader loader = new FXMLLoader(recurso);
            Parent formulario = loader.load();
            DespesaFormularioController controller = loader.getController();
            controller.setAoSalvar(() -> {
                carregarHistorico();
                mostrarSucesso(controller.getDescricaoSalva(), controller.getValorSalvo());
            });
            janelaDespesa = JanelaPopup.abrirJanela(botaoNovaDespesa, formulario, "Lançar despesa");
            if (janelaDespesa != null) janelaDespesa.setOnHidden(event -> janelaDespesa = null);
        } catch (IOException e) {
            e.printStackTrace();
            Throwable causa = e.getCause() == null ? e : e.getCause();
            String detalhe = causa.getMessage() == null ? causa.getClass().getSimpleName() : causa.getMessage();
            JanelaPopup.showMessageAndWait(botaoNovaDespesa, "Erro", "Não foi possível abrir o formulário de despesas. " + detalhe);
        }
    }

    private void mostrarSucesso(String descricao, BigDecimal valor) {
        Label icone = new Label("✓"); icone.getStyleClass().add("sucesso-check");
        Label titulo = new Label("A despesa foi lançada com sucesso!");
        titulo.getStyleClass().add("sucesso-titulo"); titulo.setWrapText(true); titulo.setAlignment(Pos.CENTER);
        Label detalhe = new Label("A despesa " + descricao + ", de valor " + moeda.format(valor)
                + " foi lançada e já está disponível no histórico.");
        detalhe.getStyleClass().add("sucesso-detalhe"); detalhe.setWrapText(true); detalhe.setAlignment(Pos.CENTER);
        Button entendido = new Button("Entendi"); entendido.getStyleClass().add("botao-principal");
        VBox box = new VBox(18, icone, titulo, detalhe, entendido);
        box.setAlignment(Pos.CENTER); box.setPrefWidth(436); box.setPrefHeight(322); box.getStyleClass().add("modal-figma");
        box.setPadding(new javafx.geometry.Insets(26, 36, 28, 36));
        entendido.setOnAction(event -> JanelaPopup.close(entendido));
        JanelaPopup.showModalAndWait(botaoNovaDespesa, box);
    }
}
