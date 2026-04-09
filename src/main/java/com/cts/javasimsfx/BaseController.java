package com.cts.javasimsfx;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Abstract base class for all main-view controllers.
 * Provides shared navigation, logout, and alert methods.
 * Subclasses must implement getStageNode() and getPageTitle()
 * to support polymorphic Stage resolution and page identification.
 *
 * @author Kathleen Branche, Nathania
 * @version 1.0
 */
public abstract class BaseController {

    @FXML
    protected Label roleBadgeLabel;

    @FXML
    protected Button navInventory;

    @FXML
    protected Button navSuppliers;

    @FXML
    protected Button navPurchaseOrders;

    /**
     * Returns a Node from the current scene that can be used
     * to look up the Stage. Each subclass provides a different
     * @FXML control — this is polymorphism in action.
     */
    protected abstract Node getStageNode();

    /**
     * Returns the display title for this page.
     * Each subclass overrides this to return its own title,
     * demonstrating polymorphism — same method, different result.
     */
    protected abstract String getPageTitle();

    /**
     * Prints which page is currently active.
     * Uses getPageTitle() polymorphically — the actual title
     * depends on which subclass is running.
     */
    protected void printPageInfo() {
        User user = SessionManager.getCurrentUser();
        String userName = user != null ? user.getFullName() : "Guest";
        System.out.println("[SIMS] " + userName + " viewing: " + getPageTitle());
    }

    /**
     * Navigates to a different FXML view by loading it and
     * replacing the current scene on the stage.
     */
    protected void navigateTo(String fxmlPath, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root = loader.load();
        Stage stage = (Stage) getStageNode().getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle(title);
    }

    /**
     * Shows a standard alert dialog with the given type, title, and message.
     */
    protected void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Updates the role badge label in the top bar to display the
     * current user's role (Admin, Employee, or Guest).
     * Applies colour-coded styling based on the role.
     */
    protected void updateRoleBadge() {
        if (roleBadgeLabel == null) return;
        User currentUser = SessionManager.getCurrentUser();
        String role = (currentUser != null) ? currentUser.getRole() : "Guest";
        roleBadgeLabel.setText(role);

        String baseStyle = "-fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 4 12 4 12; -fx-background-radius: 12;";
        switch (role) {
            case "Admin":
                roleBadgeLabel.setStyle(baseStyle + " -fx-background-color: #DBEAFE; -fx-text-fill: #1565C0;");
                break;
            case "Employee":
                roleBadgeLabel.setStyle(baseStyle + " -fx-background-color: #D1FAE5; -fx-text-fill: #065F46;");
                break;
            default:
                roleBadgeLabel.setStyle(baseStyle + " -fx-background-color: #FEF3C7; -fx-text-fill: #92400E;");
                break;
        }
    }

    /**
     * Hides navigation buttons for Guest users.
     * Subclasses can override to hide additional elements,
     * calling super.applyRoleRestrictions() first.
     */
    protected void applyRoleRestrictions() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null && "Guest".equals(currentUser.getRole())) {
            if (navInventory != null) {
                navInventory.setVisible(false);
                navInventory.setManaged(false);
            }
            if (navSuppliers != null) {
                navSuppliers.setVisible(false);
                navSuppliers.setManaged(false);
            }
            if (navPurchaseOrders != null) {
                navPurchaseOrders.setVisible(false);
                navPurchaseOrders.setManaged(false);
            }
        }
    }

    /**
     * Validates an email address by checking it contains '@' and '.'
     * in the correct positions. Static so it can be reused from any controller.
     */
    protected static boolean isValidEmail(String email) {
        return email != null && !email.isEmpty()
                && email.contains("@") && email.contains(".")
                && email.indexOf("@") >= 1
                && email.lastIndexOf(".") > email.indexOf("@") + 1;
    }

    // ── Shared navigation methods (called from FXML onAction bindings) ──

    // Confirms logout, clears the session, and navigates to login
    @FXML
    protected void handleLogout() throws IOException {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Logout");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to logout?");
        alert.showAndWait();

        if (alert.getResult() == ButtonType.OK) {
            SessionManager.clearSession();
            navigateTo("/com/cts/javasimsfx/login-view.fxml", "SIMS - Login");
        }
    }

    // Navigates to the dashboard screen
    @FXML
    protected void goToDashboard() throws IOException {
        navigateTo("/com/cts/javasimsfx/dashboard-view.fxml", "SIMS - Dashboard");
    }

    // Navigates to the inventory management screen
    @FXML
    protected void goToInventory() throws IOException {
        navigateTo("/com/cts/javasimsfx/inventory-view.fxml", "SIMS - Inventory");
    }

    // Navigates to the suppliers management screen
    @FXML
    protected void goToSuppliers() throws IOException {
        navigateTo("/com/cts/javasimsfx/suppliers-view.fxml", "SIMS - Suppliers");
    }

    // Navigates to the purchase orders screen
    @FXML
    protected void goToPurchaseOrders() throws IOException {
        navigateTo("/com/cts/javasimsfx/purchase-orders-view.fxml", "SIMS - Purchase Orders");
    }

    // Navigates to the reports screen
    @FXML
    protected void goToReports() throws IOException {
        navigateTo("/com/cts/javasimsfx/reports-view.fxml", "SIMS - Reports");
    }

    // Navigates to the settings screen
    @FXML
    protected void goToSettings() throws IOException {
        navigateTo("/com/cts/javasimsfx/settings-view.fxml", "SIMS - Settings");
    }
}
