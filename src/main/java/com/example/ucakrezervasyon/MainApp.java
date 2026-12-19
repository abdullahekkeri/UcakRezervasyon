package com.example.ucakrezervasyon;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("SkyWay - Uçak Bileti Rezervasyon Sistemi");
        Ekranlar.giris(primaryStage);
        primaryStage.show();
    }

    public static void main(String[] args) {
        // JavaFX uygulamasını doğrudan başlatır
        launch(args);
    }
}