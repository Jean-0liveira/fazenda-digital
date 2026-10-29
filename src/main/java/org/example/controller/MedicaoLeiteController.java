package org.example.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.model.Animal;
import org.example.model.MedicaoLeite;
import org.example.service.AnimalService;
import org.example.service.MedicaoLeiteService;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class MedicaoLeiteController {

    @FXML private Label labelVacasLactacao;
    @FXML private Label labelMedicoesRealizadas;
    @FXML private Label labelPendentes;
    @FXML private Label labelProducaoTotal;
    @FXML private Label mensagem;
    @FXML private Label labelAnimal;
    @FXML private Label labelConfirmacao;

    @FXML private ComboBox<Integer> campoMes;
    @FXML private ComboBox<Integer> campoAno;
    @FXML private ComboBox<Animal> campoAnimal;
    @FXML private TextField campoLitros;

    @FXML private ComboBox<Integer> filtroMes;
    @FXML private ComboBox<Integer> filtroAno;
    @FXML private ComboBox<Animal> campoAnimalHistorico;

    @FXML private TableView<Animal> tabelaMedicoes;
    @FXML private TableColumn<Animal, String> colunaAnimal;
    @FXML private TableColumn<Animal, String> colunaBrinco;
    @FXML private TableColumn<Animal, String> colunaPeriodo;
    @FXML private TableColumn<Animal, String> colunaLitros;
    @FXML private TableColumn<Animal, Void> colunaAcoes;

    @FXML private TableView<Animal> tabelaPendentes;
    @FXML private TableColumn<Animal, String> colunaPendenteNome;
    @FXML private TableColumn<Animal, String> colunaPendenteBrinco;
    @FXML private TableColumn<Animal, String> colunaPendenteLitros;
    @FXML private TableColumn<Animal, Void> colunaPendenteAcao;

    @FXML private TableView<MedicaoLeite> tabelaHistorico;
    @FXML private TableColumn<MedicaoLeite, String> colunaHistoricoPeriodo;
    @FXML private TableColumn<MedicaoLeite, BigDecimal> colunaHistoricoLitros;

    private final MedicaoLeiteService medicaoService = new MedicaoLeiteService();
    private final AnimalService animalService = new AnimalService();

    private final NumberFormat decimal =
            NumberFormat.getNumberInstance(new Locale("pt", "BR"));

    private final List<Animal> animaisElegiveis = new ArrayList<>();
    private final Map<Long, String> litrosPendentes = new HashMap<>();

    private Animal animalSelecionado;
    private MedicaoLeite ultimaMedicao;
    private Integer mesContexto;
    private Integer anoContexto;

    @FXML
    public void initialize() {
        decimal.setMinimumFractionDigits(2);
        decimal.setMaximumFractionDigits(2);

        preencherPeriodos();
        configurarTabelas();
        configurarSeletorHistorico();

        if (campoMes != null) {
            campoMes.setValue(LocalDate.now().getMonthValue());
        }

        if (campoAno != null) {
            campoAno.setValue(LocalDate.now().getYear());
        }

        if (filtroMes != null) {
            filtroMes.setValue(LocalDate.now().getMonthValue());
        }

        if (filtroAno != null) {
            filtroAno.setValue(LocalDate.now().getYear());
        }

        carregarAnimaisElegiveis();
        carregarDados();
    }

    private void preencherPeriodos() {
        List<Integer> meses =
                java.util.stream.IntStream.rangeClosed(1, 12)
                        .boxed()
                        .toList();

        List<Integer> anos =
                java.util.stream.IntStream.rangeClosed(2020, 2200)
                        .boxed()
                        .toList();

        if (campoMes != null) {
            campoMes.setItems(FXCollections.observableArrayList(meses));
        }

        if (campoAno != null) {
            campoAno.setItems(FXCollections.observableArrayList(anos));
        }

        if (filtroMes != null) {
            filtroMes.setItems(FXCollections.observableArrayList(meses));
        }

        if (filtroAno != null) {
            filtroAno.setItems(FXCollections.observableArrayList(anos));
        }
    }

    private void configurarSeletorHistorico() {
        if (campoAnimalHistorico == null) {
            return;
        }

        campoAnimalHistorico.setCellFactory(lista ->
                new ListCell<>() {
                    @Override
                    protected void updateItem(Animal animal, boolean empty) {
                        super.updateItem(animal, empty);
                        setText(empty || animal == null
                                ? null
                                : animal.getNome());
                    }
                });

        campoAnimalHistorico.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Animal animal, boolean empty) {
                super.updateItem(animal, empty);
                setText(empty || animal == null
                        ? null
                        : animal.getNome());
            }
        });
    }

    private void configurarTabelas() {
        if (tabelaMedicoes != null) {
            colunaAnimal.setCellValueFactory(
                    d -> new ReadOnlyStringWrapper(d.getValue().getNome())
            );

            colunaBrinco.setCellValueFactory(
                    d -> new ReadOnlyStringWrapper(
                            d.getValue().getBrinco() == null
                                    ? "—"
                                    : d.getValue().getBrinco()
                    )
            );

            colunaPeriodo.setCellValueFactory(d -> {
                boolean registrada = buscarMedicao(d.getValue()) != null;

                return new ReadOnlyStringWrapper(
                        registrada
                                ? nomeMes(mesAtual()) + " / " + anoAtual()
                                : "Pendente"
                );
            });

            colunaLitros.setCellValueFactory(d -> {
                MedicaoLeite medicao = buscarMedicao(d.getValue());

                return new ReadOnlyStringWrapper(
                        medicao == null
                                ? "—"
                                : decimal.format(medicao.getLitros()) + " L"
                );
            });

            colunaAcoes.setCellFactory(coluna -> new TableCell<>() {
                private final Button botao = new Button();

                {
                    botao.getStyleClass().add("botao-principal");

                    botao.setOnAction(event -> {
                        if (getIndex() < 0
                                || getIndex() >= getTableView().getItems().size()) {
                            return;
                        }

                        Animal animal =
                                getTableView().getItems().get(getIndex());

                        MedicaoLeite medicao = buscarMedicao(animal);

                        if (medicao != null) {
                            excluirMedicao(medicao);
                        } else {
                            abrirFormulario(animal);
                        }
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);

                    if (empty) {
                        setGraphic(null);
                    } else {
                        Animal animal =
                                getTableView().getItems().get(getIndex());

                        botao.setText(
                                buscarMedicao(animal) == null
                                        ? "Lançar"
                                        : "Excluir"
                        );

                        setGraphic(botao);
                    }
                }
            });
        }

        if (tabelaPendentes != null) {
            colunaPendenteNome.setCellValueFactory(
                    d -> new ReadOnlyStringWrapper(d.getValue().getNome())
            );

            colunaPendenteBrinco.setCellValueFactory(
                    d -> new ReadOnlyStringWrapper(
                            d.getValue().getBrinco() == null
                                    ? "—"
                                    : d.getValue().getBrinco()
                    )
            );

            colunaPendenteLitros.setCellValueFactory(
                    d -> new ReadOnlyStringWrapper(
                            litrosPendentes.getOrDefault(
                                    d.getValue().getId(), ""
                            )
                    )
            );

            tabelaPendentes.setEditable(true);
            colunaPendenteLitros.setEditable(true);

            colunaPendenteLitros.setCellFactory(
                    TextFieldTableCell.forTableColumn()
            );

            colunaPendenteLitros.setOnEditCommit(event -> {
                Animal animal = event.getRowValue();
                String valor = event.getNewValue();

                litrosPendentes.put(
                        animal.getId(),
                        valor == null ? "" : valor.trim()
                );

                tabelaPendentes.refresh();
            });

            colunaPendenteAcao.setCellFactory(coluna -> new TableCell<>() {
                private final Button botao = new Button("Confirmar");

                {
                    botao.getStyleClass().add("botao-principal");

                    botao.setOnAction(event -> {
                        if (getIndex() < 0
                                || getIndex() >= getTableView().getItems().size()) {
                            return;
                        }

                        Animal animal =
                                getTableView().getItems().get(getIndex());

                        registrarLinhaLote(animal);
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    setGraphic(empty ? null : botao);
                }
            });
        }

        if (tabelaHistorico != null) {
            colunaHistoricoPeriodo.setCellValueFactory(
                    d -> new ReadOnlyStringWrapper(
                            nomeMes(d.getValue().getMes())
                                    + " / "
                                    + d.getValue().getAno()
                    )
            );

            colunaHistoricoLitros.setCellValueFactory(
                    d -> new ReadOnlyObjectWrapper<>(
                            d.getValue().getLitros()
                    )
            );
        }
    }

    private int mesAtual() {
        if (filtroMes != null && filtroMes.getValue() != null) {
            return filtroMes.getValue();
        }

        if (campoMes != null && campoMes.getValue() != null) {
            return campoMes.getValue();
        }

        return mesContexto != null
                ? mesContexto
                : LocalDate.now().getMonthValue();
    }

    private int anoAtual() {
        if (filtroAno != null && filtroAno.getValue() != null) {
            return filtroAno.getValue();
        }

        if (campoAno != null && campoAno.getValue() != null) {
            return campoAno.getValue();
        }

        return anoContexto != null
                ? anoContexto
                : LocalDate.now().getYear();
    }

    private MedicaoLeite buscarMedicao(Animal animal) {
        return medicaoService.listar(mesAtual(), anoAtual()).stream()
                .filter(m -> m.getAnimal().getId().equals(animal.getId()))
                .findFirst()
                .orElse(null);
    }

    private void carregarDados() {
        try {
            carregarAnimaisElegiveis();

            List<MedicaoLeite> medicoes =
                    medicaoService.listar(mesAtual(), anoAtual());

            Set<Long> idsMedidos = new HashSet<>();

            for (MedicaoLeite medicao : medicoes) {
                idsMedidos.add(medicao.getAnimal().getId());
            }

            if (tabelaMedicoes != null) {
                tabelaMedicoes.setItems(
                        FXCollections.observableArrayList(animaisElegiveis)
                );

                tabelaMedicoes.refresh();
            }

            if (tabelaPendentes != null) {
                List<Animal> pendentes = animaisElegiveis.stream()
                        .filter(animal -> !idsMedidos.contains(animal.getId()))
                        .toList();

                tabelaPendentes.setItems(
                        FXCollections.observableArrayList(pendentes)
                );

                tabelaPendentes.refresh();
            }

            if (labelVacasLactacao != null) {
                labelVacasLactacao.setText(
                        String.valueOf(animaisElegiveis.size())
                );
            }

            if (labelMedicoesRealizadas != null) {
                labelMedicoesRealizadas.setText(
                        String.valueOf(medicoes.size())
                );
            }

            if (labelPendentes != null) {
                labelPendentes.setText(
                        String.valueOf(
                                Math.max(0, animaisElegiveis.size() - medicoes.size())
                        )
                );
            }

            if (labelProducaoTotal != null) {
                BigDecimal total = medicoes.stream()
                        .map(MedicaoLeite::getLitros)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                labelProducaoTotal.setText(decimal.format(total) + " L");
            }
        } catch (RuntimeException e) {
            e.printStackTrace();
            mostrarMensagem("Não foi possível carregar as medições.");
        }
    }

    private void carregarAnimaisElegiveis() {
        animaisElegiveis.clear();
        animaisElegiveis.addAll(animalService.listarVacasEmLactacao());

        if (campoAnimalHistorico != null) {
            Animal selecionado = campoAnimalHistorico.getValue();

            campoAnimalHistorico.setItems(
                    FXCollections.observableArrayList(animaisElegiveis)
            );

            if (selecionado != null) {
                animaisElegiveis.stream()
                        .filter(a -> a.getId().equals(selecionado.getId()))
                        .findFirst()
                        .ifPresent(a -> campoAnimalHistorico.setValue(a));
            }
        }
    }

    @FXML
    private void aplicarFiltros() {
        carregarDados();
    }

    @FXML
    private void registrarLote() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/lancamento-lote-medicao.fxml")
            );

            Parent root = loader.load();

            MedicaoLeiteController controller = loader.getController();
            controller.receberContexto(null, mesAtual(), anoAtual());

            Stage stage = new Stage();
            stage.setTitle("Lançar medições pendentes");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tabelaMedicoes.getScene().getWindow());
            stage.showAndWait();

            carregarDados();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarMensagem("Não foi possível abrir o lançamento em lote.");
        }
    }

    @FXML
    private void registrarMedicao() {
        try {
            Animal selecionado = animalSelecionado;

            if (selecionado == null && campoAnimal != null) {
                selecionado = campoAnimal.getValue();
            }

            if (selecionado == null) {
                throw new IllegalArgumentException("Selecione uma vaca.");
            }

            final Animal animal = selecionado;
            BigDecimal litros = converterLitros(campoLitros.getText());

            medicaoService.registrar(
                    animal.getId(),
                    mesAtual(),
                    anoAtual(),
                    litros
            );

            ultimaMedicao = medicaoService.listar(mesAtual(), anoAtual())
                    .stream()
                    .filter(m -> m.getAnimal().getId().equals(animal.getId()))
                    .findFirst()
                    .orElse(null);
        } catch (RuntimeException e) {
            mostrarMensagem(e.getMessage() == null
                    ? "Não foi possível registrar a medição."
                    : e.getMessage());
        }
    }

    private void registrarLinhaLote(Animal animal) {
        try {
            String texto = litrosPendentes.get(animal.getId());
            BigDecimal litros = converterLitros(texto);

            medicaoService.registrar(
                    animal.getId(),
                    mesAtual(),
                    anoAtual(),
                    litros
            );

            litrosPendentes.remove(animal.getId());

            mostrarMensagem(
                    "Medição de " + animal.getNome() + " registrada."
            );

            carregarDados();
        } catch (RuntimeException e) {
            mostrarMensagem(e.getMessage() == null
                    ? "Não foi possível registrar a medição."
                    : e.getMessage());
        }
    }

    @FXML
    private void confirmarLote() {
        try {
            List<Animal> paraRegistrar = new ArrayList<>();
            List<BigDecimal> valores = new ArrayList<>();

            for (Animal animal : tabelaPendentes.getItems()) {
                String texto = litrosPendentes.get(animal.getId());

                if (texto == null || texto.isBlank()) {
                    continue;
                }

                paraRegistrar.add(animal);
                valores.add(converterLitros(texto));
            }

            if (paraRegistrar.isEmpty()) {
                throw new IllegalArgumentException(
                        "Preencha os litros de pelo menos uma vaca."
                );
            }

            for (int i = 0; i < paraRegistrar.size(); i++) {
                medicaoService.registrar(
                        paraRegistrar.get(i).getId(),
                        mesAtual(),
                        anoAtual(),
                        valores.get(i)
                );
            }

            for (Animal animal : paraRegistrar) {
                litrosPendentes.remove(animal.getId());
            }

            mostrarMensagem("Medições registradas com sucesso.");
            carregarDados();
        } catch (RuntimeException e) {
            mostrarMensagem(e.getMessage() == null
                    ? "Não foi possível registrar as medições."
                    : e.getMessage());
        }
    }

    @FXML
    private void abrirHistorico() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/historico-medicao-leite.fxml")
            );

            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Histórico de medições");
            stage.initModality(Modality.APPLICATION_MODAL);

            if (tabelaMedicoes != null && tabelaMedicoes.getScene() != null) {
                stage.initOwner(tabelaMedicoes.getScene().getWindow());
            }

            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();

            carregarDados();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarMensagem("Não foi possível abrir o histórico.");
        }
    }

    @FXML
    private void consultarHistorico() {
        if (campoAnimalHistorico == null || tabelaHistorico == null) {
            return;
        }

        Animal animal = campoAnimalHistorico.getValue();

        if (animal == null) {
            mostrarMensagem("Selecione uma vaca para consultar o histórico.");
            tabelaHistorico.getItems().clear();

            if (labelAnimal != null) {
                labelAnimal.setText("Nenhuma vaca selecionada");
            }

            return;
        }

        try {
            List<MedicaoLeite> historico =
                    medicaoService.historico(animal.getId());

            tabelaHistorico.setItems(
                    FXCollections.observableArrayList(historico)
            );

            if (labelAnimal != null) {
                labelAnimal.setText("Histórico de " + animal.getNome());
            }

            mostrarMensagem(
                    historico.isEmpty()
                            ? "Não existem medições registradas para esta vaca."
                            : historico.size() + " medição(ões) encontrada(s)."
            );
        } catch (RuntimeException e) {
            mostrarMensagem("Não foi possível carregar o histórico.");
        }
    }

    private void excluirMedicao(MedicaoLeite medicao) {
        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Deseja excluir esta medição?",
                ButtonType.CANCEL,
                ButtonType.OK
        );

        alert.setHeaderText("Excluir medição");

        alert.showAndWait().ifPresent(resultado -> {
            if (resultado == ButtonType.OK) {
                medicaoService.excluir(medicao.getId());
                carregarDados();
            }
        });
    }

    private void abrirFormulario(Animal animal) {
        animalSelecionado = animal;
        abrirTela(
                "/view/medicao-mensal.fxml",
                "Lançar medição mensal"
        );
    }

    private void abrirTela(String recurso, String titulo) {
        try {
            FXMLLoader loader =
                    new FXMLLoader(getClass().getResource(recurso));

            Parent root = loader.load();

            MedicaoLeiteController controller = loader.getController();
            controller.receberContexto(
                    animalSelecionado,
                    mesAtual(),
                    anoAtual()
            );

            Stage stage = new Stage();
            stage.setTitle(titulo);
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);

            if (tabelaMedicoes != null && tabelaMedicoes.getScene() != null) {
                stage.initOwner(tabelaMedicoes.getScene().getWindow());
            }

            stage.showAndWait();
            carregarDados();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarMensagem("Não foi possível abrir a tela solicitada.");
        }
    }

    public void receberContexto(
            Animal animal,
            Integer mes,
            Integer ano
    ) {
        animalSelecionado = animal;
        mesContexto = mes;
        anoContexto = ano;

        if (campoAnimal != null) {
            carregarAnimaisElegiveis();

            if (animal != null && animaisElegiveis.stream()
                    .noneMatch(a -> a.getId().equals(animal.getId()))) {
                animaisElegiveis.add(animal);
            }

            campoAnimal.setItems(
                    FXCollections.observableArrayList(animaisElegiveis)
            );

            if (animal != null) {
                campoAnimal.getSelectionModel().select(
                        animaisElegiveis.stream()
                                .filter(a -> a.getId().equals(animal.getId()))
                                .findFirst()
                                .orElse(animal)
                );

                campoAnimal.setVisible(false);
                campoAnimal.setManaged(false);
            }
        }

        if (campoMes != null && mes != null) {
            campoMes.setValue(mes);
        }

        if (campoAno != null && ano != null) {
            campoAno.setValue(ano);
        }

        if (filtroMes != null && mes != null) {
            filtroMes.setValue(mes);
        }

        if (filtroAno != null && ano != null) {
            filtroAno.setValue(ano);
        }

        if (labelAnimal != null && animal != null) {
            labelAnimal.setText(
                    animal.getNome()
                            + " — Brinco "
                            + (animal.getBrinco() == null
                            ? "—"
                            : animal.getBrinco())
            );
        }

        if (tabelaHistorico != null && animal != null) {
            tabelaHistorico.setItems(
                    FXCollections.observableArrayList(
                            medicaoService.historico(animal.getId())
                    )
            );
        }

        carregarDados();
    }

    @FXML
    private void cancelar() {
        if (mensagem != null && mensagem.getScene() != null) {
            ((Stage) mensagem.getScene().getWindow()).close();
        } else if (tabelaHistorico != null && tabelaHistorico.getScene() != null) {
            ((Stage) tabelaHistorico.getScene().getWindow()).close();
        } else if (tabelaPendentes != null && tabelaPendentes.getScene() != null) {
            ((Stage) tabelaPendentes.getScene().getWindow()).close();
        } else if (campoLitros != null && campoLitros.getScene() != null) {
            ((Stage) campoLitros.getScene().getWindow()).close();
        }
    }

    private BigDecimal converterLitros(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(
                    "Informe a quantidade de litros."
            );
        }

        BigDecimal valor;

        try {
            valor = new BigDecimal(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Informe um número válido de litros."
            );
        }

        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "O valor deve ser maior que zero."
            );
        }

        return valor;
    }

    private String nomeMes(int mes) {
        return Month.of(mes).getDisplayName(
                TextStyle.FULL,
                new Locale("pt", "BR")
        );
    }

    private void mostrarMensagem(String texto) {
        if (mensagem != null) {
            mensagem.setText(texto);
        }
    }
}