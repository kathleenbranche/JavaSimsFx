package com.cts.javasimsfx;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class DashboardController implements Initializable {

    @FXML private Button btnLogout;
    @FXML private Button btnMaximize;
    @FXML private Button btnSideDashboard;
    @FXML private Label lblTotalItems;
    @FXML private Label lblLowStockCount;
    @FXML private Label lblTotalCategories;
    @FXML private Label lblStatus;
    @FXML private VBox vboxLowStockRows;
    @FXML private VBox vboxRecentlyAddedRows;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        if (InventoryController.masterData.isEmpty()) {
            InventoryController.loadFromDatabase();
        }
        if (CategoriesController.categories.isEmpty()) {
            CategoriesController.loadFromDatabase();
        }

        long totalItems = InventoryController.masterData.size();
        long lowStock = InventoryController.masterData.stream()
            .filter(i -> i.getCondition().equals("LOW STOCK") || i.getCondition().equals("OUT OF STOCK"))
            .count();
        long totalCategories = CategoriesController.categories.size();

        lblTotalItems.setText(String.valueOf(totalItems));
        lblLowStockCount.setText(String.valueOf(lowStock));
        lblTotalCategories.setText(String.valueOf(totalCategories));

        buildLowStockRows();
        buildRecentlyAddedRows();
    }

    private void buildLowStockRows() {
        List<InventoryItem> alertItems = InventoryController.masterData.stream()
            .filter(i -> i.getCondition().equals("LOW STOCK") || i.getCondition().equals("OUT OF STOCK"))
            .limit(3)
            .collect(Collectors.toList());

        vboxLowStockRows.getChildren().clear();

        for (int idx = 0; idx < alertItems.size(); idx++) {
            InventoryItem item = alertItems.get(idx);
            boolean isLast = (idx == alertItems.size() - 1);

            Label lblName = new Label(item.getItemName());
            lblName.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1e2a3a;");

            Label lblCat = new Label(item.getCategory());
            lblCat.setStyle("-fx-font-size: 11px; -fx-text-fill: #8a9ab0;");

            VBox info = new VBox(2, lblName, lblCat);
            HBox.setHgrow(info, Priority.ALWAYS);

            String badgeBg = item.getCondition().equals("OUT OF STOCK") ? "#c0392b" : "#ffe5e5";
            String badgeFg = item.getCondition().equals("OUT OF STOCK") ? "white"   : "#e74c3c";
            Label lblQty = new Label("Qty " + item.getQuantity());
            lblQty.setStyle("-fx-background-color: " + badgeBg + "; -fx-text-fill: " + badgeFg +
                "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 4 10 4 10; -fx-background-radius: 4;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox row = new HBox(info, spacer, lblQty);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            String border = isLast ? "transparent" : "#f0f0f0";
            row.setStyle("-fx-padding: 14 0 14 0; -fx-border-color: transparent transparent " + border +
                " transparent; -fx-border-width: 0 0 1 0; -fx-cursor: hand;");

            row.setOnMouseClicked(e -> {
                try { new JavaSimsFxApp().changeScene("inventory-view.fxml", 1220, 850); }
                catch (IOException ex) { ex.printStackTrace(); }
            });

            vboxLowStockRows.getChildren().add(row);
        }

        if (alertItems.isEmpty()) {
            Label none = new Label("No low stock items.");
            none.setStyle("-fx-font-size: 13px; -fx-text-fill: #8a9ab0; -fx-padding: 14 0 14 0;");
            vboxLowStockRows.getChildren().add(none);
        }
    }

    @FXML
    private void navDashboard(ActionEvent event) {
        System.out.println("Dashboard selected");
    }

    @FXML
    private void navInventory(ActionEvent event) throws IOException {
        JavaSimsFxApp app = new JavaSimsFxApp();
        app.changeScene("inventory-view.fxml", 1220, 850);
    }

    @FXML
    private void navCategories(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("categories-view.fxml", 1220, 850);
    }

    @FXML
    private void navLocations(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("locations-view.fxml", 1220, 850);
    }

    @FXML
    private void navReports(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("reports-view.fxml", 1220, 850);
    }

    @FXML
    private void navSuppliers(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("suppliers-view.fxml", 1220, 850);
    }

    @FXML
    private void navSettings(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("settings-view.fxml", 1220, 850);
    }

    private void buildRecentlyAddedRows() {
        int total = InventoryController.masterData.size();
        List<InventoryItem> recent = InventoryController.masterData.subList(
            Math.max(0, total - 3), total);

        vboxRecentlyAddedRows.getChildren().clear();

        for (int idx = 0; idx < recent.size(); idx++) {
            InventoryItem item = recent.get(idx);
            boolean isLast = (idx == recent.size() - 1);

            Label lblName = new Label(item.getItemName());
            lblName.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1e2a3a;");

            Label lblCat = new Label(item.getCategory());
            lblCat.setStyle("-fx-font-size: 11px; -fx-text-fill: #8a9ab0;");

            VBox info = new VBox(2, lblName, lblCat);
            HBox.setHgrow(info, Priority.ALWAYS);

            Label lblLoc = new Label(item.getLocation());
            lblLoc.setStyle("-fx-font-size: 12px; -fx-text-fill: #8a9ab0;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox row = new HBox(info, spacer, lblLoc);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            String border = isLast ? "transparent" : "#f0f0f0";
            row.setStyle("-fx-padding: 14 0 14 0; -fx-border-color: transparent transparent " + border +
                " transparent; -fx-border-width: 0 0 1 0; -fx-cursor: hand;");

            row.setOnMouseClicked(e -> {
                try { new JavaSimsFxApp().changeScene("inventory-view.fxml", 1220, 850); }
                catch (IOException ex) { ex.printStackTrace(); }
            });

            vboxRecentlyAddedRows.getChildren().add(row);
        }

        if (recent.isEmpty()) {
            Label none = new Label("No items in inventory.");
            none.setStyle("-fx-font-size: 13px; -fx-text-fill: #8a9ab0; -fx-padding: 14 0 14 0;");
            vboxRecentlyAddedRows.getChildren().add(none);
        }
    }

    @FXML
    private void viewAllAlerts(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("reports-view.fxml", 1220, 850);
    }

    @FXML
    private void viewAuditLog(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("inventory-view.fxml", 1220, 850);
    }

    @FXML
    private void generateReport(ActionEvent event) {
        System.out.println("Generate PDF Report selected");
    }

    @FXML
    private void goToInventory(MouseEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("inventory-view.fxml", 1220, 850);
    }

    @FXML
    private void goToLowStock(MouseEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("reports-view.fxml", 1220, 850);
    }

    @FXML
    private void goToCategories(MouseEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("categories-view.fxml", 1220, 850);
    }

    @FXML
    private void toggleMaximize(ActionEvent event) {
        Stage stage = (Stage) btnMaximize.getScene().getWindow();
        stage.setMaximized(!stage.isMaximized());
    }

    @FXML
    private void logout(ActionEvent event) throws IOException {
        JavaSimsFxApp app = new JavaSimsFxApp();
        app.changeScene("login-view.fxml", 1100, 750);
    }
}
