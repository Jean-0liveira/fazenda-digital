package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import org.example.model.Cobertura;
import org.example.model.StatusGestacao;
import org.example.model.StatusAnimal;
import org.example.service.AnimalService;
import org.example.service.CoberturaService;
import org.example.service.MedicaoLeiteService;
import org.example.service.VendaLeiteService;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class InicioController {
    @FXML private Label labelSaudacao;
    @FXML private StackPane containerCapa;
    @FXML private Label labelAnimaisAtivos;
    @FXML private Label labelGestacoesAtivas;
    @FXML private Label labelProducaoMes;
    @FXML private Label labelVendasMes;
    @FXML private Label mensagem;
    @FXML private VBox listaEventos;
    @FXML private VBox listaAlertas;

    private final AnimalService animalService = new AnimalService();
    private final CoberturaService coberturaService = new CoberturaService();
    private final MedicaoLeiteService medicaoService = new MedicaoLeiteService();
    private final VendaLeiteService vendaService = new VendaLeiteService();
    private final NumberFormat decimal = NumberFormat.getNumberInstance(new Locale("pt", "BR"));
    private final DateTimeFormatter data = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        decimal.setMinimumFractionDigits(2);
        decimal.setMaximumFractionDigits(2);
        Rectangle recorte = new Rectangle();
        recorte.widthProperty().bind(containerCapa.widthProperty());
        recorte.heightProperty().bind(containerCapa.heightProperty());
        recorte.setArcWidth(18);
        recorte.setArcHeight(18);
        containerCapa.setClip(recorte);
        labelSaudacao.setText(saudacao() + ", João!");
        carregarResumo();
    }

    private String saudacao() {
        int hora = java.time.LocalTime.now().getHour();
        if (hora < 12) return "Bom dia";
        if (hora < 18) return "Boa tarde";
        return "Boa noite";
    }

    private void carregarResumo() {
        try {
            LocalDate hoje = LocalDate.now();
            List<Cobertura> ativas = coberturaService.listar().stream()
                    .filter(c -> c.getStatusGestacao() == StatusGestacao.ATIVA)
                    .sorted(Comparator.comparing(c -> coberturaService.calcularDataPrevistaParto(c.getDataCobertura())))
                    .toList();
            labelAnimaisAtivos.setText(String.valueOf(animalService.listar("", false).stream()
                    .filter(a -> a.getStatus() == StatusAnimal.ATIVO).count()));
            labelGestacoesAtivas.setText(String.valueOf(ativas.size()));
            BigDecimal litros = medicaoService.listar(hoje.getMonthValue(), hoje.getYear()).stream()
                    .map(m -> m.getLitros()).reduce(BigDecimal.ZERO, BigDecimal::add);
            labelProducaoMes.setText(decimal.format(litros) + " L");
            BigDecimal vendas = vendaService.listarVendas().stream()
                    .filter(v -> v.getDataVenda().getMonth() == hoje.getMonth() && v.getDataVenda().getYear() == hoje.getYear())
                    .map(v -> v.getValorTotal()).reduce(BigDecimal.ZERO, BigDecimal::add);
            labelVendasMes.setText("R$ " + decimal.format(vendas));
            carregarEventos(ativas);
            carregarAlertas(ativas, hoje);
        } catch (RuntimeException e) {
            mensagem.setText("Não foi possível carregar todos os indicadores. Confira a conexão com o banco de dados.");
        }
    }

    private void carregarEventos(List<Cobertura> coberturas) {
        listaEventos.getChildren().clear();
        LocalDate hoje = LocalDate.now();
        coberturas.stream()
                .map(c -> new EventoCobertura(c, coberturaService.calcularDataPrevistaParto(c.getDataCobertura())))
                .filter(evento -> !evento.data().isBefore(hoje))
                .sorted(Comparator.comparing(EventoCobertura::data))
                .limit(4)
                .forEach(evento -> {
                    long dias = java.time.temporal.ChronoUnit.DAYS.between(hoje, evento.data());
                    Label nome = new Label(evento.cobertura().getAnimal().getNome());
                    nome.getStyleClass().add("evento-dashboard-titulo");
                    Label detalhe = new Label("Previsão de parto · " + data.format(evento.data())
                            + " · " + (dias == 0 ? "hoje" : dias + " dias"));
                    detalhe.getStyleClass().add("evento-dashboard-detalhe");
                    VBox item = new VBox(3, nome, detalhe);
                    item.getStyleClass().add("evento-dashboard");
                    listaEventos.getChildren().add(item);
                });
        if (listaEventos.getChildren().isEmpty()) {
            Label vazio = new Label("Nenhum parto previsto no momento.");
            vazio.getStyleClass().add("texto-secundario");
            listaEventos.getChildren().add(vazio);
        }
    }

    private void carregarAlertas(List<Cobertura> coberturas, LocalDate hoje) {
        listaAlertas.getChildren().clear();
        long atrasadas = coberturas.stream()
                .map(c -> coberturaService.calcularDataPrevistaParto(c.getDataCobertura()))
                .filter(dataPrevista -> dataPrevista.isBefore(hoje))
                .count();
        if (atrasadas > 0) {
            Label alerta = new Label(atrasadas + (atrasadas == 1
                    ? " gestação com previsão de parto vencida."
                    : " gestações com previsão de parto vencida."));
            alerta.setWrapText(true);
            alerta.getStyleClass().add("alerta-dashboard");
            listaAlertas.getChildren().add(alerta);
        }
        if (listaAlertas.getChildren().isEmpty()) {
            Label semAlertas = new Label("Tudo em dia. Nenhum alerta para mostrar.");
            semAlertas.setWrapText(true);
            semAlertas.getStyleClass().add("texto-secundario");
            listaAlertas.getChildren().add(semAlertas);
        }
    }

    private record EventoCobertura(Cobertura cobertura, LocalDate data) { }
}
