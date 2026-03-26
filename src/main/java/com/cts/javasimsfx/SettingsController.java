package com.cts.javasimsfx;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class SettingsController implements Initializable {

    @FXML private TextField     txtName;
    @FXML private TextField     txtEmail;

    @FXML private PasswordField pwdCurrent;
    @FXML private TextField     txtCurrentVisible;
    @FXML private CheckBox      chkShowCurrent;

    @FXML private PasswordField pwdNew;
    @FXML private TextField     txtNewVisible;
    @FXML private CheckBox      chkShowNew;

    @FXML private PasswordField pwdConfirm;
    @FXML private TextField     txtConfirmVisible;
    @FXML private CheckBox      chkShowConfirm;

    @FXML private Label lblStatus;

    // Simulated stored credentials
    private String storedPassword = "admin123";

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        txtName.setText("Admin User");
        txtEmail.setText("admin@school.edu");
    }

    // --- Profile -----------------------------------------------------------------

    @FXML
    private void editProfile(ActionEvent event) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Profile");
        dialog.setHeaderText("Update your administrative profile.");

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16, 20, 10, 10));

        TextField fName  = new TextField(txtName.getText());
        fName.setPromptText("Full name");
        fName.setPrefWidth(260);
        TextField fEmail = new TextField(txtEmail.getText());
        fEmail.setPromptText("Email address");
        fEmail.setPrefWidth(260);

        grid.addRow(0, new Label("Name:"),  fName);
        grid.addRow(1, new Label("Email:"), fEmail);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(400);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn == saveBtn) {
                String n = fName.getText().trim();
                String e = fEmail.getText().trim();
                if (!n.isEmpty())  txtName.setText(n);
                if (!e.isEmpty())  txtEmail.setText(e);
            }
        });
    }

    // --- Show / hide toggles -----------------------------------------------------

    @FXML
    private void toggleShowCurrent(ActionEvent event) {
        toggle(pwdCurrent, txtCurrentVisible, chkShowCurrent);
    }

    @FXML
    private void toggleShowNew(ActionEvent event) {
        toggle(pwdNew, txtNewVisible, chkShowNew);
    }

    @FXML
    private void toggleShowConfirm(ActionEvent event) {
        toggle(pwdConfirm, txtConfirmVisible, chkShowConfirm);
    }

    private void toggle(PasswordField pwd, TextField txt, CheckBox chk) {
        if (chk.isSelected()) {
            txt.setText(pwd.getText());
            txt.setVisible(true);
            pwd.setVisible(false);
        } else {
            pwd.setText(txt.getText());
            pwd.setVisible(true);
            txt.setVisible(false);
        }
    }

    // --- Save password -----------------------------------------------------------

    @FXML
    private void saveChanges(ActionEvent event) {
        String current = chkShowCurrent.isSelected() ? txtCurrentVisible.getText() : pwdCurrent.getText();
        String newPwd  = chkShowNew.isSelected()     ? txtNewVisible.getText()     : pwdNew.getText();
        String confirm = chkShowConfirm.isSelected() ? txtConfirmVisible.getText() : pwdConfirm.getText();

        if (!current.equals(storedPassword)) {
            setStatus("Current password is incorrect.", false);
            return;
        }
        if (newPwd.isEmpty()) {
            setStatus("New password cannot be empty.", false);
            return;
        }
        if (newPwd.length() < 6) {
            setStatus("New password must be at least 6 characters.", false);
            return;
        }
        if (!newPwd.equals(confirm)) {
            setStatus("New passwords do not match.", false);
            return;
        }

        storedPassword = newPwd;

        // Clear all fields and reset toggles
        pwdCurrent.clear();       txtCurrentVisible.clear();
        pwdNew.clear();           txtNewVisible.clear();
        pwdConfirm.clear();       txtConfirmVisible.clear();

        chkShowCurrent.setSelected(false);
        chkShowNew.setSelected(false);
        chkShowConfirm.setSelected(false);

        pwdCurrent.setVisible(true);   txtCurrentVisible.setVisible(false);
        pwdNew.setVisible(true);       txtNewVisible.setVisible(false);
        pwdConfirm.setVisible(true);   txtConfirmVisible.setVisible(false);

        setStatus("Password updated successfully.", true);
    }

    private void setStatus(String message, boolean success) {
        lblStatus.setText(message);
        lblStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: " +
                           (success ? "#27ae60;" : "#e74c3c;"));
    }

    // --- Navigation --------------------------------------------------------------

    @FXML private void navSettings(ActionEvent event) { /* already here */ }

    @FXML private void navDashboard(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("dashboard-view.fxml", 1220, 850);
    }
    @FXML private void navInventory(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("inventory-view.fxml", 1220, 850);
    }
    @FXML private void navCategories(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("categories-view.fxml", 1220, 850);
    }
    @FXML private void navLocations(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("locations-view.fxml", 1220, 850);
    }
    @FXML private void navReports(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("reports-view.fxml", 1220, 850);
    }
    @FXML private void navSuppliers(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("suppliers-view.fxml", 1220, 850);
    }
    @FXML private void logout(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("login-view.fxml", 1100, 750);
    }
}
