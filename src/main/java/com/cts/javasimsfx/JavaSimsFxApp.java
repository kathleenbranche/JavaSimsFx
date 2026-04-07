package com.cts.javasimsfx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

public class JavaSimsFxApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass()
                .getResource("/com/cts/javasimsfx/login-view.fxml"));
        Parent root = fxmlLoader.load();

        Scene scene = new Scene(root, 900, 600);
        stage.setTitle("SIMS - School Inventory Management System");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/img/devforge_logo.png")));
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
