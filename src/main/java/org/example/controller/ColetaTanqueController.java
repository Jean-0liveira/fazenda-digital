package org.example.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import org.example.model.ColetaTanque;
import org.example.model.TurnoColeta;
import org.example.service.ColetaTanqueService;
import org.example.ui.JanelaPopup;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class ColetaTanqueController {

    @FXML private Label labelAcumulado;
    @FXML private Label labelFaturamento;
    @FXML private Label mensagem;
    @FXML private TextField campoPreco;
    @FXML private Button botaoRegistrar;
    @FXML private DatePicker filtroInicio;
    @FXML private DatePicker filtroFim;

    @FXML private TableView<ColetaTanque> tabelaColetas;
    @FXML private TableColumn<ColetaTanque, LocalDate> colunaData;
    @FXML private TableColumn<ColetaTanque, TurnoColeta> colunaTurno;
    @FXML private TableColumn<ColetaTanque, String> colunaAnimal;
    @FXML private TableColumn<ColetaTanque, BigDecimal> colunaLitros;
    @FXML private TableColumn<ColetaTanque, String> colunaObservacao;
    @FXML private TableColumn<ColetaTanque, Void> colunaAcoes;

    private final ColetaTanqueService service = new ColetaTanqueService();
    private final NumberFormat formatoDecimal = NumberFormat.getNumberInstance(Locale.of("pt", "BR"));
    private final NumberFormat formatoMoeda = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));
    private final DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private BigDecimal totalAcumulado = BigDecimal.ZERO;

    @FXML
    public void initialize() {
        formatoDecimal.setMinimumFractionDigits(2);
        formatoDecimal.setMaximumFractionDigits(2);

        configurarTabela();
        definirMesAtual();

        campoPreco.textProperty().addListener((obs, antigo, novo) -> atualizarFaturamento());

        carregarPreco();
        carregarColetas();
    }

    private void configurarTabela() {
        colunaData.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getDataColeta()));
        colunaTurno.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getTurno()));
        colunaAnimal.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().getAnimal() == null ? "—" : d.getValue().getAnimal().getNome()));
        colunaLitros.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getLitrosDia()));
        colunaObservacao.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().getObservacao() == null ? "—" : d.getValue().getObservacao()
        ));

        colunaData.setCellFactory(coluna -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate data, boolean vazio) {
                super.updateItem(data, vazio);
                setText(vazio || data == null ? null : data.format(formatoData));
            }
        });

        colunaLitros.setCellFactory(coluna -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal valor, boolean vazio) {
                super.updateItem(valor, vazio);
                setText(vazio || valor == null ? null : formatoDecimal.format(valor));
            }
        });

        colunaAcoes.setCellFactory(coluna -> new TableCell<>() {
            private final Button botaoEditar = new Button("✏ Editar");

            {
                botaoEditar.getStyleClass().add("botao-secundario");
                botaoEditar.setOnAction(e -> abrirFormulario(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean vazio) {
                super.updateItem(item, vazio);
                setGraphic(vazio ? null : botaoEditar);
            }
        });
    }

    private void definirMesAtual() {
        YearMonth mes = YearMonth.now();
        filtroInicio.setValue(mes.atDay(1));
        filtroFim.setValue(mes.atEndOfMonth());
    }

    private void carregarPreco() {
        try {
            campoPreco.setText(service.buscarPrecoLitro().toPlainString().replace('.', ','));
        } catch (Exception e) {
            mensagem.setText("Não foi possível carregar o preço por litro.");
            e.printStackTrace();
        }
    }

    private void carregarColetas() {
        try {
            LocalDate inicio = filtroInicio.getValue();
            LocalDate fim = filtroFim.getValue();

            List<ColetaTanque> coletas = service.listar(inicio, fim);
            totalAcumulado = service.totalLitros(inicio, fim);

            tabelaColetas.setItems(FXCollections.observableArrayList(coletas));
            labelAcumulado.setText(formatoDecimal.format(totalAcumulado) + " L");
            atualizarFaturamento();
        } catch (IllegalArgumentException e) {
            mensagem.setText(e.getMessage());
        } catch (Exception e) {
            mensagem.setText("Não foi possível carregar as coletas.");
            e.printStackTrace();
        }
    }

    private void atualizarFaturamento() {
        try {
            BigDecimal preco = converter(campoPreco.getText());
            labelFaturamento.setText(formatoMoeda.format(service.calcularFaturamento(totalAcumulado, preco)));
        } catch (RuntimeException e) {
            labelFaturamento.setText("—");
        }
    }

    private BigDecimal converter(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new NumberFormatException();
        }
        return new BigDecimal(texto.trim().replace(",", "."));
    }

    @FXML
    private void salvarPreco() {
        try {
            service.atualizarPrecoLitro(converter(campoPreco.getText()));
            mensagem.setText("Preço por litro atualizado.");
        } catch (NumberFormatException e) {
            mensagem.setText("Informe um preço válido. Ex.: 2,15.");
        } catch (IllegalArgumentException e) {
            mensagem.setText(e.getMessage());
        } catch (Exception e) {
            mensagem.setText("Não foi possível salvar o preço.");
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirCadastro() {
        abrirFormulario(null);
    }

    private void abrirFormulario(ColetaTanque coleta) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/coleta-tanque-formulario.fxml"));
            Parent formulario = loader.load();
            ColetaTanqueFormularioController controller = loader.getController();
            controller.carregarColeta(coleta);
            JanelaPopup.showAndWait(botaoRegistrar, formulario);
            carregarColetas();
        } catch (IOException e) {
            mensagem.setText("Não foi possível salvar a coleta.");
            e.printStackTrace();
        }
    }

    @FXML
    private void aplicarFiltro() {
        mensagem.setText("");
        carregarColetas();
    }

    @FXML
    private void mesAtual() {
        definirMesAtual();
        mensagem.setText("");
        carregarColetas();
    }
}
