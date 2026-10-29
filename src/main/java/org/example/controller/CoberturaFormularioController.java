package org.example.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.util.StringConverter;
import org.example.model.Animal;
import org.example.model.Cobertura;
import org.example.model.Sexo;
import org.example.model.TipoCobertura;
import org.example.service.AnimalService;
import org.example.service.CoberturaService;
import org.example.ui.JanelaPopup;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CoberturaFormularioController {
    @FXML private ComboBox<Animal> campoAnimal;
    @FXML private DatePicker campoDataCobertura;
    @FXML private ComboBox<TipoCobertura> campoTipo;
    @FXML private Label labelDpp;
    @FXML private Label mensagem;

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
        campoDataCobertura.valueProperty().addListener((obs, oldValue, newValue) -> atualizarDpp(newValue));
    }

    private void atualizarDpp(LocalDate dataCobertura) {
        labelDpp.setText(dataCobertura == null ? "A DPP será calculada ao informar a data da cobertura."
                : "Data prevista do parto: " + DATA.format(coberturaService.calcularDataPrevistaParto(dataCobertura)));
    }

    @FXML
    private void registrarCobertura() {
        try {
            Cobertura cobertura = new Cobertura();
            cobertura.setAnimal(campoAnimal.getValue());
            cobertura.setDataCobertura(campoDataCobertura.getValue());
            cobertura.setTipoCobertura(campoTipo.getValue());
            coberturaService.registrar(cobertura);
            fechar();
        } catch (RuntimeException e) {
            mensagem.setText(e.getMessage() == null ? "Não foi possível registrar a cobertura." : e.getMessage());
        }
    }

    @FXML private void cancelar() { fechar(); }

    private void fechar() {
        if (mensagem.getScene() != null && mensagem.getScene().getWindow() != null) {
            JanelaPopup.close(mensagem);
        }
    }
}
