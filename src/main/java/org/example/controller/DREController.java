package org.example.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.util.StringConverter;
import org.example.model.Animal;
import org.example.model.DREIndividual;
import org.example.service.DREService;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.Month;
import java.time.Year;
import java.time.format.TextStyle;
import java.util.Locale;

public class DREController {
    @FXML private ComboBox<Animal> campoAnimal;
    @FXML private ComboBox<Integer> campoMes;
    @FXML private ComboBox<Integer> campoAno;
    @FXML private Label labelAnimal;
    @FXML private Label labelPeriodo;
    @FXML private Label labelLitros;
    @FXML private Label labelPreco;
    @FXML private Label labelReceita;
    @FXML private Label labelCustosDiretos;
    @FXML private Label labelCustosRateados;
    @FXML private Label labelCustosTotais;
    @FXML private Label labelMargem;
    @FXML private Label labelResultado;
    @FXML private Label mensagem;

    private final DREService service = new DREService();
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final NumberFormat decimal = NumberFormat.getNumberInstance(new Locale("pt", "BR"));

    @FXML public void initialize() {
        campoAnimal.setItems(FXCollections.observableArrayList(service.listarVacasAtivas()));
        campoAnimal.setConverter(new StringConverter<>() {
            @Override public String toString(Animal animal) {
                return animal == null ? "" : animal.getNome() + (animal.getBrinco() == null ? "" : " • " + animal.getBrinco());
            }
            @Override public Animal fromString(String value) { return null; }
        });
        campoMes.setItems(FXCollections.observableArrayList(java.util.stream.IntStream.rangeClosed(1, 12).boxed().toList()));
        campoMes.setConverter(new StringConverter<>() {
            @Override public String toString(Integer mes) {
                return mes == null ? "" : Month.of(mes).getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
            }
            @Override public Integer fromString(String value) { return null; }
        });
        int anoAtual = Year.now().getValue();
        campoAno.setItems(FXCollections.observableArrayList(java.util.stream.IntStream.rangeClosed(anoAtual - 10, anoAtual + 1).boxed().toList()));
        campoMes.setValue(java.time.LocalDate.now().getMonthValue());
        campoAno.setValue(anoAtual);
        decimal.setMinimumFractionDigits(2);
        decimal.setMaximumFractionDigits(2);
        if (!campoAnimal.getItems().isEmpty()) campoAnimal.getSelectionModel().selectFirst();
    }

    @FXML private void gerarDre() {
        try {
            Animal animal = campoAnimal.getValue();
            DREIndividual dre = service.gerar(animal == null ? null : animal.getId(), campoMes.getValue(), campoAno.getValue());
            mostrar(dre);
            mensagem.setText("");
        } catch (RuntimeException e) {
            mensagem.setText(e.getMessage() == null ? "Não foi possível gerar a DRE." : e.getMessage());
            limparResultado();
        }
    }

    private void mostrar(DREIndividual dre) {
        labelAnimal.setText(dre.animal().getNome());
        labelPeriodo.setText(String.format("%02d/%d", dre.periodo().getMonthValue(), dre.periodo().getYear()));
        labelLitros.setText(decimal.format(dre.litrosProduzidos()) + " L");
        labelPreco.setText(moeda.format(dre.precoPorLitro()) + " / L");
        labelReceita.setText(moeda.format(dre.receita()));
        labelCustosDiretos.setText(moeda.format(dre.custosDiretos()));
        labelCustosRateados.setText(moeda.format(dre.custosRateados()));
        labelCustosTotais.setText(moeda.format(dre.custosTotais()));
        labelMargem.setText(moeda.format(dre.margemLiquida()));
        labelResultado.setText(dre.isPrejuizo() ? "Prejuízo / Não se paga" : "Lucro");
        labelResultado.getStyleClass().removeAll("alerta-prejuizo", "alerta-sucesso");
        labelResultado.getStyleClass().add(dre.isPrejuizo() ? "alerta-prejuizo" : "alerta-sucesso");
    }

    private void limparResultado() {
        for (Label label : new Label[]{labelAnimal, labelPeriodo, labelLitros, labelPreco, labelReceita,
                labelCustosDiretos, labelCustosRateados, labelCustosTotais, labelMargem}) label.setText("—");
        labelResultado.setText("Selecione os filtros e gere a DRE.");
        labelResultado.getStyleClass().removeAll("alerta-prejuizo", "alerta-sucesso");
    }
}
