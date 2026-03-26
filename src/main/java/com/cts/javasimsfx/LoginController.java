package com.cts.javasimsfx;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.event.ActionEvent;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.sql.SQLException;

public class LoginController implements Initializable {

    @FXML private Button btnLogin;
    @FXML private TextField tBoxUsername;
    @FXML private PasswordField tBoxPassword;
    @FXML private TextField tBoxPasswordVisible;
    @FXML private CheckBox chkShowPassword;
    @FXML private ComboBox<String> cBoxRole;
    @FXML private Label lblWrongLogin;
    @FXML private Hyperlink lblRegister;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        tBoxPasswordVisible.textProperty().bindBidirectional(tBoxPassword.textProperty());
        loadRolesFromDatabase();
    }

    private void loadRolesFromDatabase() {
        try {
            DatabaseConnection dc = new DatabaseConnection();
            String query = "SELECT DISTINCT userrole FROM tblUser WHERE active = 1";
            dc.rst = dc.stat.executeQuery(query);
            while (dc.rst.next()) {
                cBoxRole.getItems().add(dc.rst.getString("userrole"));
            }
        } catch (Exception e) {
            cBoxRole.setItems(FXCollections.observableArrayList("School Supervisor", "School Superintendent", "Admin"));
        }
    }

    @FXML
    void userLogin(ActionEvent event) throws IOException, SQLException {
        checkLogin();
    }

    @FXML
    private void checkLogin() throws IOException, SQLException {
        JavaSimsFxApp d = new JavaSimsFxApp();
        String username = tBoxUsername.getText().trim();
        String password = tBoxPassword.getText();
        String role = cBoxRole.getValue();

        if (username.isEmpty() || password.isEmpty() || role == null) {
            lblWrongLogin.setTextFill(Color.BLUE);
            lblWrongLogin.setText("Please enter your username, password and role.");
            return;
        }

        DatabaseConnection dc = new DatabaseConnection();
        String query = "SELECT username, password, active FROM tblUser WHERE username = ? AND password = ? AND userRole = ? AND active = 1";
        dc.ps = dc.con.prepareStatement(query);
        dc.ps.setString(1, username);
        dc.ps.setString(2, password);
        dc.ps.setString(3, role);
        dc.rst = dc.ps.executeQuery();

        if (dc.rst.next()) {
            lblWrongLogin.setTextFill(Color.GREEN);
            lblWrongLogin.setText("Credentials Authenticated");
            d.changeScene("dashboard-view.fxml", 1220, 850);
        } else {
            lblWrongLogin.setTextFill(Color.RED);
            lblWrongLogin.setText("Wrong username, password or role!");
        }
    }

    @FXML
    private void togglePassword(ActionEvent event) {
        if (chkShowPassword.isSelected()) {
            tBoxPasswordVisible.setVisible(true);
            tBoxPasswordVisible.setManaged(true);
            tBoxPassword.setVisible(false);
            tBoxPassword.setManaged(false);
        } else {
            tBoxPassword.setVisible(true);
            tBoxPassword.setManaged(true);
            tBoxPasswordVisible.setVisible(false);
            tBoxPasswordVisible.setManaged(false);
        }
    }

    @FXML
    private void forgotId(ActionEvent event) {
        lblWrongLogin.setTextFill(Color.BLUE);
        lblWrongLogin.setText("Please contact your system administrator.");
    }

    @FXML
    void registerUser(ActionEvent event) throws IOException {
        try {
            JavaSimsFxApp d = new JavaSimsFxApp();
            d.changeScene("register-user-view.fxml", 1100, 750);
        } catch (IOException e) {
            throw new IOException(e);
        }
    }
}
