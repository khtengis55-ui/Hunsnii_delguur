package com.example.controller;

import com.example.dao.UserDAO;
import com.example.models.User;
import com.example.util.SessionManager;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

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
            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText("Тавтай морил, " + user.getFullName()
                + " (" + user.getRole() + ")");
            // TODO: дараагийн алхамд энд main.fxml (үндсэн цонх) руу шилжүүлнэ
        } else {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Нэр эсвэл нууц үг буруу байна.");
        }
    }
}