package org.example.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import org.example.model.Animal;
import org.example.model.Despesa;
import org.example.service.DespesaService;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DespesaController {
    @FXML private DatePicker campoData;
    @FXML private ComboBox<String> campoCategoria;
    @FXML private TextField campoValor;
    @FXML private TextField campoDescricao;
    @FXML private RadioButton opcaoAnimal;
    @FXML private RadioButton opcaoRateio;
    @FXML private ComboBox<Animal> campoAnimal;
    @FXML private Label mensagem;
    @FXML private TableView<Despesa> tabelaDespesas;
    @FXML private TableColumn<Despesa, LocalDate> colunaData;
    @FXML private TableColumn<Despesa, String> colunaCategoria;
    @FXML private TableColumn<Despesa, String> colunaDescricao;
    @FXML private TableColumn<Despesa, BigDecimal> colunaValor;
    @FXML private TableColumn<Despesa, String> colunaDestino;
    @FXML private DatePicker filtroInicio;
    @FXML private DatePicker filtroFim;
    @FXML private ComboBox<String> filtroCategoria;
    private final DespesaService service = new DespesaService();
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final DateTimeFormatter dataFormatada = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML public void initialize() {
        ToggleGroup grupo = new ToggleGroup();
        opcaoAnimal.setToggleGroup(grupo); opcaoRateio.setToggleGroup(grupo);
        campoData.setValue(LocalDate.now());
        campoCategoria.setItems(FXCollections.observableArrayList("Ração", "Mão de obra", "Medicamentos", "Outros"));
        campoCategoria.getSelectionModel().selectFirst();
        campoAnimal.setConverter(new StringConverter<>() {
            @Override public String toString(Animal animal) { return animal == null ? "" : animal.getNome() + (animal.getBrinco() == null ? "" : " • " + animal.getBrinco()); }
            @Override public Animal fromString(String value) { return null; }
        });
        filtroCategoria.setItems(FXCollections.observableArrayList("Todas as categorias", "Ração", "Mão de obra", "Medicamentos", "Outros"));
        filtroCategoria.getSelectionModel().selectFirst();
        filtroInicio.setValue(LocalDate.now().withDayOfMonth(1));
        filtroFim.setValue(LocalDate.now());
        configurarTabela(); carregarAnimais(); carregarHistorico(); atualizarModo();
    }

    private void configurarTabela() {
        colunaData.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().getDataLancamento()));
        colunaCategoria.setCellValueFactory(row -> new ReadOnlyStringWrapper(row.getValue().getCategoria()));
        colunaDescricao.setCellValueFactory(row -> new ReadOnlyStringWrapper(row.getValue().getDescricao() == null ? "—" : row.getValue().getDescricao()));
        colunaValor.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().getValor()));
        colunaDestino.setCellValueFactory(row -> new ReadOnlyStringWrapper(row.getValue().isRateioGeral() ? "Rateio entre vacas ativas" : nomeAnimal(row.getValue().getAnimal())));
        colunaData.setCellFactory(col -> new TableCell<>() { @Override protected void updateItem(LocalDate item, boolean empty) { super.updateItem(item, empty); setText(empty || item == null ? null : item.format(dataFormatada)); } });
        colunaValor.setCellFactory(col -> new TableCell<>() { @Override protected void updateItem(BigDecimal item, boolean empty) { super.updateItem(item, empty); setText(empty || item == null ? null : moeda.format(item)); } });
    }

    private String nomeAnimal(Animal animal) { return animal == null ? "—" : animal.getNome() + (animal.getBrinco() == null ? "" : " • " + animal.getBrinco()); }
    private void carregarAnimais() { campoAnimal.setItems(FXCollections.observableArrayList(service.listarAnimaisAtivos())); }
    private void carregarHistorico() {
        String categoria = filtroCategoria.getValue();
        if ("Todas as categorias".equals(categoria)) categoria = null;
        tabelaDespesas.setItems(FXCollections.observableArrayList(
                service.listarHistorico(categoria, filtroInicio.getValue(), filtroFim.getValue())));
    }

    @FXML private void filtrarHistorico() {
        try {
            carregarHistorico();
            mensagem.setText("");
        } catch (IllegalArgumentException e) {
            mensagem.setText(e.getMessage()); mensagem.setStyle("-fx-text-fill: #b42318;");
        }
    }

    @FXML private void atualizarModo() {
        boolean rateio = opcaoRateio.isSelected();
        campoAnimal.setDisable(rateio);
        if (rateio) campoAnimal.getSelectionModel().clearSelection();
    }

    @FXML private void registrar() {
        try {
            Despesa despesa = new Despesa();
            despesa.setDataLancamento(campoData.getValue());
            despesa.setCategoria(campoCategoria.getValue());
            despesa.setDescricao(campoDescricao.getText() == null || campoDescricao.getText().isBlank() ? null : campoDescricao.getText().trim());
            String valor = campoValor.getText().trim().replace("R$", "").replace(" ", "");
            if (valor.contains(",")) valor = valor.replace(".", "").replace(',', '.');
            despesa.setValor(new BigDecimal(valor));
            despesa.setAnimal(campoAnimal.getValue());
            service.registrar(despesa, opcaoRateio.isSelected());
            mensagem.setText("Despesa registrada com sucesso."); mensagem.setStyle("-fx-text-fill: #18794e;");
            campoValor.clear(); campoDescricao.clear(); carregarHistorico(); carregarAnimais();
        } catch (NumberFormatException e) {
            mensagem.setText("Informe um valor válido, por exemplo 250,00."); mensagem.setStyle("-fx-text-fill: #b42318;");
        } catch (IllegalArgumentException e) {
            mensagem.setText(e.getMessage()); mensagem.setStyle("-fx-text-fill: #b42318;");
        } catch (Exception e) {
            mensagem.setText("Não foi possível registrar a despesa."); mensagem.setStyle("-fx-text-fill: #b42318;");
            e.printStackTrace();
        }
    }
}
