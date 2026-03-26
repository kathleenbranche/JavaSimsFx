package com.cts.javasimsfx;

import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ResourceBundle;

public class RegisterUserController implements Initializable {

    @FXML private TextField tBoxFullName;
    @FXML private TextField tBoxEmail;
    @FXML private PasswordField tBoxPassword;
    @FXML private PasswordField tBoxConfirmPassword;
    @FXML private Label lblStatus;
    @FXML private Button btnRegister;
    @FXML private Hyperlink lnkBackToLogin;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
    }

    @FXML
    private void registerUser(ActionEvent event) {
        String fullName  = tBoxFullName.getText().trim();
        String email     = tBoxEmail.getText().trim();
        String password  = tBoxPassword.getText();
        String confirm   = tBoxConfirmPassword.getText();

        // --- Validation ---
        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            showMessage("All fields are required.", Color.web("#e67e22"));
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            showMessage("Please enter a valid email address.", Color.web("#e67e22"));
            return;
        }

        if (!password.equals(confirm)) {
            showMessage("Passwords do not match.", Color.RED);
            return;
        }

        if (password.length() < 6) {
            showMessage("Password must be at least 6 characters.", Color.web("#e67e22"));
            return;
        }

        try {
            DatabaseConnection dc = new DatabaseConnection();

            // Check for duplicate username
            dc.ps = dc.con.prepareStatement(
                "SELECT username FROM tbluser WHERE username = ?");
            dc.ps.setString(1, email);
            dc.rst = dc.ps.executeQuery();
            if (dc.rst.next()) {
                showMessage("An account with this email already exists.", Color.RED);
                return;
            }

            // Split full name into first and last
            String[] parts     = fullName.split(" ", 2);
            String firstName   = parts[0];
            String lastName    = parts.length > 1 ? parts[1] : parts[0];

            // Insert into tblstaff (address fields default to "N/A" until profile is updated)
            dc.ps = dc.con.prepareStatement(
                "INSERT INTO tblstaff (firstname, lastname, street1, city, country, mobilephone, email, role, active) " +
                "VALUES (?, ?, 'N/A', 'N/A', 'N/A', 'N/A', ?, 'Admin', 1)",
                Statement.RETURN_GENERATED_KEYS);
            dc.ps.setString(1, firstName);
            dc.ps.setString(2, lastName);
            dc.ps.setString(3, email);
            dc.ps.executeUpdate();

            // Retrieve the generated staffid
            int staffId = 0;
            ResultSet keys = dc.ps.getGeneratedKeys();
            if (keys.next()) {
                staffId = keys.getInt(1);
            }

            // Insert into tbluser
            dc.ps = dc.con.prepareStatement(
                "INSERT INTO tbluser (username, password, userrole, staffid, active) VALUES (?, ?, 'Admin', ?, 1)");
            dc.ps.setString(1, email);
            dc.ps.setString(2, password);
            dc.ps.setInt(3, staffId);
            dc.ps.executeUpdate();

            // Success — navigate back to login after a short pause
            btnRegister.setDisable(true);
            showMessage("Account created successfully! Redirecting to login...", Color.GREEN);
            PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
            pause.setOnFinished(e -> navigateToLogin());
            pause.play();

        } catch (SQLException e) {
            showMessage("Registration failed: " + e.getMessage(), Color.RED);
            e.printStackTrace();
        }
    }

    @FXML
    private void backToLogin(ActionEvent event) {
        navigateToLogin();
    }

    private void navigateToLogin() {
        try {
            JavaSimsFxApp app = new JavaSimsFxApp();
            app.changeScene("login-view.fxml", 1100, 750);
        } catch (IOException e) {
            showMessage("Could not load login screen.", Color.RED);
            e.printStackTrace();
        }
    }

    private void showMessage(String message, Color color) {
        lblStatus.setTextFill(color);
        lblStatus.setText(message);
    }
}
