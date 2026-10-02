package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.config.DatabaseConfig;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/listar-animal.fxml")
        );

        Scene scene = new Scene(loader.load());

        stage.setTitle("Fazenda Digital");
        stage.setScene(scene);
        stage.show();
    }


    public static void main(String[] args) {
        DatabaseConfig.migrate();
        launch(args);
    }
}