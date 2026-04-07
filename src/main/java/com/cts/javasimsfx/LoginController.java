package com.cts.javasimsfx;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the login screen. Handles user authentication
 * by validating credentials against the database via UserDAO,
 * and navigates to the dashboard on successful login.
 *
 * @author Kathleen Branche, Nathania
 * @version 1.0
 */
public class LoginController implements Initializable {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginBtn;

    @FXML
    private Label errorLabel;

    // Initializes the login form and sets up field change listeners
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        usernameField.textProperty().addListener((obs, oldVal, newVal) -> updateLoginButton());
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> updateLoginButton());
        updateLoginButton();
    }

    // Enables or disables the login button based on field content
    private void updateLoginButton() {
        loginBtn.setDisable(
                usernameField.getText().trim().isEmpty()
                        || passwordField.getText().isEmpty()
        );
    }

    // Validates credentials and navigates to dashboard on success
    @FXML
    private void handleLogin() throws IOException {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        UserDAO userDAO = new UserDAO();
        User user = userDAO.loginUser(username, password);

        if (user != null) {
            SessionManager.setCurrentUser(user);

            FXMLLoader loader = new FXMLLoader(getClass()
                    .getResource("/com/cts/javasimsfx/dashboard-view.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) loginBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("SIMS - Dashboard");
        } else {
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        }
    }

    // Navigates to the user registration screen
    @FXML
    private void goToRegister() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass()
                .getResource("/com/cts/javasimsfx/register-user-view.fxml"));
        Parent root = loader.load();

        Stage stage = (Stage) loginBtn.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("SIMS - Register");
    }
}
