package org.example.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.ui.JanelaPopup;
import org.example.model.Cobertura;
import org.example.model.StatusGestacao;
import org.example.model.TipoCobertura;
import org.example.service.CoberturaService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class CoberturaController {
    @FXML private TextField campoBusca;
    @FXML private ComboBox<TipoCobertura> filtroTipo;
    @FXML private ComboBox<StatusGestacao> filtroStatus;
    @FXML private TableView<Cobertura> tabelaCoberturas;
    @FXML private TableColumn<Cobertura, String> colunaAnimal;
    @FXML private TableColumn<Cobertura, String> colunaBrinco;
    @FXML private TableColumn<Cobertura, String> colunaData;
    @FXML private TableColumn<Cobertura, String> colunaTipo;
    @FXML private TableColumn<Cobertura, String> colunaDpp;
    @FXML private TableColumn<Cobertura, String> colunaStatus;
    @FXML private Label mensagem;
    @FXML private Label labelAtencao;
    @FXML private VBox listaEventos;

    private final CoberturaService coberturaService = new CoberturaService();
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private List<Cobertura> coberturas = List.of();

    @FXML
    public void initialize() {
        configurarFiltros();
        configurarTabela();
        campoBusca.textProperty().addListener((obs, oldValue, newValue) -> aplicarFiltros());
        filtroTipo.valueProperty().addListener((obs, oldValue, newValue) -> aplicarFiltros());
        filtroStatus.valueProperty().addListener((obs, oldValue, newValue) -> aplicarFiltros());
        carregarCoberturas();
    }

    private void configurarFiltros() {
        filtroTipo.setItems(FXCollections.observableArrayList(TipoCobertura.values()));
        filtroTipo.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(TipoCobertura tipo) { return tipo == null ? "Todos os tipos" : tipoDescricao(tipo); }
            @Override public TipoCobertura fromString(String value) { return null; }
        });
        filtroTipo.setPromptText("Tipo de cobertura");
        filtroStatus.setItems(FXCollections.observableArrayList(StatusGestacao.values()));
        filtroStatus.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(StatusGestacao status) { return status == null ? "Todos os status" : status == StatusGestacao.ATIVA ? "Gestação ativa" : "Concluída"; }
            @Override public StatusGestacao fromString(String value) { return null; }
        });
        filtroStatus.setPromptText("Status da gestação");
    }

    private void configurarTabela() {
        colunaAnimal.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getAnimal().getNome()));
        colunaBrinco.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getAnimal().getBrinco() == null ? "—" : c.getValue().getAnimal().getBrinco()));
        colunaData.setCellValueFactory(c -> new ReadOnlyStringWrapper(DATA.format(c.getValue().getDataCobertura())));
        colunaTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(tipoDescricao(c.getValue().getTipoCobertura())));
        colunaDpp.setCellValueFactory(c -> new ReadOnlyStringWrapper(DATA.format(
                coberturaService.calcularDataPrevistaParto(c.getValue().getDataCobertura()))));
        colunaStatus.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getStatusGestacao() == StatusGestacao.ATIVA ? "Gestação ativa" : "Concluída"));
        colunaStatus.setCellFactory(column -> new TableCell<>() {
            @Override protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    getStyleClass().removeAll("status-pill", "status-ativo", "status-concluido");
                } else {
                    setText(status);
                    if (!getStyleClass().contains("status-pill")) getStyleClass().add("status-pill");
                    getStyleClass().removeAll("status-ativo", "status-concluido");
                    getStyleClass().add(status.equals("Gestação ativa") ? "status-ativo" : "status-concluido");
                }
            }
        });
    }

    @FXML
    private void abrirCadastro() {
        try {
            Parent tela = FXMLLoader.load(getClass().getResource("/view/cobertura-formulario.fxml"));
            JanelaPopup.showAndWait(tabelaCoberturas, tela);
            carregarCoberturas();
        } catch (IOException e) {
            mostrarMensagem("Não foi possível abrir o cadastro de cobertura.");
        }
    }

    @FXML private void atualizarLista() { carregarCoberturas(); }

    @FXML
    private void limparFiltros() {
        campoBusca.clear();
        filtroTipo.getSelectionModel().clearSelection();
        filtroStatus.getSelectionModel().clearSelection();
        aplicarFiltros();
    }

    private void carregarCoberturas() {
        try {
            coberturas = coberturaService.listar();
            renderizarEventos();
            atualizarAtencao();
            aplicarFiltros();
            mensagem.setText("");
        } catch (RuntimeException e) {
            mostrarMensagem("Não foi possível carregar as coberturas.");
        }
    }

    private void aplicarFiltros() {
        if (tabelaCoberturas == null) return;
        String busca = campoBusca.getText() == null ? "" : campoBusca.getText().trim().toLowerCase(Locale.ROOT);
        TipoCobertura tipo = filtroTipo.getValue();
        StatusGestacao status = filtroStatus.getValue();
        List<Cobertura> filtradas = coberturas.stream()
                .filter(c -> busca.isEmpty() || c.getAnimal().getNome().toLowerCase(Locale.ROOT).contains(busca)
                        || (c.getAnimal().getBrinco() != null && c.getAnimal().getBrinco().toLowerCase(Locale.ROOT).contains(busca)))
                .filter(c -> tipo == null || c.getTipoCobertura() == tipo)
                .filter(c -> status == null || c.getStatusGestacao() == status)
                .toList();
        tabelaCoberturas.setItems(FXCollections.observableArrayList(filtradas));
    }

    private void renderizarEventos() {
        listaEventos.getChildren().clear();
        coberturas.stream().limit(5).forEach(c -> {
            Label icon = new Label("♀");
            icon.getStyleClass().add("evento-icone");
            VBox texto = new VBox(3,
                    new Label("Cobertura registrada"),
                    new Label(c.getAnimal().getNome() + " · " + DATA.format(c.getDataCobertura())));
            texto.getStyleClass().add("evento-texto");
            ((Label) texto.getChildren().get(0)).getStyleClass().add("evento-titulo");
            ((Label) texto.getChildren().get(1)).getStyleClass().add("evento-detalhe");
            HBox item = new HBox(10, icon, texto);
            item.getStyleClass().add("evento-linha");
            listaEventos.getChildren().add(item);
        });
        if (listaEventos.getChildren().isEmpty()) {
            Label vazio = new Label("Ainda não há coberturas registradas.");
            vazio.getStyleClass().add("texto-secundario");
            listaEventos.getChildren().add(vazio);
        }
    }

    private void atualizarAtencao() {
        long vencidas = coberturas.stream().filter(c -> c.getStatusGestacao() == StatusGestacao.ATIVA)
                .filter(c -> coberturaService.calcularDataPrevistaParto(c.getDataCobertura()).isBefore(LocalDate.now())).count();
        labelAtencao.setText(vencidas == 0
                ? "Nenhuma previsão de parto está vencida."
                : vencidas + (vencidas == 1 ? " fêmea está" : " fêmeas estão") + " com previsão de parto vencida. Confira o cadastro.");
        labelAtencao.getStyleClass().removeAll("alerta-aviso", "alerta-sucesso");
        labelAtencao.getStyleClass().add(vencidas == 0 ? "alerta-sucesso" : "alerta-aviso");
    }

    private String tipoDescricao(TipoCobertura tipo) {
        return tipo == TipoCobertura.MONTA_NATURAL ? "Monta natural" : "Inseminação artificial";
    }

    private void mostrarMensagem(String texto) { mensagem.setText(texto); }
}
