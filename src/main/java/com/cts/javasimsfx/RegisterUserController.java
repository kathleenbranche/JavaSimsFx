package com.cts.javasimsfx;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the user registration screen. Validates input fields
 * including email format, password length, and duplicate checks,
 * then creates a new user account via UserDAO.
 *
 * @author Kathleen Branche, Nathania
 * @version 1.0
 */
public class RegisterUserController implements Initializable {

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField usernameField;

    @FXML
    private ComboBox<String> roleComboBox;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Button registerBtn;

    @FXML
    private Label fullNameError;

    @FXML
    private Label emailError;

    @FXML
    private Label usernameError;

    @FXML
    private Label passwordError;

    @FXML
    private Label confirmPasswordError;

    // Initializes the registration form and populates the role dropdown
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        roleComboBox.setItems(FXCollections.observableArrayList("Guest", "Employee", "Admin"));
        roleComboBox.setValue("Guest");
    }

    // Validates all input fields and creates a new user account
    @FXML
    private void handleRegister() throws IOException {
        // Clear all error labels
        hideError(fullNameError);
        hideError(emailError);
        hideError(usernameError);
        hideError(passwordError);
        hideError(confirmPasswordError);

        // Get values
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String username = usernameField.getText().trim();
        String role = roleComboBox.getValue();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validate
        boolean valid = true;

        if (fullName.isEmpty()) {
            showError(fullNameError);
            valid = false;
        }

        if (email.isEmpty() || !email.contains("@") || !email.contains(".")
                || email.indexOf("@") < 1 || email.lastIndexOf(".") <= email.indexOf("@") + 1) {
            showError(emailError);
            valid = false;
        }

        if (username.isEmpty()) {
            showError(usernameError);
            valid = false;
        }

        if (password.length() < 6) {
            showError(passwordError);
            valid = false;
        }

        if (!password.equals(confirmPassword)) {
            showError(confirmPasswordError);
            valid = false;
        }

        if (!valid) {
            return;
        }

        // Check duplicates
        UserDAO userDAO = new UserDAO();

        if (userDAO.usernameExists(username)) {
            usernameError.setText("Username already taken.");
            showError(usernameError);
            return;
        }

        if (userDAO.emailExists(email)) {
            emailError.setText("Email already registered.");
            showError(emailError);
            return;
        }

        // Build user and register
        User user = new User();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password);
        user.setRole(role);

        if (userDAO.registerUser(user)) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Registration Successful");
            alert.setHeaderText(null);
            alert.setContentText("Account created! Please log in.");
            alert.showAndWait();
            goToLogin();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Registration Failed");
            alert.setHeaderText(null);
            alert.setContentText("Something went wrong. Try again.");
            alert.showAndWait();
        }
    }

    // Navigates back to the login screen
    @FXML
    private void goToLogin() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass()
                .getResource("/com/cts/javasimsfx/login-view.fxml"));
        Parent root = loader.load();

        Stage stage = (Stage) registerBtn.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("SIMS - Login");
    }

    // Makes a validation error label visible
    private void showError(Label label) {
        label.setVisible(true);
        label.setManaged(true);
    }

    // Hides a validation error label
    private void hideError(Label label) {
        label.setVisible(false);
        label.setManaged(false);
    }
}
