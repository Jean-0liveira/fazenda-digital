package org.example.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.model.ItemRankingLeite;
import org.example.model.Animal;
import org.example.service.AnimalService;
import org.example.service.RankingLeiteService;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

public class RankingLeiteController {
    @FXML private ComboBox<Animal> campoVaca;
    @FXML private ComboBox<Integer> campoMes;
    @FXML private ComboBox<Integer> campoAno;
    @FXML private Label labelTotal;
    @FXML private Label labelQuantidade;
    @FXML private Label labelMaior;
    @FXML private Label labelMaiorLitros;
    @FXML private Label labelMenor;
    @FXML private Label labelMenorLitros;
    @FXML private Label labelPeriodo;
    @FXML private Label mensagemVazia;
    @FXML private Label mensagem;
    @FXML private HBox rankingCabecalho;
    @FXML private VBox listaTop;
    @FXML private VBox listaBottom;
    @FXML private VBox blocoDestaques;
    @FXML private VBox blocoCompleto;
    @FXML private Button botaoClassificacao;

    private final RankingLeiteService service = new RankingLeiteService();
    private final AnimalService animalService = new AnimalService();
    private final NumberFormat litrosFormat = NumberFormat.getNumberInstance(new Locale("pt", "BR"));
    private List<ItemRankingLeite> ranking = List.of();
    private List<Animal> vacasEmLactacao = List.of();
    private boolean classificacaoCompleta;

