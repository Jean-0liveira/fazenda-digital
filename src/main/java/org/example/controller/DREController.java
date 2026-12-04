package org.example.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.util.StringConverter;
import org.example.model.Animal;
import org.example.model.DREIndividual;
import org.example.model.DREItemCusto;
import org.example.model.StatusLactacao;
import org.example.service.DREService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.Month;
import java.time.Year;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class DREController {
    @FXML private ComboBox<Animal> campoAnimal;
    @FXML private ComboBox<Integer> campoMes;
    @FXML private ComboBox<Integer> campoAno;
    @FXML private Label mensagem;
    @FXML private Label labelAnimal;
    @FXML private Label labelBrinco;
    @FXML private Label labelStatus;
    @FXML private Label labelMargemCard;
    @FXML private Label labelMargemPercentual;
    @FXML private Label labelPeriodoCard;
    @FXML private ProgressBar barraReceita;
    @FXML private ProgressBar barraCustos;
    @FXML private Label labelReceitaBarra;
    @FXML private Label labelCustosBarra;
    @FXML private Label labelMesResumo;
    @FXML private Label labelReceita;
    @FXML private Label labelReceitaInfo;
    @FXML private Label labelCustoDireto;
    @FXML private Label labelCustoDiretoInfo;
    @FXML private Label labelCustoRateado;
    @FXML private Label labelCustoRateadoInfo;
    @FXML private Label labelQuantidadeRateios;
    @FXML private Label labelMargemDemonstrativo;
    @FXML private Label labelTituloComposicao;
    @FXML private Label labelPercentualDiretos;
    @FXML private Label labelLegendaDiretos;
    @FXML private Label labelLegendaRateio;
    @FXML private PieChart graficoCustos;
    @FXML private Label labelPontoEquilibrio;
    @FXML private Label labelComparacaoEquilibrio;
    @FXML private Label labelInicioBarra;
    @FXML private Label labelFimBarra;
    @FXML private ProgressBar barraEquilibrio;
    @FXML private Pane cartaoMargem;

    private final DREService service = new DREService();
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final NumberFormat decimal = NumberFormat.getNumberInstance(new Locale("pt", "BR"));
    private final NumberFormat percentual = NumberFormat.getNumberInstance(new Locale("pt", "BR"));

    @FXML public void initialize() {
        campoAnimal.setItems(FXCollections.observableArrayList(service.listarVacasAtivas()));
        campoAnimal.setConverter(new StringConverter<>() {
            @Override public String toString(Animal animal) {
                return animal == null ? "" : animal.getNome() + (animal.getBrinco() == null ? "" : " · " + animal.getBrinco());
            }
            @Override public Animal fromString(String value) { return null; }
        });
        campoMes.setItems(FXCollections.observableArrayList(java.util.stream.IntStream.rangeClosed(1, 12).boxed().toList()));
        campoMes.setConverter(new StringConverter<>() {
            @Override public String toString(Integer mes) {
                if (mes == null) return "";
                String nome = Month.of(mes).getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
                return nome.substring(0, 1).toUpperCase(new Locale("pt", "BR")) + nome.substring(1);
            }
            @Override public Integer fromString(String value) { return null; }
        });
        int anoAtual = Year.now().getValue();
        campoAno.setItems(FXCollections.observableArrayList(java.util.stream.IntStream.rangeClosed(anoAtual - 10, anoAtual + 1).boxed().toList()));
        campoMes.setValue(java.time.LocalDate.now().getMonthValue());
        campoAno.setValue(anoAtual);
        decimal.setMinimumFractionDigits(1); decimal.setMaximumFractionDigits(1);
        percentual.setMinimumFractionDigits(1); percentual.setMaximumFractionDigits(1);
        graficoCustos.setLegendVisible(false);
        graficoCustos.setLabelsVisible(false);
        graficoCustos.setStartAngle(270);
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
        }
    }

    private void mostrar(DREIndividual dre) {
        String brinco = dre.animal().getBrinco() == null ? "Sem brinco" : "Brinco " + dre.animal().getBrinco();
        String lactacao = dre.animal().getStatusLactacao() == StatusLactacao.EM_LACTACAO ? "Vaca em lactação" : "Vaca";
        labelAnimal.setText(dre.animal().getNome());
        labelBrinco.setText(brinco + " · " + lactacao);
        labelStatus.setText(dre.isPrejuizo() ? "●  Prejuízo · não se paga" : "✓  Lucro · a vaca se paga");
        labelStatus.getStyleClass().removeAll("dre-status-lucro", "dre-status-prejuizo");
        labelStatus.getStyleClass().add(dre.isPrejuizo() ? "dre-status-prejuizo" : "dre-status-lucro");
        labelMargemCard.setText((dre.isPrejuizo() ? "− " : "+ ") + moeda.format(dre.margemLiquida()));
        BigDecimal margemPercentual = dre.receita().signum() == 0 ? BigDecimal.ZERO
                : dre.margemLiquida().multiply(BigDecimal.valueOf(100)).divide(dre.receita(), 1, RoundingMode.HALF_UP);
        labelMargemPercentual.setText(percentual.format(margemPercentual) + "% da receita do mês");
        String periodo = nomeMes(dre.periodo().getMonthValue()) + " / " + dre.periodo().getYear();
        labelPeriodoCard.setText(String.format("Período %02d/%02d/%d a %02d/%02d/%d",
                1, dre.periodo().getMonthValue(), dre.periodo().getYear(),
                dre.periodo().lengthOfMonth(), dre.periodo().getMonthValue(), dre.periodo().getYear()));
        labelMesResumo.setText(periodo);

        labelReceita.setText(moeda.format(dre.receita()));
        labelReceitaInfo.setText(decimal.format(dre.litrosProduzidos()) + " L × " + moeda.format(dre.precoPorLitro()) + " por litro");
        labelCustoDireto.setText(moeda.format(dre.custosDiretos()));
        labelCustoDiretoInfo.setText(textoCusto(dre.detalhesCustosDiretos(), "Nenhum custo direto no período"));
        labelCustoRateado.setText(moeda.format(dre.custosRateados()));
        labelCustoRateadoInfo.setText(dre.detalhesCustosRateados().size() + " despesas gerais rateadas neste período");
        labelQuantidadeRateios.setText(dre.detalhesCustosRateados().size() + " despesas  ›");
        labelMargemDemonstrativo.setText((dre.isPrejuizo() ? "− " : "+ ") + moeda.format(dre.margemLiquida()));

        BigDecimal custoMaximo = dre.receita().max(dre.custosTotais());
        barraReceita.setProgress(custoMaximo.signum() == 0 ? 0 : dre.receita().doubleValue() / custoMaximo.doubleValue());
        barraCustos.setProgress(custoMaximo.signum() == 0 ? 0 : dre.custosTotais().doubleValue() / custoMaximo.doubleValue());
        labelReceitaBarra.setText(moeda.format(dre.receita()));
        labelCustosBarra.setText(moeda.format(dre.custosTotais()));

        labelTituloComposicao.setText("Total de " + moeda.format(dre.custosTotais()));
        labelLegendaDiretos.setText(moeda.format(dre.custosDiretos()));
        labelLegendaRateio.setText(moeda.format(dre.custosRateados()));
        BigDecimal diretosPct = dre.custosTotais().signum() == 0 ? BigDecimal.ZERO
                : dre.custosDiretos().multiply(BigDecimal.valueOf(100)).divide(dre.custosTotais(), 0, RoundingMode.HALF_UP);
        labelPercentualDiretos.setText(diretosPct.setScale(0, RoundingMode.HALF_UP).toPlainString() + "%\ndiretos");
        graficoCustos.setData(FXCollections.observableArrayList(
                new PieChart.Data("Diretos", dre.custosDiretos().doubleValue()),
                new PieChart.Data("Rateio", dre.custosRateados().doubleValue())));

        BigDecimal equilibrio = dre.precoPorLitro().signum() == 0 ? BigDecimal.ZERO
                : dre.custosTotais().divide(dre.precoPorLitro(), 1, RoundingMode.HALF_UP);
        labelPontoEquilibrio.setText(decimal.format(equilibrio) + " L");
        BigDecimal diferenca = dre.litrosProduzidos().subtract(equilibrio);
        labelComparacaoEquilibrio.setText(dre.animal().getNome() + " produziu " + decimal.format(dre.litrosProduzidos())
                + " L, ou seja, " + decimal.format(diferenca.abs()) + " L " + (diferenca.signum() >= 0 ? "acima" : "abaixo") + " do mínimo.");
        labelInicioBarra.setText("0 L");
        labelFimBarra.setText(decimal.format(dre.litrosProduzidos()) + " L produzidos");
        barraEquilibrio.setProgress(equilibrio.signum() == 0 ? 1 : Math.min(1, Math.max(0,
                dre.litrosProduzidos().doubleValue() / equilibrio.doubleValue())));
        cartaoMargem.getStyleClass().removeAll("dre-card-prejuizo");
        if (dre.isPrejuizo()) cartaoMargem.getStyleClass().add("dre-card-prejuizo");
    }

    private String textoCusto(List<DREItemCusto> itens, String vazio) {
        if (itens.isEmpty()) return vazio;
        DREItemCusto item = itens.get(0);
        return item.descricao() + " · " + item.data().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private String nomeMes(int mes) {
        String nome = Month.of(mes).getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
        return nome.substring(0, 1).toUpperCase(new Locale("pt", "BR")) + nome.substring(1);
    }
}
