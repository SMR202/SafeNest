package com.example;

import com.example.controller.SplashController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load the splash screen
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/splash.fxml"));
        Parent root = loader.load();

        // Get the controller and pass the stage
        SplashController controller = loader.getController();
        controller.setStage(primaryStage);

        // Load the CSS stylesheet
        Scene scene = new Scene(root, 800, 600);
        scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());

        // Set up the stage - undecorated for splash screen
        primaryStage.initStyle(StageStyle.UNDECORATED);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
