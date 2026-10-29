package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import org.example.model.Cobertura;
import org.example.service.*;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Locale;

public class RelatoriosController {
    @FXML private DatePicker filtroInicio;
    @FXML private DatePicker filtroFim;
    @FXML private Label labelAnimais;
    @FXML private Label labelCoberturas;
    @FXML private Label labelMedicoes;
    @FXML private Label labelLitros;
    @FXML private Label labelColetas;
    @FXML private Label labelLitrosColetados;
    @FXML private Label labelVendas;
    @FXML private Label labelFaturamento;
    @FXML private Label mensagem;

    private final AnimalService animalService = new AnimalService();
    private final CoberturaService coberturaService = new CoberturaService();
    private final MedicaoLeiteService medicaoService = new MedicaoLeiteService();
    private final ColetaTanqueService coletaService = new ColetaTanqueService();
    private final VendaLeiteService vendaService = new VendaLeiteService();
    private final NumberFormat decimal = NumberFormat.getNumberInstance(new Locale("pt", "BR"));

    @FXML
    public void initialize() {
        decimal.setMinimumFractionDigits(2);
        decimal.setMaximumFractionDigits(2);
        LocalDate hoje = LocalDate.now();
        filtroInicio.setValue(hoje.withDayOfMonth(1));
        filtroFim.setValue(hoje);
        atualizar();
    }

    @FXML
    private void atualizar() {
        try {
            LocalDate inicio = filtroInicio.getValue();
            LocalDate fim = filtroFim.getValue();
            if (inicio == null || fim == null || inicio.isAfter(fim)) {
                throw new IllegalArgumentException("Informe um período válido.");
            }

            labelAnimais.setText(String.valueOf(animalService.listar("", false).size()));
            long coberturas = coberturaService.listar().stream()
                    .filter(c -> dentroDoPeriodo(c.getDataCobertura(), inicio, fim)).count();
            labelCoberturas.setText(String.valueOf(coberturas));

            BigDecimal litrosMedidos = BigDecimal.ZERO;
            long quantidadeMedicoes = 0;
            YearMonth mes = YearMonth.from(inicio);
            YearMonth ultimoMes = YearMonth.from(fim);
            while (!mes.isAfter(ultimoMes)) {
                var medicoes = medicaoService.listar(mes.getMonthValue(), mes.getYear());
                final YearMonth periodo = mes;
                var noPeriodo = medicoes.stream()
                        .filter(m -> !periodo.atEndOfMonth().isBefore(inicio) && !periodo.atDay(1).isAfter(fim))
                        .toList();
                quantidadeMedicoes += noPeriodo.size();
                litrosMedidos = litrosMedidos.add(noPeriodo.stream().map(m -> m.getLitros())
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
                mes = mes.plusMonths(1);
            }
            labelMedicoes.setText(String.valueOf(quantidadeMedicoes));
            labelLitros.setText(decimal.format(litrosMedidos) + " L");

            var coletas = coletaService.listar(inicio, fim);
            labelColetas.setText(String.valueOf(coletas.size()));
            labelLitrosColetados.setText(decimal.format(coletaService.totalLitros(inicio, fim)) + " L");

            var vendas = vendaService.listarVendas().stream()
                    .filter(v -> dentroDoPeriodo(v.getDataVenda(), inicio, fim)).toList();
            labelVendas.setText(String.valueOf(vendas.size()));
            BigDecimal faturamento = vendas.stream().map(v -> v.getValorTotal())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            labelFaturamento.setText("R$ " + decimal.format(faturamento));
            mensagem.setText("");
        } catch (RuntimeException e) {
            mensagem.setText(e.getMessage() == null ? "Não foi possível gerar o resumo do período." : e.getMessage());
        }
    }

    private boolean dentroDoPeriodo(LocalDate data, LocalDate inicio, LocalDate fim) {
        return data != null && !data.isBefore(inicio) && !data.isAfter(fim);
    }
}
