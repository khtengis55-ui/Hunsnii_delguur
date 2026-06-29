package com.example;

import com.example.database.DatabaseConnection;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        DatabaseConnection.getConnection();   // холболт эхлүүлэх

        Parent root = FXMLLoader.load(
            getClass().getResource("/com/example/login.fxml"));
        Scene scene = new Scene(root);
        stage.setTitle("Хүнсний дэлгүүр — Нэвтрэх");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        DatabaseConnection.closeConnection();  // апп хаагдахад холболт хаах
    }

    public static void main(String[] args) {
        launch();
    }
}