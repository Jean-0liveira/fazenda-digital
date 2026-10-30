package org.example.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.example.model.*;
import org.example.service.PartoService;
import org.example.ui.JanelaPopup;

import java.time.format.DateTimeFormatter;

public class PartoFormularioController {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    @FXML private ComboBox<Cobertura> campoCobertura;
    @FXML private DatePicker campoData;
    @FXML private ComboBox<TipoParto> campoTipo;
    @FXML private RadioButton sexoMacho, sexoFemea;
    @FXML private TextField campoNome, campoBrinco;
    @FXML private VBox etapaParto, etapaConfirmacao, etapaBezerro, etapaSucessoBezerro;
    @FXML private Label mensagem, mensagemBezerro, resumoParto, detalheBezerro, resumoBezerro;

    private final PartoService service = new PartoService();
    private Parto partoRegistrado;

    @FXML public void initialize() {
        campoCobertura.setItems(FXCollections.observableArrayList(service.listarGestacoesAtivas()));
        campoCobertura.setConverter(new StringConverter<>() {
            @Override public String toString(Cobertura c) {
                return c == null ? "" : c.getAnimal().getNome()
                        + (c.getAnimal().getBrinco() == null ? "" : " (Brinco " + c.getAnimal().getBrinco() + ")");
            }
            @Override public Cobertura fromString(String s) { return null; }
        });
        campoTipo.setItems(FXCollections.observableArrayList(TipoParto.NORMAL, TipoParto.CESARIA, TipoParto.DISTOCICO));
        campoTipo.setConverter(new StringConverter<>() {
            @Override public String toString(TipoParto tipo) {
                if (tipo == null) return "";
                return switch (tipo) {
                    case NORMAL -> "Normal";
                    case CESARIA -> "Cesária";
                    case DISTOCICO -> "Distóxico/Com Complicações";
                };
            }
            @Override public TipoParto fromString(String value) { return null; }
        });
        ToggleGroup sexoBezerro = new ToggleGroup();
        sexoMacho.setToggleGroup(sexoBezerro); sexoFemea.setToggleGroup(sexoBezerro);
        campoData.setValue(java.time.LocalDate.now());
        if (campoCobertura.getItems().isEmpty()) mensagem.setText("Não há gestações ativas para registrar parto.");
    }

    public void iniciarCadastroDireto(Parto parto) {
        partoRegistrado = parto;
        mostrarEtapa(etapaBezerro);
        prepararFormularioBezerro();
    }

    @FXML private void registrarParto() {
        try {
            TipoParto tipo = campoTipo.getValue();
            if (tipo == null) throw new IllegalArgumentException("Selecione o tipo de parto.");
            partoRegistrado = service.registrar(campoCobertura.getValue(), campoData.getValue(), tipo);
            Animal mae = partoRegistrado.getCobertura().getAnimal();
            resumoParto.setText("O parto de " + mae.getNome() + " (Brinco "
                    + (mae.getBrinco() == null ? "—" : mae.getBrinco()) + ") foi registrado para o dia "
                    + DATA.format(partoRegistrado.getDataParto()) + ". O status foi atualizado para "
                    + "Lactante.");
            mostrarEtapa(etapaConfirmacao);
        } catch (RuntimeException e) {
            mensagem.setText(e.getMessage() == null ? "Não foi possível registrar o parto." : e.getMessage());
            mensagem.setVisible(true);
            mensagem.setManaged(true);
        }
    }

    @FXML private void abrirCadastroBezerro() {
        prepararFormularioBezerro();
        mostrarEtapa(etapaBezerro);
    }

    private void prepararFormularioBezerro() {
        Animal mae = partoRegistrado.getCobertura().getAnimal();
        detalheBezerro.setText("Matriz: " + mae.getNome() + " (Brinco "
                + (mae.getBrinco() == null ? "—" : mae.getBrinco()) + ") · Nascimento: "
                + DATA.format(partoRegistrado.getDataParto()));
    }

    @FXML private void registrarBezerro() {
        try {
            Sexo sexo = sexoMacho.isSelected() ? Sexo.MACHO : sexoFemea.isSelected() ? Sexo.FEMEA : null;
            service.registrarBezerro(partoRegistrado.getId(), campoNome.getText(), campoBrinco.getText(), sexo);
            Animal mae = partoRegistrado.getCobertura().getAnimal();
            resumoBezerro.setText("O bezerro " + campoNome.getText().trim()
                    + (campoBrinco.getText() == null || campoBrinco.getText().isBlank() ? "" : " (Brinco " + campoBrinco.getText().trim() + ")")
                    + " foi adicionado ao rebanho e vinculado à matriz " + mae.getNome()
                    + (mae.getBrinco() == null ? "" : " (Brinco " + mae.getBrinco() + ")") + ".");
            mostrarEtapa(etapaSucessoBezerro);
        } catch (RuntimeException e) {
            mensagemBezerro.setText(e.getMessage() == null ? "Não foi possível cadastrar o bezerro." : e.getMessage());
            mensagemBezerro.setVisible(true);
            mensagemBezerro.setManaged(true);
        }
    }

    private void mostrarEtapa(VBox etapa) {
        for (VBox v : new VBox[]{etapaParto, etapaConfirmacao, etapaBezerro, etapaSucessoBezerro}) {
            boolean ativa = v == etapa;
            v.setVisible(ativa);
            v.setManaged(ativa);
        }
    }

    @FXML private void concluir() { fechar(); }
    @FXML private void cancelar() { fechar(); }
    private void fechar() {
        if (mensagem.getScene() != null) JanelaPopup.close(mensagem);
    }
}
