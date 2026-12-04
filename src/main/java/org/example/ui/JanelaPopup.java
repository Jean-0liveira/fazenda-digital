package org.example.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;

/** Opens compact, owned dialog windows for forms and confirmations. */
public final class JanelaPopup {
    private JanelaPopup() { }

    public static void showAndWait(Node source, Parent content) {
        if (source == null || content == null || source.getScene() == null) return;

        Window owner = source.getScene().getWindow();
        String stylesheet = JanelaPopup.class.getResource("/css/style.css").toExternalForm();
        double[] limits = dimensoesMaximas(owner);
        double maxWidth = limits[0];
        double maxHeight = limits[1];

        StackPane card = new StackPane(content);
        card.getStyleClass().add("modal-shell");
        Scene popupScene = new Scene(card);
        popupScene.getStylesheets().add(stylesheet);
        popupScene.getStylesheets().addAll(source.getScene().getStylesheets());
        card.applyCss();
        card.layout();

        double preferredWidth = content instanceof Region region ? region.prefWidth(-1) : 560;
        if (!Double.isFinite(preferredWidth) || preferredWidth <= 0) preferredWidth = 560;
        double minWidth = Math.min(460, maxWidth);
        double popupWidth = Math.max(minWidth, Math.min(preferredWidth, maxWidth));

        if (content instanceof Region region) {
            region.setMinWidth(0);
            region.setPrefWidth(popupWidth);
            region.setMaxWidth(Double.MAX_VALUE);
        }
        card.applyCss();
        card.layout();

        double preferredHeight = content instanceof Region region ? region.prefHeight(popupWidth) : 360;
        if (!Double.isFinite(preferredHeight) || preferredHeight <= 0) preferredHeight = 360;
        double popupHeight = Math.min(preferredHeight, maxHeight);

        if (preferredWidth > maxWidth || preferredHeight > maxHeight) {
            card.getChildren().clear();
            ScrollPane scroll = new ScrollPane(content);
            scroll.setFitToWidth(true);
            scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scroll.setPrefViewportWidth(popupWidth);
            scroll.setPrefViewportHeight(popupHeight);
            scroll.setMinSize(0, 0);
            scroll.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            scroll.getStyleClass().add("modal-scroll");
            card.getChildren().add(scroll);
        }

        card.setPrefSize(popupWidth, popupHeight);
        card.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        Stage popup = new Stage();
        popup.initStyle(javafx.stage.StageStyle.DECORATED);
        popup.setTitle(titulo(content));
        popup.initOwner(owner);
        popup.initModality(Modality.WINDOW_MODAL);
        popup.setResizable(false);
        popup.setScene(popupScene);
        popup.sizeToScene();
        popup.setOnShown(event -> posicionar(popup, owner));
        popup.showAndWait();
    }

    public static void showModalAndWait(Node source, Parent content) {
        if (source == null || content == null || source.getScene() == null) return;
        Window owner = source.getScene().getWindow();
        StackPane shell = new StackPane(content);
        shell.getStyleClass().add("modal-shell");
        Scene scene = new Scene(shell);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(JanelaPopup.class.getResource("/css/style.css").toExternalForm());
        scene.getStylesheets().addAll(source.getScene().getStylesheets());
        Stage popup = new Stage(javafx.stage.StageStyle.TRANSPARENT);
        popup.initOwner(owner);
        popup.initModality(Modality.WINDOW_MODAL);
        popup.setResizable(false);
        popup.setScene(scene);
        popup.sizeToScene();
        popup.setOnShown(event -> posicionar(popup, owner));
        popup.showAndWait();
    }

    public static Stage abrirJanela(Node source, Parent content, String title) {
        if (source == null || content == null || source.getScene() == null) return null;
        Window owner = source.getScene().getWindow();
        Scene scene = new Scene(content);
        scene.getStylesheets().add(JanelaPopup.class.getResource("/css/style.css").toExternalForm());
        scene.getStylesheets().addAll(source.getScene().getStylesheets());

        Stage window = new Stage(javafx.stage.StageStyle.DECORATED);
        window.initOwner(owner);
        window.initModality(Modality.NONE);
        window.setTitle(title);
        window.setResizable(true);
        window.setMinWidth(480);
        window.setMinHeight(520);
        window.setScene(scene);
        window.sizeToScene();
        window.setOnShown(event -> posicionar(window, owner));
        window.show();
        return window;
    }

