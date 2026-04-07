package com.cts.javasimsfx;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

/**
 * Controller for the settings screen. Manages user profile editing,
 * password changes, and system preferences including category
 * and location management with add/delete functionality.
 *
 * @author Kathleen Branche, Nathania
 * @version 1.0
 */
public class SettingsController extends BaseController implements Initializable {

    // Returns the logout button node for stage resolution
    @Override
    protected Node getStageNode() { return logoutBtn; }

    // Returns the page title for polymorphic identification
    @Override
    protected String getPageTitle() { return "Settings"; }

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField emailField;

    @FXML
    private Label roleBadge;

    @FXML
    private Button editProfileLink;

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
    private VBox categoriesFlowPane;

    @FXML
    private VBox locationsFlowPane;

    @FXML
    private Button addCategoryLink;

    @FXML
    private Button addLocationLink;

    @FXML
    private Button logoutBtn;

    @FXML
    private VBox systemPreferencesSection;

    @FXML
    private Button navInventory;

    @FXML
    private Button navSuppliers;

    @FXML
    private Button navPurchaseOrders;

    private User currentUser;
    private boolean editMode = false;

    // Loads user profile, categories, locations, and role settings
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        printPageInfo();
        applyRoleRestrictions();
        currentUser = SessionManager.getCurrentUser();

        if (currentUser != null) {
            fullNameField.setText(currentUser.getFullName() != null ? currentUser.getFullName() : "");
            emailField.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
            roleBadge.setText(currentUser.getRole() != null ? currentUser.getRole().toUpperCase() : "");
        }

