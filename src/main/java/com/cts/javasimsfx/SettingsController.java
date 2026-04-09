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
import java.util.ArrayList;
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

    private User currentUser;
    private boolean editMode = false;
    private UserDAO userDAO = new UserDAO();
    private ItemDAO itemDAO = new ItemDAO();

    // Loads user profile, categories, locations, and role settings
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        printPageInfo();
        updateRoleBadge();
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

    // Hides navigation and system preferences for Guest users
    @Override
    protected void applyRoleRestrictions() {
        super.applyRoleRestrictions();
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null && "Guest".equals(currentUser.getRole())) {
            systemPreferencesSection.setVisible(false);
            systemPreferencesSection.setManaged(false);
        }
    }

    // Fetches categories from the database and displays as chips
    private void loadCategories() {
        categoriesFlowPane.getChildren().clear();
        ArrayList<String[]> categories = itemDAO.getAllCategoryPairs();
        for (String[] cat : categories) {
            int catId = Integer.parseInt(cat[0]);
            String catName = cat[1];
            categoriesFlowPane.getChildren().add(createChip(catName, "category", catId, catName));
        }
    }

    // Fetches locations from the database and displays as chips
    private void loadLocations() {
        locationsFlowPane.getChildren().clear();
        ArrayList<String[]> locations = itemDAO.getAllLocationPairs();
        for (String[] loc : locations) {
            int locId = Integer.parseInt(loc[0]);
            String locName = loc[1];
            locationsFlowPane.getChildren().add(createChip(locName, "location", locId, locName));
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

        if (!isValidEmail(newEmail)) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please enter a valid email address.");
            return;
        }

        if (userDAO.updateProfile(currentUser.getUserId(), newName, newEmail)) {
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
        if (!userDAO.verifyPassword(currentUser.getUserId(), current)) {
            showAlert(Alert.AlertType.ERROR, "Error", "Current password is incorrect.");
            return;
        }

        // Update password
        if (userDAO.updatePassword(currentUser.getUserId(), newPass)) {
            showAlert(Alert.AlertType.INFORMATION, "Success", "Password updated successfully.");
            currentPasswordField.clear();
            newPasswordField.clear();
            confirmNewPasswordField.clear();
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
            if (itemDAO.addCategory(name)) {
                loadCategories();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Category added successfully.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add category.");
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
            itemDAO.deleteCategory(categoryId);
            loadCategories();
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
            if (itemDAO.addLocation(name)) {
                loadLocations();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Location added successfully.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add location.");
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
            itemDAO.deleteLocation(locationId);
            loadLocations();
        }
    }

}