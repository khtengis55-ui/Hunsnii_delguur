package com.example.controller;

import com.example.dao.UserDAO;
import com.example.models.User;
import com.example.util.SessionManager;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Нэр болон нууц үгээ оруулна уу.");
            return;
        }

        User user = userDAO.login(username, password);
        if (user != null) {
            SessionManager.setUser(user);
            openMainWindow();
        } else {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Нэр эсвэл нууц үг буруу байна.");
        }
    }

    private void openMainWindow() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/example/main.fxml"));
            Stage stage = (Stage) messageLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Хүнсний дэлгүүр — Барааны бүртгэл");
            stage.centerOnScreen();
        } catch (Exception e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Үндсэн цонх ачаалахад алдаа: " + e.getMessage());
            e.printStackTrace();
        }
    }
}