    @FXML
    public void initialize() {
        Locale ptBr = new Locale("pt", "BR");
        vacasEmLactacao = animalService.listarVacasEmLactacao();
        campoVaca.setItems(FXCollections.observableArrayList(vacasEmLactacao));
        campoVaca.setConverter(new StringConverter<>() {
            @Override public String toString(Animal animal) {
                if (animal == null) return "";
                return animal.getNome() + (animal.getBrinco() == null || animal.getBrinco().isBlank()
                        ? "" : " · " + animal.getBrinco());
            }
            @Override public Animal fromString(String value) { return null; }
        });
        if (!vacasEmLactacao.isEmpty()) campoVaca.getSelectionModel().selectFirst();
        campoMes.setItems(FXCollections.observableArrayList(IntStream.rangeClosed(1, 12).boxed().toList()));
        campoMes.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Integer mes) {
                if (mes == null) return "";
                String nome = Month.of(mes).getDisplayName(TextStyle.FULL, ptBr);
                return nome.substring(0, 1).toUpperCase(ptBr) + nome.substring(1);
            }
            @Override public Integer fromString(String value) { return null; }
        });
        int anoAtual = Year.now().getValue();
        campoAno.setItems(FXCollections.observableArrayList(
                IntStream.rangeClosed(anoAtual - 10, anoAtual).boxed().toList()));
        LocalDate hoje = LocalDate.now();
        campoMes.setValue(hoje.getMonthValue());
        campoAno.setValue(hoje.getYear());
        litrosFormat.setMinimumFractionDigits(0);
        litrosFormat.setMaximumFractionDigits(2);
        litrosFormat.setGroupingUsed(false);
        consultar();
    }

    @FXML
    private void consultar() {
        if (campoMes.getValue() == null || campoAno.getValue() == null) {
            mensagem.setText("Selecione o mês e o ano para consultar o ranking.");
            return;
        }
        try {
            int mes = campoMes.getValue();
            int ano = campoAno.getValue();
            ranking = service.gerarRanking(mes, ano);
            if (campoVaca.getValue() == null && !ranking.isEmpty()) {
                selecionarVacaNoCombo(ranking.getFirst().animalId());
            }
            labelPeriodo.setText("Produção total por vaca · " + nomeMes(mes) + " de " + ano);
            mensagem.setText("");
            mostrarResumo();
            mostrarDestaques();
            mostrarClassificacaoCompleta();
            atualizarExibicao();
        } catch (RuntimeException e) {
            mensagem.setText(e.getMessage() == null ? "Não foi possível consultar o ranking." : e.getMessage());
        }
    }

    @FXML
    private void selecionarVaca() {
        Animal selecionada = campoVaca.getValue();
        if (selecionada == null) return;
        labelMaior.setText(selecionada.getNome());
        ItemRankingLeite resultado = ranking.stream()
                .filter(item -> item.animalId().equals(selecionada.getId()))
                .findFirst().orElse(null);
        labelMaiorLitros.setText(resultado == null
                ? "Sem coleta no período" : formatarLitros(resultado.litros()) + " no período");
    }

    private void selecionarVacaNoCombo(Long animalId) {
        vacasEmLactacao.stream().filter(animal -> animal.getId().equals(animalId))
                .findFirst().ifPresent(animal -> campoVaca.setValue(animal));
    }

    @FXML
    private void alternarClassificacao() {
        classificacaoCompleta = !classificacaoCompleta;
        atualizarExibicao();
    }

    private void mostrarResumo() {
        labelTotal.setText(formatarLitros(service.totalProduzido(ranking)));
        labelQuantidade.setText(vacasEmLactacao.size()
                + (vacasEmLactacao.size() == 1 ? " vaca em lactação" : " vacas em lactação"));
        if (ranking.isEmpty()) {
            Animal selecionada = campoVaca.getValue();
            labelMaior.setText(selecionada == null ? "—" : selecionada.getNome());
            labelMaiorLitros.setText(selecionada == null ? "Sem produção" : "Sem coleta no período");
            labelMenor.setText("—");
            labelMenorLitros.setText("Sem produção");
            return;
        }
        ItemRankingLeite menor = ranking.getLast();
        if (campoVaca.getValue() == null) selecionarVacaNoCombo(ranking.getFirst().animalId());
        selecionarVaca();
        labelMenor.setText(menor.nomeAnimal());
        labelMenorLitros.setText(formatarLitros(menor.litros()) + " no período");
    }

    private void mostrarDestaques() {
        listaTop.getChildren().clear();
        listaBottom.getChildren().clear();
        if (ranking.isEmpty()) return;

        BigDecimal maiorVolume = ranking.getFirst().litros();
        int quantidadeTop = Math.min(5, ranking.size());
        for (int i = 0; i < quantidadeTop; i++) {
            listaTop.getChildren().add(criarLinha(ranking.get(i), maiorVolume, "ranking-linha-top"));
        }

        int inicioBottom = Math.max(0, ranking.size() - 5);
        for (int i = inicioBottom; i < ranking.size(); i++) {
            listaBottom.getChildren().add(criarLinha(ranking.get(i), maiorVolume, "ranking-linha-bottom"));
        }
    }

    private void mostrarClassificacaoCompleta() {
        blocoCompleto.getChildren().clear();
        BigDecimal maiorVolume = ranking.isEmpty() ? BigDecimal.ZERO : ranking.getFirst().litros();
        for (ItemRankingLeite item : ranking) {
            blocoCompleto.getChildren().add(criarLinha(item, maiorVolume, "ranking-linha-completa"));
        }
    }

    private HBox criarLinha(ItemRankingLeite item, BigDecimal maiorVolume, String estilo) {
        Label posicao = new Label(String.valueOf(item.posicao()));
        posicao.getStyleClass().add("ranking-posicao");
        posicao.setPrefWidth(62);
        Label nome = new Label(item.nomeAnimal());
        nome.getStyleClass().add("ranking-nome");
        nome.setPrefWidth(190);
        Label brinco = new Label(item.brinco() == null || item.brinco().isBlank() ? "—" : item.brinco());
        brinco.getStyleClass().add("ranking-brinco");
        brinco.setPrefWidth(110);
        Label volume = new Label(formatarLitros(item.litros()));
        volume.getStyleClass().add("ranking-volume");
        volume.setPrefWidth(90);
        ProgressBar barra = new ProgressBar(maiorVolume.signum() == 0 ? 0
                : item.litros().doubleValue() / maiorVolume.doubleValue());
        barra.setMaxWidth(Double.MAX_VALUE);
        barra.getStyleClass().add("ranking-barra");
        HBox.setHgrow(barra, javafx.scene.layout.Priority.ALWAYS);
        HBox linha = new HBox(12, posicao, nome, brinco, volume, barra);
        linha.setAlignment(Pos.CENTER_LEFT);
        linha.getStyleClass().addAll("ranking-linha", estilo);
        return linha;
    }

    private void atualizarExibicao() {
        boolean temProducao = !ranking.isEmpty();
        rankingCabecalho.setVisible(temProducao);
        rankingCabecalho.setManaged(temProducao);
        blocoDestaques.setVisible(temProducao && !classificacaoCompleta);
        blocoDestaques.setManaged(temProducao && !classificacaoCompleta);
        blocoCompleto.setVisible(temProducao && classificacaoCompleta);
        blocoCompleto.setManaged(temProducao && classificacaoCompleta);
        mensagemVazia.setVisible(!temProducao);
        mensagemVazia.setManaged(!temProducao);
        botaoClassificacao.setVisible(temProducao);
        botaoClassificacao.setManaged(temProducao);
        botaoClassificacao.setText(classificacaoCompleta
                ? "Voltar aos destaques  ‹" : "Ver classificação completa  ›");
    }

    private String nomeMes(int mes) {
        String nome = Month.of(mes).getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
        return nome.substring(0, 1).toUpperCase(new Locale("pt", "BR")) + nome.substring(1);
    }

    private String formatarLitros(BigDecimal litros) {
        return litrosFormat.format(litros) + " L";
    }
}
