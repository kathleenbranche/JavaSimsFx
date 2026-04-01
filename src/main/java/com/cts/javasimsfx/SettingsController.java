package com.cts.javasimsfx;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;

public class SettingsController implements Initializable {

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField emailField;

    @FXML
    private Label roleBadge;

    @FXML
    private Hyperlink editProfileLink;

    @FXML
    private Button saveProfileBtn;

    @FXML
    private PasswordField currentPasswordField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private PasswordField confirmNewPasswordField;

    @FXML
    private Label passwordErrorLabel;

    @FXML
    private Button updatePasswordBtn;

    @FXML
    private FlowPane categoriesFlowPane;

    @FXML
    private FlowPane locationsFlowPane;

    @FXML
    private Hyperlink addCategoryLink;

    @FXML
    private Hyperlink addLocationLink;

    @FXML
    private Button logoutBtn;

    private User currentUser;
    private boolean editMode = false;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        currentUser = SessionManager.getCurrentUser();

        if (currentUser != null) {
            fullNameField.setText(currentUser.getFullName() != null ? currentUser.getFullName() : "");
            emailField.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
            roleBadge.setText(currentUser.getRole() != null ? currentUser.getRole().toUpperCase() : "");
        }

        loadCategories();
        loadLocations();
    }

    private void loadCategories() {
        categoriesFlowPane.getChildren().clear();
        String sql = "SELECT category_id, category_name FROM categories ORDER BY category_name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int catId = rs.getInt("category_id");
                String catName = rs.getString("category_name");
                categoriesFlowPane.getChildren().add(createChip(catName, () -> handleDeleteCategory(catId, catName)));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadLocations() {
        locationsFlowPane.getChildren().clear();
        String sql = "SELECT location_id, location_name FROM locations ORDER BY location_name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int locId = rs.getInt("location_id");
                String locName = rs.getString("location_name");
                locationsFlowPane.getChildren().add(createChip(locName, () -> handleDeleteLocation(locId, locName)));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private HBox createChip(String text, Runnable onDelete) {
        HBox chip = new HBox(6);
        chip.setAlignment(Pos.CENTER_LEFT);
        chip.setStyle("-fx-background-color: #F3F4F6; -fx-background-radius: 20; -fx-padding: 6 12 6 12; -fx-border-color: #E5E7EB; -fx-border-radius: 20;");

        Label label = new Label(text);
        label.setStyle("-fx-font-size: 13px; -fx-text-fill: #374151;");

        Button deleteBtn = new Button("×");
        deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #6B7280; -fx-font-size: 12px; -fx-cursor: hand; -fx-border-color: transparent; -fx-padding: 0 0 0 4;");
        deleteBtn.setOnAction(e -> onDelete.run());

        chip.getChildren().addAll(label, deleteBtn);
        return chip;
    }

    @FXML
    private void handleEditProfile() {
        editMode = true;
        fullNameField.setEditable(true);
        fullNameField.setStyle("-fx-background-color: white; -fx-background-radius: 6; -fx-border-color: #1565C0; -fx-border-radius: 6; -fx-padding: 8 12 8 12; -fx-font-size: 13px;");
        emailField.setEditable(true);
        emailField.setStyle("-fx-background-color: white; -fx-background-radius: 6; -fx-border-color: #1565C0; -fx-border-radius: 6; -fx-padding: 8 12 8 12; -fx-font-size: 13px;");
        saveProfileBtn.setVisible(true);
        saveProfileBtn.setManaged(true);
        editProfileLink.setVisible(false);
        editProfileLink.setManaged(false);
    }

    @FXML
    private void handleSaveProfile() {
        String newName = fullNameField.getText().trim();
        String newEmail = emailField.getText().trim();

        if (newName.isEmpty() || newEmail.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Name and email cannot be empty.");
            return;
        }

        if (!newEmail.matches("^[\\w.%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please enter a valid email address.");
            return;
        }

        String sql = "UPDATE users SET full_name = ?, email = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newName);
            ps.setString(2, newEmail);
            ps.setInt(3, currentUser.getUserId());

            if (ps.executeUpdate() > 0) {
                currentUser.setFullName(newName);
                currentUser.setEmail(newEmail);
                SessionManager.setCurrentUser(currentUser);

                showAlert(Alert.AlertType.INFORMATION, "Success", "Profile updated successfully.");

                // Reset to read-only
                fullNameField.setEditable(false);
                emailField.setEditable(false);
                String readOnlyStyle = "-fx-background-color: #F5F5F5; -fx-background-radius: 6; -fx-border-color: #E0E0E0; -fx-border-radius: 6; -fx-padding: 8 12 8 12; -fx-font-size: 13px;";
                fullNameField.setStyle(readOnlyStyle);
                emailField.setStyle(readOnlyStyle);
                saveProfileBtn.setVisible(false);
                saveProfileBtn.setManaged(false);
                editProfileLink.setVisible(true);
                editProfileLink.setManaged(true);
                editMode = false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleUpdatePassword() {
        passwordErrorLabel.setVisible(false);
        passwordErrorLabel.setManaged(false);

        String current = currentPasswordField.getText();
        String newPass = newPasswordField.getText();
        String confirm = confirmNewPasswordField.getText();

        if (current.isEmpty() || newPass.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill all password fields.");
            return;
        }

        if (newPass.length() < 6) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Password must be at least 6 characters.");
            return;
        }

        if (!newPass.equals(confirm)) {
            passwordErrorLabel.setVisible(true);
            passwordErrorLabel.setManaged(true);
            return;
        }

        // Verify current password
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT user_id FROM users WHERE user_id = ? AND password = ?")) {
                ps.setInt(1, currentUser.getUserId());
                ps.setString(2, current);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        showAlert(Alert.AlertType.ERROR, "Error", "Current password is incorrect.");
                        return;
                    }
                }
            }

            // Update password
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE users SET password = ? WHERE user_id = ?")) {
                ps.setString(1, newPass);
                ps.setInt(2, currentUser.getUserId());
                if (ps.executeUpdate() > 0) {
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Password updated successfully.");
                    currentPasswordField.clear();
                    newPasswordField.clear();
                    confirmNewPasswordField.clear();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddCategory() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Category");
        dialog.setHeaderText("Enter new category name:");
        dialog.setContentText(null);

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                String sql = "INSERT INTO categories (category_name) VALUES (?)";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, name.trim());
                    ps.executeUpdate();
                    loadCategories();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void handleDeleteCategory(int categoryId, String categoryName) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Category");
        alert.setHeaderText(null);
        alert.setContentText("Delete category: " + categoryName + "?\nItems in this category will be unlinked.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String sql = "DELETE FROM categories WHERE category_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, categoryId);
                ps.executeUpdate();
                loadCategories();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleAddLocation() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Location");
        dialog.setHeaderText("Enter new location name:");
        dialog.setContentText(null);

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                String sql = "INSERT INTO locations (location_name) VALUES (?)";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, name.trim());
                    ps.executeUpdate();
                    loadLocations();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void handleDeleteLocation(int locationId, String locationName) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Location");
        alert.setHeaderText(null);
        alert.setContentText("Delete location: " + locationName + "?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String sql = "DELETE FROM locations WHERE location_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, locationId);
                ps.executeUpdate();
                loadLocations();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleLogout() throws IOException {
        SessionManager.clearSession();
        navigateTo("/com/cts/javasimsfx/login-view.fxml", "SIMS - Login");
    }

    @FXML
    private void goToDashboard() throws IOException {
        navigateTo("/com/cts/javasimsfx/dashboard-view.fxml", "SIMS - Dashboard");
    }

    @FXML
    private void goToInventory() throws IOException {
        navigateTo("/com/cts/javasimsfx/inventory-view.fxml", "SIMS - Inventory");
    }

    @FXML
    private void goToSuppliers() throws IOException {
        navigateTo("/com/cts/javasimsfx/suppliers-view.fxml", "SIMS - Suppliers");
    }

    @FXML
    private void goToPurchaseOrders() throws IOException {
        navigateTo("/com/cts/javasimsfx/purchase-orders-view.fxml", "SIMS - Purchase Orders");
    }

    @FXML
    private void goToReports() throws IOException {
        navigateTo("/com/cts/javasimsfx/reports-view.fxml", "SIMS - Reports");
    }

    private void navigateTo(String fxmlPath, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root = loader.load();
        Stage stage = (Stage) logoutBtn.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle(title);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