        loadCategories();
        loadLocations();
    }

    // Hides system preferences for non-Admin users
    private void applyRoleRestrictions() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null && "Guest".equals(currentUser.getRole())) {
            navInventory.setVisible(false);
            navInventory.setManaged(false);
            navSuppliers.setVisible(false);
            navSuppliers.setManaged(false);
            navPurchaseOrders.setVisible(false);
            navPurchaseOrders.setManaged(false);
            systemPreferencesSection.setVisible(false);
            systemPreferencesSection.setManaged(false);
        }
    }

    // Fetches categories from the database and displays as chips
    private void loadCategories() {
        categoriesFlowPane.getChildren().clear();
        String sql = "SELECT category_id, category_name FROM categories ORDER BY category_name ASC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                int catId = rs.getInt("category_id");
                String catName = rs.getString("category_name");
                categoriesFlowPane.getChildren().add(createChip(catName, "category", catId, catName));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }
    }

    // Fetches locations from the database and displays as chips
    private void loadLocations() {
        locationsFlowPane.getChildren().clear();
        String sql = "SELECT location_id, location_name FROM locations ORDER BY location_name ASC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                int locId = rs.getInt("location_id");
                String locName = rs.getString("location_name");
                locationsFlowPane.getChildren().add(createChip(locName, "location", locId, locName));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }
    }

    // Creates a removable chip UI component for a category or location
    private HBox createChip(String text, String chipType, int chipId, String chipName) {
        HBox chip = new HBox(6);
        chip.setAlignment(Pos.CENTER_LEFT);
        chip.setStyle("-fx-background-color: #F3F4F6; -fx-background-radius: 20; -fx-padding: 6 12 6 12; -fx-border-color: #E5E7EB; -fx-border-radius: 20;");

        Label label = new Label(text);
        label.setStyle("-fx-font-size: 13px; -fx-text-fill: #374151;");

        Button deleteBtn = new Button("×");
        deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #6B7280; -fx-font-size: 12px; -fx-cursor: hand; -fx-border-color: transparent; -fx-padding: 0 0 0 4;");
        deleteBtn.setOnAction(e -> {
            if ("category".equals(chipType)) {
                handleDeleteCategory(chipId, chipName);
            } else if ("location".equals(chipType)) {
                handleDeleteLocation(chipId, chipName);
            }
        });

        chip.getChildren().addAll(label, deleteBtn);
        return chip;
    }

    // Enables editing of profile fields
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

    // Validates and saves updated profile information
    @FXML
    private void handleSaveProfile() {
        String newName = fullNameField.getText().trim();
        String newEmail = emailField.getText().trim();

        if (newName.isEmpty() || newEmail.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Name and email cannot be empty.");
            return;
        }

        if (newEmail.isEmpty() || !newEmail.contains("@") || !newEmail.contains(".")
                || newEmail.indexOf("@") < 1 || newEmail.lastIndexOf(".") <= newEmail.indexOf("@") + 1) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please enter a valid email address.");
            return;
        }

        String sql = "UPDATE users SET full_name = ?, email = ? WHERE user_id = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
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
        } finally {
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }
    }

    // Validates and updates the user's password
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
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement("SELECT user_id FROM users WHERE user_id = ? AND password = ?");
            ps.setInt(1, currentUser.getUserId());
            ps.setString(2, current);
            rs = ps.executeQuery();
            if (!rs.next()) {
                showAlert(Alert.AlertType.ERROR, "Error", "Current password is incorrect.");
                return;
            }
            rs.close();
            ps.close();

            // Update password
            ps = conn.prepareStatement("UPDATE users SET password = ? WHERE user_id = ?");
            ps.setString(1, newPass);
            ps.setInt(2, currentUser.getUserId());
            if (ps.executeUpdate() > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Password updated successfully.");
                currentPasswordField.clear();
                newPasswordField.clear();
                confirmNewPasswordField.clear();
            }
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }
    }

    // Opens a dialog to add a new category
    @FXML
    private void handleAddCategory() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Add Category");
        VBox vbox = new VBox(12);
        vbox.setStyle("-fx-padding: 20;");
        Label prompt = new Label("Enter new category name:");
        TextField nameField = new TextField();
        nameField.setPromptText("Category name");
        Button okBtn = new Button("Add");
        Button cancelBtn = new Button("Cancel");
        HBox buttons = new HBox(10, okBtn, cancelBtn);
        vbox.getChildren().addAll(prompt, nameField, buttons);
        dialog.setScene(new Scene(vbox, 300, 150));
        okBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Category name cannot be empty.");
                return;
            }
            String sql = "INSERT INTO categories (category_name) VALUES (?)";
            Connection conn = null;
            PreparedStatement ps = null;
            try {
                conn = DatabaseConnection.getConnection();
                ps = conn.prepareStatement(sql);
                ps.setString(1, name);
                ps.executeUpdate();
                loadCategories();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Category added successfully.");
            } catch (SQLException ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add category.");
            } finally {
                if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
                if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
            }
            dialog.close();
        });
        cancelBtn.setOnAction(e -> dialog.close());
        dialog.showAndWait();
    }

    // Confirms and deletes a category from the database
    private void handleDeleteCategory(int categoryId, String categoryName) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Category");
        alert.setHeaderText(null);
        alert.setContentText("Delete category: " + categoryName + "?\nItems in this category will be unlinked.");

        alert.showAndWait();
        if (alert.getResult() == ButtonType.OK) {
            String sql = "DELETE FROM categories WHERE category_id = ?";
            Connection conn = null;
            PreparedStatement ps = null;
            try {
                conn = DatabaseConnection.getConnection();
                ps = conn.prepareStatement(sql);
                ps.setInt(1, categoryId);
                ps.executeUpdate();
                loadCategories();
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
                if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
            }
        }
    }

    // Opens a dialog to add a new location
    @FXML
    private void handleAddLocation() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Add Location");
        VBox vbox = new VBox(12);
        vbox.setStyle("-fx-padding: 20;");
        Label prompt = new Label("Enter new location name:");
        TextField nameField = new TextField();
        nameField.setPromptText("Location name");
        Button okBtn = new Button("Add");
        Button cancelBtn = new Button("Cancel");
        HBox buttons = new HBox(10, okBtn, cancelBtn);
        vbox.getChildren().addAll(prompt, nameField, buttons);
        dialog.setScene(new Scene(vbox, 300, 150));
        okBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Location name cannot be empty.");
                return;
            }
            String sql = "INSERT INTO locations (location_name) VALUES (?)";
            Connection conn = null;
            PreparedStatement ps = null;
            try {
                conn = DatabaseConnection.getConnection();
                ps = conn.prepareStatement(sql);
                ps.setString(1, name);
                ps.executeUpdate();
                loadLocations();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Location added successfully.");
            } catch (SQLException ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add location.");
            } finally {
                if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
                if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
            }
            dialog.close();
        });
        cancelBtn.setOnAction(e -> dialog.close());
        dialog.showAndWait();
    }

    // Confirms and deletes a location from the database
    private void handleDeleteLocation(int locationId, String locationName) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Location");
        alert.setHeaderText(null);
        alert.setContentText("Delete location: " + locationName + "?");

        alert.showAndWait();
        if (alert.getResult() == ButtonType.OK) {
            String sql = "DELETE FROM locations WHERE location_id = ?";
            Connection conn = null;
            PreparedStatement ps = null;
            try {
                conn = DatabaseConnection.getConnection();
                ps = conn.prepareStatement(sql);
                ps.setInt(1, locationId);
                ps.executeUpdate();
                loadLocations();
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
                if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
            }
        }
    }

}