    public static void close(Node source) {
        if (source != null && source.getScene() != null
                && source.getScene().getWindow() instanceof Stage stage) {
            stage.close();
        }
    }

    public static void showMessageAndWait(Node source, String title, String message) {
        VBox box = dialogBox(title, message, "ⓘ");
        Button close = new Button("Fechar");
        close.setDefaultButton(true);
        close.setStyle(primaryButtonStyle());
        HBox actions = new HBox(close);
        actions.setAlignment(Pos.CENTER_RIGHT);
        box.getChildren().add(actions);
        close.setOnAction(event -> close(box));
        showAndWait(source, box);
    }

    public static boolean showConfirmationAndWait(Node source, String title, String message) {
        boolean[] confirmed = {false};
        VBox box = dialogBox(title, message, "?");
        Button cancel = new Button("Cancelar");
        Button confirm = new Button("Confirmar");
        cancel.setStyle(secondaryButtonStyle());
        confirm.setStyle(primaryButtonStyle());
        confirm.setDefaultButton(true);
        cancel.setOnAction(event -> close(box));
        confirm.setOnAction(event -> {
            confirmed[0] = true;
            close(box);
        });
        HBox actions = new HBox(10, cancel, confirm);
        actions.setAlignment(Pos.CENTER_RIGHT);
        box.getChildren().add(actions);
        showAndWait(source, box);
        return confirmed[0];
    }

    private static VBox dialogBox(String title, String message, String iconText) {
        Label icon = new Label(iconText);
        icon.setMinSize(42, 42);
        icon.setAlignment(Pos.CENTER);
        icon.setStyle("-fx-background-color: #E8F4EC; -fx-background-radius: 14; -fx-text-fill: #28734F; -fx-font-size: 20px; -fx-font-weight: bold;");

        Label heading = new Label(title);
        heading.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #202B24;");
        Label body = new Label(message);
        body.setWrapText(true);
        body.setStyle("-fx-font-size: 13px; -fx-text-fill: #657168; -fx-line-spacing: 3px;");

        VBox text = new VBox(5, heading, body);
        HBox headingRow = new HBox(13, icon, text);
        headingRow.setAlignment(Pos.CENTER_LEFT);
        Region divider = new Region();
        divider.setMinHeight(1);
        divider.setMaxHeight(1);
        divider.setStyle("-fx-background-color: #E9EEEA;");

        VBox box = new VBox(18, headingRow, divider);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(28));
        box.setMinWidth(460);
        box.setMaxWidth(520);
        return box;
    }

    private static double[] dimensoesMaximas(Window owner) {
        Screen screen = owner == null
                ? Screen.getPrimary()
                : Screen.getScreensForRectangle(owner.getX(), owner.getY(), owner.getWidth(), owner.getHeight())
                        .stream().findFirst().orElse(Screen.getPrimary());
        Rectangle2D bounds = screen.getVisualBounds();
        return new double[]{Math.min(760, bounds.getWidth() * 0.86), Math.min(700, bounds.getHeight() * 0.84)};
    }

    private static void posicionar(Stage popup, Window owner) {
        if (owner == null) {
            popup.centerOnScreen();
            return;
        }
        double x = owner.getX() + (owner.getWidth() - popup.getWidth()) / 2;
        double y = owner.getY() + (owner.getHeight() - popup.getHeight()) / 2;
        popup.setX(x);
        popup.setY(y);
    }

    private static String titulo(Parent content) {
        String label = procurarTitulo(content);
        return label == null ? "Fazenda Digital" : label;
    }

    private static String procurarTitulo(Node node) {
        if (node instanceof Label label) {
            for (String classe : new String[]{"titulo-modal", "titulo-pagina", "titulo-secao"}) {
                if (label.getStyleClass().contains(classe) && label.getText() != null && !label.getText().isBlank()) {
                    return label.getText();
                }
            }
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                String text = procurarTitulo(child);
                if (text != null) return text;
            }
        }
        return null;
    }

    private static String primaryButtonStyle() {
        return "-fx-background-color: #176342; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 9; -fx-padding: 10 18; -fx-cursor: hand;";
    }

    private static String secondaryButtonStyle() {
        return "-fx-background-color: white; -fx-text-fill: #315642; -fx-border-color: #CFDCD1; -fx-border-radius: 9; -fx-background-radius: 9; -fx-font-weight: bold; -fx-padding: 9 17; -fx-cursor: hand;";
    }
}
