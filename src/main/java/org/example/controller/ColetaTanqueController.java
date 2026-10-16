package org.example.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.model.ColetaTanque;
import org.example.service.ColetaTanqueService;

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
    @FXML private Label tituloFormulario;
    @FXML private TextField campoPreco;
    @FXML private DatePicker campoData;
    @FXML private TextField campoLitros;
    @FXML private TextField campoObservacao;
    @FXML private Button botaoSalvar;
    @FXML private Button botaoCancelarEdicao;
    @FXML private DatePicker filtroInicio;
    @FXML private DatePicker filtroFim;

    @FXML private TableView<ColetaTanque> tabelaColetas;
    @FXML private TableColumn<ColetaTanque, LocalDate> colunaData;
    @FXML private TableColumn<ColetaTanque, BigDecimal> colunaLitros;
    @FXML private TableColumn<ColetaTanque, String> colunaObservacao;
    @FXML private TableColumn<ColetaTanque, Void> colunaAcoes;

    private final ColetaTanqueService service = new ColetaTanqueService();
    private final NumberFormat formatoDecimal = NumberFormat.getNumberInstance(Locale.of("pt", "BR"));
    private final NumberFormat formatoMoeda = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));
    private final DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ColetaTanque coletaEmEdicao;
    private BigDecimal totalAcumulado = BigDecimal.ZERO;

    @FXML
    public void initialize() {
        formatoDecimal.setMinimumFractionDigits(2);
        formatoDecimal.setMaximumFractionDigits(2);

        configurarTabela();
        definirMesAtual();
        campoData.setValue(LocalDate.now());

        campoPreco.textProperty().addListener((obs, antigo, novo) -> atualizarFaturamento());

        carregarPreco();
        carregarColetas();
    }

    private void configurarTabela() {
        colunaData.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getDataColeta()));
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
                botaoEditar.setOnAction(e -> editar(getTableView().getItems().get(getIndex())));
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
    private void salvar() {
        try {
            BigDecimal litros = converter(campoLitros.getText());

            if (coletaEmEdicao == null) {
                service.registrar(campoData.getValue(), litros, campoObservacao.getText());
                mensagem.setText("Coleta registrada com sucesso!");
            } else {
                service.atualizar(coletaEmEdicao.getId(), litros, campoObservacao.getText());
                mensagem.setText("Coleta atualizada com sucesso!");
            }

            limparFormulario();
            carregarColetas();
        } catch (NumberFormatException e) {
            mensagem.setText("Informe uma quantidade válida. Ex.: 350,50.");
        } catch (IllegalArgumentException e) {
            mensagem.setText(e.getMessage());
        } catch (Exception e) {
            mensagem.setText("Não foi possível salvar a coleta.");
            e.printStackTrace();
        }
    }

    private void editar(ColetaTanque coleta) {
        coletaEmEdicao = coleta;
        campoData.setValue(coleta.getDataColeta());
        campoData.setDisable(true);
        campoLitros.setText(coleta.getLitrosDia().toPlainString().replace('.', ','));
        campoObservacao.setText(coleta.getObservacao() == null ? "" : coleta.getObservacao());
        tituloFormulario.setText("Editar coleta de " + coleta.getDataColeta().format(formatoData));
        botaoSalvar.setText("Salvar alteração");
        botaoCancelarEdicao.setVisible(true);
        botaoCancelarEdicao.setManaged(true);
        mensagem.setText("");
    }

    @FXML
    private void cancelarEdicao() {
        limparFormulario();
        mensagem.setText("");
    }

    private void limparFormulario() {
        coletaEmEdicao = null;
        campoData.setDisable(false);
        campoData.setValue(LocalDate.now());
        campoLitros.clear();
        campoObservacao.clear();
        tituloFormulario.setText("Lançar coleta do dia");
        botaoSalvar.setText("Registrar coleta");
        botaoCancelarEdicao.setVisible(false);
        botaoCancelarEdicao.setManaged(false);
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