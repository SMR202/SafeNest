package com.example;

import com.example.controller.SplashController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Set application icon for window title bar and taskbar
        try {
            Image icon = new Image(getClass().getResourceAsStream("/com/example/images/app-icon.png"));
            primaryStage.getIcons().add(icon);
        } catch (Exception e) {
            System.err.println("Failed to load app icon: " + e.getMessage());
        }

        // Debug mode - Load dashboard page directly
        /*
         * FXMLLoader loader = new
         * FXMLLoader(getClass().getResource("/com/example/dashboard.fxml"));
         * Parent root = loader.load();
         * Scene scene = new Scene(root, 1400, 800);
         * scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").
         * toExternalForm());
         * primaryStage.setTitle("SafeNest - Dashboard");
         * primaryStage.setScene(scene);
         * primaryStage.setMinWidth(1200);
         * primaryStage.setMinHeight(700);
         * primaryStage.show();
         */

        // Production mode - Load splash screen first
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/splash.fxml"));
        Parent root = loader.load();
        SplashController controller = loader.getController();
        controller.setStage(primaryStage);
        Scene scene = new Scene(root, 800, 600);
        scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());
        primaryStage.initStyle(StageStyle.UNDECORATED);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();

    }

    public static void main(String[] args) {
        // Temporary: Generate password hash
        String password = "password123";
        String hashedPassword = com.safenest.util.PasswordHasher.hashPassword(password);

        System.out.println("======================================");
        System.out.println("Password: " + password);
        System.out.println("Hashed Password: " + hashedPassword);
        System.out.println("======================================");
        System.out.println("\nRun this SQL in SSMS:");
        System.out.println(
                "UPDATE Users SET password_hash = '" + hashedPassword + "' WHERE email = 'sameeramjad202@gmail.com';");
        System.out.println("======================================\n");

        launch(args);
    }
}
