package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import org.example.ui.JanelaPopup;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class PrincipalController {

    @FXML
    private BorderPane areaConteudo;

    @FXML private Label labelSecaoAtual;
    @FXML private Label labelDataAtual;
    @FXML private Button botaoInicio;
    @FXML private Button botaoRebanho;
    @FXML private Button botaoReproducao;
    @FXML private Button botaoLeite;
    @FXML private Button botaoRanking;
    @FXML private Button botaoMedicaoMensal;
    @FXML private Button botaoLactacao;
    @FXML private Button botaoFinanceiro;
    @FXML private Button botaoTanque;
    @FXML private Button botaoVendas;
    @FXML private Button botaoDespesas;
    @FXML private Button botaoRelatorios;
    @FXML private Button botaoDre;
    @FXML private VBox submenuLeite;
    @FXML private VBox submenuFinanceiro;

    @FXML
    public void initialize() {
        labelDataAtual.setText(LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEE, dd 'de' MMMM 'de' yyyy", new Locale("pt", "BR"))));
        abrirInicio();
    }

    private void carregarTela(String arquivo, String titulo, Button botaoSelecionado) {
        try {
            submenuLeite.setVisible(arquivo.equals("leite.fxml")
                    || arquivo.equals("ranking-produtividade.fxml")
                    || arquivo.equals("coleta-tanque.fxml")
                    || arquivo.equals("vendas-leite.fxml"));
            submenuLeite.setManaged(submenuLeite.isVisible());
            submenuFinanceiro.setVisible(arquivo.equals("despesas.fxml") || arquivo.equals("dre-individual.fxml"));
            submenuFinanceiro.setManaged(submenuFinanceiro.isVisible());
            botaoLeite.setText("▤   Leite   " + (submenuLeite.isVisible() ? "⌃" : "⌄"));
            botaoFinanceiro.setText("＄   Financeiro   " + (submenuFinanceiro.isVisible() ? "⌃" : "⌄"));
            Parent tela = FXMLLoader.load(
                    getClass().getResource("/view/" + arquivo)
            );
            areaConteudo.setCenter(tela);
            labelSecaoAtual.setText(titulo);
            for (Button botao : new Button[]{botaoInicio, botaoRebanho, botaoReproducao,
                    botaoLeite, botaoRanking, botaoMedicaoMensal, botaoLactacao, botaoTanque, botaoVendas,
                    botaoFinanceiro, botaoDespesas, botaoDre, botaoRelatorios}) {
                if (botao != null) botao.getStyleClass().remove("menu-ativo");
            }
            if (botaoSelecionado != null && !botaoSelecionado.getStyleClass().contains("menu-ativo")) {
                botaoSelecionado.getStyleClass().add("menu-ativo");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirInicio() {
        carregarTela("inicio.fxml", "Início", botaoInicio);
    }

    @FXML
    private void abrirRebanho() {
        carregarTela("listar-animal.fxml", "Rebanho", botaoRebanho);
    }

    @FXML
    private void abrirReproducao() {
        carregarTela("reproducao.fxml", "Reprodução", botaoReproducao);
    }

    @FXML
    private void abrirLeite() {
        carregarTela("leite.fxml", "Leite", botaoMedicaoMensal);
    }

    @FXML
    private void alternarMenuLeite() {
        boolean visivel = !submenuLeite.isVisible();
        submenuLeite.setVisible(visivel);
        submenuLeite.setManaged(visivel);
        botaoLeite.setText("▤   Leite   " + (visivel ? "⌃" : "⌄"));
    }

    @FXML
    private void alternarMenuFinanceiro() {
        boolean visivel = !submenuFinanceiro.isVisible();
        submenuFinanceiro.setVisible(visivel);
        submenuFinanceiro.setManaged(visivel);
        botaoFinanceiro.setText("＄   Financeiro   " + (visivel ? "⌃" : "⌄"));
    }

    @FXML
    private void abrirRanking() {
        carregarTela("ranking-produtividade.fxml", "Ranking de produtividade", botaoRanking);
    }

    @FXML
    private void abrirLactacao() {
        carregarTela("lactacao.fxml", "Lactação", botaoLactacao);
    }

    @FXML
    private void abrirVendas() {
        carregarTela("vendas-leite.fxml", "Financeiro", botaoVendas);
    }

    @FXML
    private void abrirDespesas() {
        carregarTela("despesas.fxml", "Custos e despesas", botaoDespesas);
    }

    @FXML
    private void abrirDre() {
        carregarTela("dre-individual.fxml", "DRE individual", botaoDre);
    }

    @FXML
    private void abrirRelatorios() {
        carregarTela("relatorios.fxml", "Relatórios", botaoRelatorios);
    }

    @FXML
    private void abrirTanque() {
        carregarTela("coleta-tanque.fxml", "Tanque", botaoTanque);
    }

    @FXML
    private void abrirConfiguracoes() {
        try {
            Parent tela = FXMLLoader.load(getClass().getResource("/view/configuracao.fxml"));
            JanelaPopup.showAndWait(areaConteudo, tela);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
