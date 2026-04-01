package com.cts.javasimsfx;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML
    private Label totalItemsLabel;

    @FXML
    private Label lowStockLabel;

    @FXML
    private Label totalSuppliersLabel;

    @FXML
    private Label pendingOrdersLabel;

    @FXML
    private VBox lowStockContainer;

    @FXML
    private TableView<ObservableList<String>> recentOrdersTable;

    @FXML
    private TableColumn<ObservableList<String>, String> colOrderId;

    @FXML
    private TableColumn<ObservableList<String>, String> colSupplier;

    @FXML
    private TableColumn<ObservableList<String>, String> colDate;

    @FXML
    private TableColumn<ObservableList<String>, String> colStatus;

    @FXML
    private Button logoutBtn;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loadDashboardData();
    }

    private void loadDashboardData() {
        try (Connection conn = DatabaseConnection.getConnection()) {

            // Total Items
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM items");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalItemsLabel.setText(String.valueOf(rs.getInt(1)));
                }
            }

            // Low Stock Items
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM items WHERE quantity < low_stock_threshold");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lowStockLabel.setText(String.valueOf(rs.getInt(1)));
                }
            }

            // Total Suppliers
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM suppliers");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalSuppliersLabel.setText(String.valueOf(rs.getInt(1)));
                }
            }

            // Pending Orders
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM purchase_orders WHERE status = 'Pending'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    pendingOrdersLabel.setText(String.valueOf(rs.getInt(1)));
                }
            }

            // Low Stock Alerts list
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT item_name, item_id, quantity, low_stock_threshold FROM items " +
                    "WHERE quantity < low_stock_threshold ORDER BY quantity ASC LIMIT 5");
                 ResultSet rs = ps.executeQuery()) {

                lowStockContainer.getChildren().clear();
                while (rs.next()) {
                    String itemName = rs.getString("item_name");
                    int itemId = rs.getInt("item_id");
                    int quantity = rs.getInt("quantity");
                    int threshold = rs.getInt("low_stock_threshold");

                    HBox row = new HBox();
                    row.setAlignment(Pos.CENTER_LEFT);
                    row.setSpacing(12);
                    row.setPadding(new Insets(8, 0, 8, 0));
                    row.setStyle("-fx-border-color: #F3F4F6; -fx-border-width: 0 0 1 0;");

                    VBox nameBox = new VBox(2);
                    Label nameLabel = new Label(itemName);
                    nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1a1a1a;");
                    Label idLabel = new Label("ID: " + itemId);
                    idLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #9CA3AF;");
                    nameBox.getChildren().addAll(nameLabel, idLabel);

                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);

                    Label qtyLabel = new Label(quantity + " / " + threshold);
                    qtyLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #DC2626;");

                    Label badge = new Label("LOW STOCK");
                    badge.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #D97706; " +
                            "-fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4 8 4 8; " +
                            "-fx-background-radius: 4;");

                    row.getChildren().addAll(nameBox, spacer, qtyLabel, badge);
                    lowStockContainer.getChildren().add(row);
                }
            }

            // Recent Purchase Orders
            colOrderId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().get(0)));
            colSupplier.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().get(1)));
            colDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().get(2)));
            colStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().get(3)));

            ObservableList<ObservableList<String>> orderData = FXCollections.observableArrayList();

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT po.order_id, s.supplier_name, po.order_date, po.status " +
                    "FROM purchase_orders po " +
                    "JOIN suppliers s ON po.supplier_id = s.supplier_id " +
                    "ORDER BY po.order_date DESC LIMIT 5");
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    ObservableList<String> row = FXCollections.observableArrayList();
                    row.add("#PO-" + rs.getInt("order_id"));
                    row.add(rs.getString("supplier_name"));
                    row.add(rs.getString("order_date"));
                    row.add(rs.getString("status"));
                    orderData.add(row);
                }
            }

            recentOrdersTable.setItems(orderData);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() throws IOException {
        SessionManager.clearSession();
        navigateTo("/com/cts/javasimsfx/login-view.fxml", "SIMS - Login");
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

    @FXML
    private void goToSettings() throws IOException {
        navigateTo("/com/cts/javasimsfx/settings-view.fxml", "SIMS - Settings");
    }

    private void navigateTo(String fxmlPath, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root = loader.load();
        Stage stage = (Stage) logoutBtn.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle(title);
    }
}
