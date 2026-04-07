package com.cts.javasimsfx;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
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

    // ── Shared navigation methods (called from FXML onAction bindings) ──

    // Clears the user session and navigates back to the login screen
    @FXML
    protected void handleLogout() throws IOException {
        SessionManager.clearSession();
        navigateTo("/com/cts/javasimsfx/login-view.fxml", "SIMS - Login");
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
