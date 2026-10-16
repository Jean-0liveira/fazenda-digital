package org.example.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.model.VendaLeite;
import org.example.service.ConfiguracaoService;
import org.example.service.VendaLeiteService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class VendaLeiteController {

    @FXML private Label labelPrecoAtual;
    @FXML private Label labelValorEstimado;
    @FXML private Label mensagem;

    @FXML private DatePicker campoDataVenda;
    @FXML private TextField campoCliente;
    @FXML private TextField campoLitros;

    @FXML private DatePicker filtroDataInicial;
    @FXML private DatePicker filtroDataFinal;
    @FXML private TextField filtroCliente;

    @FXML private TableView<VendaLeite> tabelaVendas;
    @FXML private TableColumn<VendaLeite, LocalDate> colunaData;
    @FXML private TableColumn<VendaLeite, String> colunaCliente;
    @FXML private TableColumn<VendaLeite, BigDecimal> colunaLitros;
    @FXML private TableColumn<VendaLeite, BigDecimal> colunaPreco;
    @FXML private TableColumn<VendaLeite, BigDecimal> colunaTotal;
    @FXML private TableColumn<VendaLeite, Void> colunaAcoes;

    private final VendaLeiteService vendaService =
            new VendaLeiteService();

    private final ConfiguracaoService configuracaoService =
            new ConfiguracaoService();

    private BigDecimal precoAtual = BigDecimal.ZERO;

    private List<VendaLeite> todasAsVendas = new ArrayList<>();

    private final NumberFormat formatoMoeda =
            NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    private final NumberFormat formatoDecimal =
            NumberFormat.getNumberInstance(new Locale("pt", "BR"));

    private final DateTimeFormatter formatoData =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        formatoDecimal.setMinimumFractionDigits(2);
        formatoDecimal.setMaximumFractionDigits(2);

        configurarTabela();

        campoDataVenda.setValue(LocalDate.now());

        campoLitros.textProperty().addListener(
                (observable, antigo, novo) -> atualizarValorEstimado()
        );

        carregarPreco();
        carregarVendas();
    }

    private void configurarTabela() {
        colunaData.setCellValueFactory(
                dados -> new ReadOnlyObjectWrapper<>(
                        dados.getValue().getDataVenda()
                )
        );

        colunaCliente.setCellValueFactory(
                dados -> new ReadOnlyStringWrapper(
                        dados.getValue().getCliente() == null
                                ? "—"
                                : dados.getValue().getCliente()
                )
        );

        colunaLitros.setCellValueFactory(
                dados -> new ReadOnlyObjectWrapper<>(
                        dados.getValue().getLitros()
                )
        );

        colunaPreco.setCellValueFactory(
                dados -> new ReadOnlyObjectWrapper<>(
                        dados.getValue().getPrecoPorLitro()
                )
        );

        colunaTotal.setCellValueFactory(
                dados -> new ReadOnlyObjectWrapper<>(
                        dados.getValue().getValorTotal()
                )
        );

        colunaData.setCellFactory(coluna -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate data, boolean vazio) {
                super.updateItem(data, vazio);
                setText(vazio || data == null
                        ? null
                        : data.format(formatoData));
            }
        });

        colunaLitros.setCellFactory(coluna -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal valor, boolean vazio) {
                super.updateItem(valor, vazio);
                setText(vazio || valor == null
                        ? null
                        : formatoDecimal.format(valor));
            }
        });

        colunaPreco.setCellFactory(coluna -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal valor, boolean vazio) {
                super.updateItem(valor, vazio);
                setText(vazio || valor == null
                        ? null
                        : formatoMoeda.format(valor));
            }
        });

        colunaTotal.setCellFactory(coluna -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal valor, boolean vazio) {
                super.updateItem(valor, vazio);
                setText(vazio || valor == null
                        ? null
                        : formatoMoeda.format(valor));
            }
        });

        colunaAcoes.setCellFactory(coluna -> new TableCell<>() {
            private final Button botaoExcluir = new Button("🗑 Excluir");

            {
                botaoExcluir.setStyle(
                        "-fx-background-color: #FEE2E2;" +
                                "-fx-text-fill: #B91C1C;" +
                                "-fx-background-radius: 6px;" +
                                "-fx-cursor: hand;"
                );

                botaoExcluir.setOnAction(event -> {
                    VendaLeite venda = getTableView()
                            .getItems()
                            .get(getIndex());

                    confirmarExclusao(venda);
                });
            }

            @Override
            protected void updateItem(Void item, boolean vazio) {
                super.updateItem(item, vazio);
                setGraphic(vazio ? null : botaoExcluir);
            }
        });
    }

    private void carregarPreco() {
        try {
            precoAtual = configuracaoService.buscarPrecoPorLitro();

            labelPrecoAtual.setText(
                    formatoMoeda.format(precoAtual)
            );

            atualizarValorEstimado();

        } catch (Exception e) {
            precoAtual = BigDecimal.ZERO;
            labelPrecoAtual.setText("Não configurado");
            labelValorEstimado.setText("Valor estimado: —");
            mensagem.setText(
                    "Não foi possível carregar o preço por litro."
            );
        }
    }

    private void atualizarValorEstimado() {
        try {
            BigDecimal litros = converterLitros(
                    campoLitros.getText()
            );

            if (litros.compareTo(BigDecimal.ZERO) <= 0
                    || precoAtual.compareTo(BigDecimal.ZERO) <= 0) {
                labelValorEstimado.setText(
                        "Valor estimado: R$ 0,00"
                );
                return;
            }

            BigDecimal total = litros.multiply(precoAtual)
                    .setScale(2, RoundingMode.HALF_UP);

            labelValorEstimado.setText(
                    "Valor estimado: " + formatoMoeda.format(total)
            );

        } catch (RuntimeException e) {
            labelValorEstimado.setText("Valor estimado: —");
        }
    }

    @FXML
    private void registrarVenda() {
        try {
            LocalDate data = campoDataVenda.getValue();

            BigDecimal litros = converterLitros(
                    campoLitros.getText()
            );

            vendaService.registrarVenda(
                    data,
                    campoCliente.getText(),
                    litros
            );

            campoCliente.clear();
            campoLitros.clear();
            campoDataVenda.setValue(LocalDate.now());

            carregarPreco();
            carregarVendas();
            mensagem.setText("Venda registrada com sucesso!");

        } catch (NumberFormatException e) {
            mensagem.setText(
                    "Informe uma quantidade de litros válida. Ex.: 100,50."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {
            mensagem.setText(e.getMessage());

        } catch (Exception e) {
            mensagem.setText(
                    "Não foi possível registrar a venda."
            );
            e.printStackTrace();
        }
    }

    private BigDecimal converterLitros(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new NumberFormatException();
        }

        return new BigDecimal(
                texto.trim().replace(",", ".")
        );
    }

    private void carregarVendas() {
        try {
            todasAsVendas = vendaService.listarVendas();
            aplicarFiltros();

        } catch (Exception e) {
            mensagem.setText(
                    "Não foi possível carregar o histórico."
            );
            e.printStackTrace();
        }
    }

    @FXML
    private void aplicarFiltros() {
        LocalDate dataInicial = filtroDataInicial.getValue();
        LocalDate dataFinal = filtroDataFinal.getValue();

        if (dataInicial != null && dataFinal != null
                && dataInicial.isAfter(dataFinal)) {
            mensagem.setText(
                    "A data inicial não pode ser posterior à data final."
            );
            return;
        }

        String nomeCliente = filtroCliente.getText() == null
                ? ""
                : filtroCliente.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        List<VendaLeite> filtradas = todasAsVendas.stream()
                .filter(v -> dataInicial == null
                        || !v.getDataVenda().isBefore(dataInicial))
                .filter(v -> dataFinal == null
                        || !v.getDataVenda().isAfter(dataFinal))
                .filter(v -> nomeCliente.isEmpty()
                        || (v.getCliente() != null
                        && v.getCliente()
                        .toLowerCase(Locale.ROOT)
                        .contains(nomeCliente)))
                .collect(Collectors.toList());

        tabelaVendas.setItems(
                FXCollections.observableArrayList(filtradas)
        );

        mensagem.setText(
                filtradas.size() + " venda(s) encontrada(s)."
        );
    }

    @FXML
    private void limparFiltros() {
        filtroDataInicial.setValue(null);
        filtroDataFinal.setValue(null);
        filtroCliente.clear();

        tabelaVendas.setItems(
                FXCollections.observableArrayList(todasAsVendas)
        );

        mensagem.setText("Filtros removidos.");
    }

    private void confirmarExclusao(VendaLeite venda) {
        if (venda == null) {
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Excluir venda");
        confirmacao.setHeaderText("Tem certeza de que deseja excluir esta venda?");
        confirmacao.setContentText(
                "Cliente: " + (venda.getCliente() == null
                        ? "Não informado"
                        : venda.getCliente())
                        + "\nData: " + (venda.getDataVenda() == null
                        ? "Não informada"
                        : venda.getDataVenda().format(formatoData))
                        + "\nValor: " + formatoMoeda.format(
                        venda.getValorTotal())
                        + "\n\nEssa ação não poderá ser desfeita."
        );

        ButtonType botaoConfirmar = ButtonType.OK;
        ButtonType botaoCancelar = ButtonType.CANCEL;

        confirmacao.getButtonTypes().setAll(
                botaoConfirmar,
                botaoCancelar
        );

        confirmacao.showAndWait().ifPresent(resposta -> {
            if (resposta == botaoConfirmar) {
                excluirVenda(venda);
            }
        });
    }

    private void excluirVenda(VendaLeite venda) {
        try {
            vendaService.excluirVenda(venda.getId());

            todasAsVendas = vendaService.listarVendas();
            aplicarFiltros();

            mensagem.setText("Venda excluída com sucesso!");

        } catch (Exception e) {
            mensagem.setText("Não foi possível excluir a venda.");
            e.printStackTrace();

            mostrarErro(
                    "Não foi possível excluir a venda. Verifique o erro e tente novamente."
            );
        }
    }

    @FXML
    private void abrirConfiguracoes() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/view/configuracao.fxml"
                    )
            );

            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Configurações do preço do leite");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();

            carregarPreco();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro(
                    "Não foi possível abrir as configurações."
            );
        }
    }

    private void mostrarErro(String texto) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Erro");
        alerta.setHeaderText(null);
        alerta.setContentText(texto);
        alerta.showAndWait();
    }
}
