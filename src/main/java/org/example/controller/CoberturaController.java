package org.example.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Region;
import org.example.ui.JanelaPopup;
import org.example.model.Cobertura;
import org.example.model.Animal;
import org.example.model.StatusGestacao;
import org.example.model.TipoCobertura;
import org.example.model.Parto;
import org.example.model.TipoParto;
import org.example.service.CoberturaService;
import org.example.service.PartoService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Comparator;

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
    @FXML private HBox painelCoberturas, painelPartos;
    @FXML private VBox abaCoberturas, abaPartos;
    @FXML private Label textoAbaCoberturas, textoAbaPartos;
    @FXML private Region sublinhadoCoberturas, sublinhadoPartos;
    @FXML private TableView<Parto> tabelaPartos;
    @FXML private TableColumn<Parto, Parto> partoMatriz, partoBezerro;
    @FXML private TableColumn<Parto, String> partoData, partoTipo, partoCobertura;
    @FXML private TableColumn<Parto, Void> partoAcoes;
    @FXML private TextField buscaPartos;
    @FXML private ComboBox<TipoParto> filtroTipoParto;
    @FXML private ComboBox<String> filtroBezerro;
    @FXML private VBox listaPartoEventos;
    @FXML private VBox avisosPartos;
    @FXML private Label mensagemParto;
    @FXML private Label subtituloReproducao;

    private final CoberturaService coberturaService = new CoberturaService();
    private final PartoService partoService = new PartoService();
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private List<Cobertura> coberturas = List.of();
    private List<Parto> partos = List.of();

    @FXML
    public void initialize() {
        configurarFiltros();
        configurarTabela();
        configurarTabelaPartos();
        configurarFiltrosParto();
        campoBusca.textProperty().addListener((obs, oldValue, newValue) -> aplicarFiltros());
        filtroTipo.valueProperty().addListener((obs, oldValue, newValue) -> aplicarFiltros());
        filtroStatus.valueProperty().addListener((obs, oldValue, newValue) -> aplicarFiltros());
        carregarCoberturas();
        carregarPartos();
        buscaPartos.textProperty().addListener((obs, oldValue, newValue) -> aplicarFiltrosParto());
    }

    private void configurarTabelaPartos() {
        tabelaPartos.setFixedCellSize(50);
        partoMatriz.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        partoMatriz.setCellFactory(coluna -> new TableCell<>() {
            private final Label nome = new Label();
            private final Label brinco = new Label();
            private final VBox conteudo = new VBox(2, nome, brinco);
            {
                brinco.getStyleClass().add("texto-secundario");
                brinco.setStyle("-fx-font-size: 10px;");
            }
            @Override protected void updateItem(Parto parto, boolean empty) {
                super.updateItem(parto, empty);
                setText(null);
                if (empty || parto == null) { setGraphic(null); return; }
                Animal matriz = parto.getCobertura().getAnimal();
                nome.setText(matriz.getNome());
                brinco.setText(matriz.getBrinco() == null ? "" : "Brinco " + matriz.getBrinco());
                conteudo.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                setGraphic(conteudo);
            }
        });
        partoData.setCellValueFactory(c -> new ReadOnlyStringWrapper(DATA.format(c.getValue().getDataParto())));
        partoTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(tipoPartoTabela(c.getValue().getTipoParto())));
        partoBezerro.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        partoCobertura.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCobertura().getTipoCobertura() == org.example.model.TipoCobertura.MONTA_NATURAL ? "Monta natural" : "Inseminação"));
        partoBezerro.setCellFactory(coluna -> new TableCell<>() {
            private final Label valor = new Label();
            private final Label brinco = new Label();
            private final VBox conteudo = new VBox(2, valor, brinco);
            {
                valor.setWrapText(true);
                brinco.getStyleClass().add("texto-secundario");
                brinco.setStyle("-fx-font-size: 10px;");
            }
            @Override protected void updateItem(Parto parto, boolean empty) {
                super.updateItem(parto, empty);
                getStyleClass().removeAll("status-pill", "status-pendente", "status-ativo");
                if (empty || parto == null) { setGraphic(null); return; }
                Animal bezerro = parto.getBezerro();
                if (bezerro == null) {
                    setText("Pendente");
                    setGraphic(null);
                    getStyleClass().addAll("status-pill", "status-pendente");
                } else {
                    setText(null);
                    valor.setText(bezerro.getNome() + (bezerro.getBrinco() == null ? "" : " - " + bezerro.getBrinco()));
                    brinco.setText("");
                    conteudo.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                    setGraphic(conteudo);
                }
            }
        });
        partoAcoes.setCellFactory(coluna -> new TableCell<>() {
            private final MenuButton menu = new MenuButton("⋮");
            {
                menu.getStyleClass().add("menu-acoes-parto");
                menu.setFocusTraversable(false);
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) { setGraphic(null); return; }
                Parto parto = getTableRow().getItem();
                menu.getItems().clear();
                MenuItem cadastro = new MenuItem(parto.getBezerro() == null ? "Cadastrar bezerro" : "Bezerro cadastrado");
                cadastro.setDisable(parto.getBezerro() != null);
                cadastro.setOnAction(event -> abrirCadastroBezerro(parto));
                menu.getItems().add(cadastro);
                setGraphic(menu);
            }
        });
    }

    private void configurarFiltrosParto() {
        filtroTipoParto.setItems(FXCollections.observableArrayList(TipoParto.values()));
        filtroTipoParto.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(TipoParto tipo) { return tipo == null ? "" : tipoPartoDescricao(tipo); }
            @Override public TipoParto fromString(String value) { return null; }
        });
        filtroTipoParto.valueProperty().addListener((obs, oldValue, newValue) -> aplicarFiltrosParto());
        filtroBezerro.setItems(FXCollections.observableArrayList("Todos", "Pendente", "Cadastrado"));
        filtroBezerro.setValue("Todos");
        filtroBezerro.valueProperty().addListener((obs, oldValue, newValue) -> aplicarFiltrosParto());
    }

    private String tipoPartoDescricao(TipoParto tipo) {
        return switch (tipo) {
            case NORMAL -> "Normal";
            case CESARIA -> "Cesária";
            case DISTOCICO -> "Distóxico/Com Complicações";
        };
    }

    private String tipoPartoTabela(TipoParto tipo) {
        return tipo == TipoParto.DISTOCICO ? "Distócico" : tipoPartoDescricao(tipo);
    }

    private void aplicarFiltrosParto() {
        if (tabelaPartos == null) return;
        String busca = buscaPartos.getText() == null ? "" : buscaPartos.getText().trim().toLowerCase(Locale.ROOT);
        TipoParto tipo = filtroTipoParto.getValue();
        String statusBezerro = filtroBezerro.getValue();
        var filtrados = partos.stream()
                .filter(p -> busca.isEmpty() || contemBusca(p.getCobertura().getAnimal().getNome(), busca)
                        || contemBusca(p.getCobertura().getAnimal().getBrinco(), busca)
                        || (p.getBezerro() != null && (contemBusca(p.getBezerro().getNome(), busca) || contemBusca(p.getBezerro().getBrinco(), busca))))
                .filter(p -> tipo == null || p.getTipoParto() == tipo)
                .filter(p -> statusBezerro == null || statusBezerro.equals("Todos")
                        || statusBezerro.equals("Pendente") && p.getBezerro() == null
                        || statusBezerro.equals("Cadastrado") && p.getBezerro() != null)
                .toList();
        tabelaPartos.setItems(FXCollections.observableArrayList(filtrados));
    }

    private boolean contemBusca(String valor, String busca) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(busca);
    }

    @FXML private void limparFiltrosParto() {
        buscaPartos.clear();
        filtroTipoParto.getSelectionModel().clearSelection();
        filtroBezerro.setValue("Todos");
        aplicarFiltrosParto();
    }

    private void renderizarEventosParto() {
        listaPartoEventos.getChildren().clear();
        List<EventoParto> eventos = new ArrayList<>();
        for (Parto p : partos) {
            String matriz = nomeComBrinco(p.getCobertura().getAnimal());
            eventos.add(new EventoParto(p.getDataParto(), "Parto registrado", matriz, "⚑", "evento-icone"));
            if (p.getBezerro() != null) {
                eventos.add(new EventoParto(p.getDataParto(), "Bezerro cadastrado", nomeComBrinco(p.getBezerro()), "▣", "evento-icone-bezerro"));
            }
        }
        for (Cobertura c : coberturas) {
            eventos.add(new EventoParto(c.getDataCobertura(), "Cobertura registrada", nomeComBrinco(c.getAnimal()), "♀", "evento-icone-cobertura"));
        }
        eventos.stream().sorted(Comparator.comparing(EventoParto::data).reversed()).limit(5).forEach(evento -> {
            Label icon = new Label(evento.icone());
            icon.getStyleClass().addAll("evento-icone", evento.classeIcone());
            VBox texto = new VBox(3, new Label(evento.titulo()),
                    new Label(evento.detalhe() + " · " + DATA.format(evento.data())));
            texto.getStyleClass().add("evento-texto");
            ((Label) texto.getChildren().get(0)).getStyleClass().add("evento-titulo");
            ((Label) texto.getChildren().get(1)).getStyleClass().add("evento-detalhe");
            HBox item = new HBox(10, icon, texto);
            item.getStyleClass().add("evento-linha");
            listaPartoEventos.getChildren().add(item);
        });
        if (listaPartoEventos.getChildren().isEmpty()) {
            Label vazio = new Label("Ainda não há partos registrados.");
            vazio.getStyleClass().add("texto-secundario");
            listaPartoEventos.getChildren().add(vazio);
        }
        avisosPartos.getChildren().clear();
        long vencidas = coberturas.stream().filter(c -> c.getStatusGestacao() == StatusGestacao.ATIVA)
                .filter(c -> coberturaService.calcularDataPrevistaParto(c.getDataCobertura()).isBefore(LocalDate.now())).count();
        long pendentes = partos.stream().filter(p -> p.getBezerro() == null).count();
        if (vencidas > 0) {
            Label aviso = new Label(vencidas + (vencidas == 1 ? " vaca com previsão de parto atrasada" : " vacas com previsão de parto atrasada"));
            aviso.getStyleClass().add("alerta-parto-vencido");
            avisosPartos.getChildren().add(aviso);
            Label detalhe = new Label("Verifique se a vaca já pariu e atualize o registro.");
            detalhe.getStyleClass().add("texto-alerta-parto");
            avisosPartos.getChildren().add(detalhe);
        }
        if (pendentes > 0) {
            Label aviso = new Label(pendentes + (pendentes == 1 ? " bezerro pendente de cadastro" : " bezerros pendentes de cadastro"));
            aviso.getStyleClass().add("alerta-bezerro-pendente");
            avisosPartos.getChildren().add(aviso);
            Label detalhe = new Label("Cadastre o bezerro e vincule-o à matriz.");
            detalhe.getStyleClass().add("texto-alerta-parto");
            avisosPartos.getChildren().add(detalhe);
        }
        if (avisosPartos.getChildren().isEmpty()) {
            Label vazio = new Label("Nenhum bezerro está pendente de cadastro.");
            vazio.getStyleClass().add("texto-secundario");
            avisosPartos.getChildren().add(vazio);
        }
    }

    private String nomeComBrinco(Animal animal) {
        return animal.getNome() + (animal.getBrinco() == null ? "" : " " + animal.getBrinco());
    }

    private record EventoParto(LocalDate data, String titulo, String detalhe, String icone, String classeIcone) { }

    private void abrirCadastroBezerro(Parto parto) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/parto-formulario.fxml"));
            Parent tela = loader.load();
            ((PartoFormularioController) loader.getController()).iniciarCadastroDireto(parto);
            JanelaPopup.showAndWait(tabelaPartos, tela);
            carregarPartos();
        } catch (IOException e) { mensagemParto.setText("Não foi possível abrir o cadastro do bezerro."); }
    }

    @FXML private void mostrarCoberturas() {
        subtituloReproducao.setText("Acompanhe as matrizes, coberturas e previsões de parto.");
        painelCoberturas.setVisible(true); painelCoberturas.setManaged(true);
        painelPartos.setVisible(false); painelPartos.setManaged(false);
        abaCoberturas.getStyleClass().setAll("aba-selecionada");
        abaPartos.getStyleClass().setAll("aba-indisponivel");
        textoAbaCoberturas.getStyleClass().setAll("aba-texto-ativa");
        textoAbaPartos.getStyleClass().setAll("aba-texto");
        sublinhadoCoberturas.getStyleClass().setAll("aba-sublinhado");
        sublinhadoPartos.getStyleClass().clear();
    }

    @FXML private void mostrarPartos() {
        subtituloReproducao.setText("Acompanhe matrizes, coberturas e partos.");
        painelCoberturas.setVisible(false); painelCoberturas.setManaged(false);
        painelPartos.setVisible(true); painelPartos.setManaged(true);
        abaCoberturas.getStyleClass().setAll("aba-indisponivel");
        abaPartos.getStyleClass().setAll("aba-selecionada");
        textoAbaCoberturas.getStyleClass().setAll("aba-texto");
        textoAbaPartos.getStyleClass().setAll("aba-texto-ativa");
        sublinhadoCoberturas.getStyleClass().clear();
        sublinhadoPartos.getStyleClass().setAll("aba-sublinhado");
        carregarPartos();
    }

    private void carregarPartos() {
        try {
            partos = partoService.listar();
            renderizarEventosParto();
            aplicarFiltrosParto();
            mensagemParto.setText("");
        }
        catch (RuntimeException e) { if (mensagemParto != null) mensagemParto.setText("Não foi possível carregar os partos."); }
    }

    @FXML private void abrirCadastroParto() {
        try {
            Parent tela = FXMLLoader.load(getClass().getResource("/view/parto-formulario.fxml"));
            JanelaPopup.showAndWait(tabelaPartos, tela);
            carregarCoberturas();
            carregarPartos();
        } catch (IOException e) { mensagemParto.setText("Não foi possível abrir o cadastro de parto."); }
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
