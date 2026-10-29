package org.example.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import org.example.model.Animal;
import org.example.model.Cobertura;
import org.example.model.Sexo;
import org.example.model.TipoCobertura;
import org.example.service.AnimalService;
import org.example.service.CoberturaService;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class CoberturaController {
    @FXML private ComboBox<Animal> campoAnimal;
    @FXML private DatePicker campoDataCobertura;
    @FXML private ComboBox<TipoCobertura> campoTipo;
    @FXML private Label labelDpp;
    @FXML private Label mensagem;
    @FXML private TableView<Cobertura> tabelaCoberturas;
    @FXML private TableColumn<Cobertura, String> colunaAnimal;
    @FXML private TableColumn<Cobertura, String> colunaBrinco;
    @FXML private TableColumn<Cobertura, String> colunaData;
    @FXML private TableColumn<Cobertura, String> colunaTipo;
    @FXML private TableColumn<Cobertura, String> colunaDpp;
    @FXML private TableColumn<Cobertura, String> colunaStatus;

    private final AnimalService animalService = new AnimalService();
    private final CoberturaService coberturaService = new CoberturaService();
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        campoAnimal.setItems(FXCollections.observableArrayList(
                animalService.listar("", false).stream().filter(a -> a.getSexo() == Sexo.FEMEA).toList()));
        campoAnimal.setConverter(new StringConverter<>() {
            @Override public String toString(Animal animal) {
                return animal == null ? "" : animal.getNome() + (animal.getBrinco() == null ? "" : " — " + animal.getBrinco());
            }
            @Override public Animal fromString(String value) { return null; }
        });
        campoTipo.setItems(FXCollections.observableArrayList(TipoCobertura.values()));
        campoTipo.setConverter(new StringConverter<>() {
            @Override public String toString(TipoCobertura tipo) {
                if (tipo == null) return "";
                return tipo == TipoCobertura.MONTA_NATURAL ? "Monta natural" : "Inseminação artificial";
            }
            @Override public TipoCobertura fromString(String value) { return null; }
        });
        campoDataCobertura.valueProperty().addListener((obs, oldValue, newValue) -> atualizarDpp());
        configurarTabela();
        carregarCoberturas();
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
                c.getValue().getStatusGestacao().name().equals("ATIVA") ? "Gestação ativa" : "Concluída"));
    }

    @FXML
    private void registrarCobertura() {
        try {
            Cobertura cobertura = new Cobertura();
            cobertura.setAnimal(campoAnimal.getValue());
            cobertura.setDataCobertura(campoDataCobertura.getValue());
            cobertura.setTipoCobertura(campoTipo.getValue());
            coberturaService.registrar(cobertura);
            mostrarMensagem("Cobertura registrada. DPP: " + DATA.format(
                    coberturaService.calcularDataPrevistaParto(cobertura.getDataCobertura())));
            campoAnimal.getSelectionModel().clearSelection();
            campoDataCobertura.setValue(null);
            campoTipo.getSelectionModel().clearSelection();
            atualizarDpp();
            carregarCoberturas();
        } catch (RuntimeException e) {
            mostrarMensagem(e.getMessage() == null ? "Não foi possível registrar a cobertura." : e.getMessage());
        }
    }

    @FXML private void atualizarLista() { carregarCoberturas(); }

    private void atualizarDpp() {
        labelDpp.setText(campoDataCobertura.getValue() == null ? "A DPP será calculada ao informar a data da cobertura."
                : "Data prevista do parto: " + DATA.format(coberturaService.calcularDataPrevistaParto(campoDataCobertura.getValue())));
    }

    private void carregarCoberturas() {
        try {
            tabelaCoberturas.setItems(FXCollections.observableArrayList(coberturaService.listar()));
        } catch (RuntimeException e) {
            mostrarMensagem("Não foi possível carregar as coberturas.");
        }
    }

    private String tipoDescricao(TipoCobertura tipo) {
        return tipo == TipoCobertura.MONTA_NATURAL ? "Monta natural" : "Inseminação artificial";
    }

    private void mostrarMensagem(String texto) { mensagem.setText(texto); }
}
