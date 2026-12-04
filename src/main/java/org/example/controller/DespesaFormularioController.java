package org.example.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.example.model.Animal;
import org.example.model.Despesa;
import org.example.service.DespesaService;
import org.example.ui.JanelaPopup;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DespesaFormularioController {
    @FXML private VBox modal;
    @FXML private TextField campoDescricao;
    @FXML private DatePicker campoData;
    @FXML private TextField campoValor;
    @FXML private ComboBox<String> campoCategoria;
    @FXML private RadioButton opcaoAnimal;
    @FXML private RadioButton opcaoRebanho;
    @FXML private ComboBox<Animal> campoAnimal;
    @FXML private VBox grupoAnimal;
    @FXML private Label mensagem;
    @FXML private Button botaoSalvar;

    private final DespesaService service = new DespesaService();
    private boolean salva;
    private String descricaoSalva;
    private BigDecimal valorSalvo;
    private Runnable aoSalvar = () -> { };

    @FXML public void initialize() {
        campoCategoria.setItems(FXCollections.observableArrayList("Ração", "Medicamento", "Mão de obra"));
        ToggleGroup atribuicao = new ToggleGroup();
        opcaoAnimal.setToggleGroup(atribuicao);
        opcaoRebanho.setToggleGroup(atribuicao);
        opcaoAnimal.setSelected(true);
        campoData.setValue(LocalDate.now());
        try {
            campoAnimal.setItems(FXCollections.observableArrayList(service.listarAnimaisAtivos()));
        } catch (RuntimeException e) {
            campoAnimal.setItems(FXCollections.observableArrayList());
            mensagem.setText("Não foi possível carregar os animais. Você ainda pode lançar uma despesa para o rebanho.");
            e.printStackTrace();
        }
        campoAnimal.setConverter(new StringConverter<>() {
            @Override public String toString(Animal animal) {
                return animal == null ? "" : animal.getNome() + (animal.getBrinco() == null ? "" : " - " + animal.getBrinco());
            }
            @Override public Animal fromString(String value) { return null; }
        });
        atualizarAtribuicao();
    }

    @FXML private void atualizarAtribuicao() {
        boolean porAnimal = opcaoAnimal.isSelected();
        grupoAnimal.setVisible(porAnimal);
        grupoAnimal.setManaged(porAnimal);
        if (!porAnimal) campoAnimal.getSelectionModel().clearSelection();
    }

    @FXML private void salvar() {
        try {
            String valor = campoValor.getText() == null ? "" : campoValor.getText().trim()
                    .replace("R$", "").replace(" ", "");
            if (valor.contains(",")) valor = valor.replace(".", "").replace(',', '.');

            Despesa despesa = new Despesa();
            despesa.setDescricao(campoDescricao.getText() == null ? null : campoDescricao.getText().trim());
            despesa.setDataLancamento(campoData.getValue());
            despesa.setCategoria(campoCategoria.getValue());
            despesa.setValor(new BigDecimal(valor));
            despesa.setAnimal(campoAnimal.getValue());
            service.registrar(despesa, opcaoRebanho.isSelected());
            salva = true;
            descricaoSalva = despesa.getDescricao();
            valorSalvo = despesa.getValor();
            JanelaPopup.close(botaoSalvar);
            aoSalvar.run();
        } catch (NumberFormatException e) {
            mensagem.setText("Informe um valor válido, por exemplo R$ 350,80.");
        } catch (IllegalArgumentException e) {
            mensagem.setText(e.getMessage());
        } catch (RuntimeException e) {
            mensagem.setText("Não foi possível lançar a despesa. Verifique os dados e tente novamente.");
            e.printStackTrace();
        }
    }

    @FXML private void fechar() { JanelaPopup.close(modal); }

    public boolean foiSalva() { return salva; }
    public String getDescricaoSalva() { return descricaoSalva; }
    public BigDecimal getValorSalvo() { return valorSalvo; }
    public void setAoSalvar(Runnable aoSalvar) { this.aoSalvar = aoSalvar == null ? () -> { } : aoSalvar; }
}
