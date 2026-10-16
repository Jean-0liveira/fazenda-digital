package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;

import java.io.IOException;

public class PrincipalController {

    @FXML
    private BorderPane areaConteudo;

    @FXML
    public void initialize() {
        abrirRebanho();
    }

    private void carregarTela(String arquivo) {
        try {
            Parent tela = FXMLLoader.load(
                    getClass().getResource("/view/" + arquivo)
            );
            areaConteudo.setCenter(tela);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirInicio() {
        carregarTela("inicio.fxml");
    }

    @FXML
    private void abrirRebanho() {
        carregarTela("listar-animal.fxml");
    }

    @FXML
    private void abrirReproducao() {
        carregarTela("reproducao.fxml");
    }

    @FXML
    private void abrirLeite() {
        carregarTela("leite.fxml");
    }

    @FXML
    private void abrirVendas() {
        carregarTela("vendas-leite.fxml");
    }

    @FXML
    private void abrirRelatorios() {
        carregarTela("relatorios.fxml");
    }

    @FXML
    private void abrirTanque() {
        carregarTela("coleta-tanque.fxml");
    }
}
