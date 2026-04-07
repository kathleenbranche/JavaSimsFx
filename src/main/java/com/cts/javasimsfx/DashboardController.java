package com.cts.javasimsfx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

/**
 * Controller for the main dashboard screen. Displays summary statistics
 * (total items, low stock count, supplier count, pending orders),
 * low stock alerts, and recent purchase orders.
 *
 * @author Kathleen Branche, Nathania
 * @version 1.0
 */
public class DashboardController extends BaseController implements Initializable {

    // Returns the logout button node for stage resolution
    @Override
    protected Node getStageNode() {
        return logoutBtn;
    }

    // Returns the page title for polymorphic identification
    @Override
    protected String getPageTitle() {
        return "Dashboard";
    }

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
    private TableView<DashboardRow> recentOrdersTable;

    @FXML
    private TableColumn<DashboardRow, String> colOrderId;

    @FXML
    private TableColumn<DashboardRow, String> colSupplier;

    @FXML
    private TableColumn<DashboardRow, String> colDate;

    @FXML
    private TableColumn<DashboardRow, String> colStatus;

    @FXML
    private Button logoutBtn;

    @FXML
    private Button navInventory;

    @FXML
    private Button navSuppliers;

    @FXML
    private Button navPurchaseOrders;

    @FXML
    private HBox quickActionsRow;

    // Initializes the dashboard and loads all summary data
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        printPageInfo();
        loadDashboardData();
        applyRoleRestrictions();
    }

    // Hides navigation options for Guest role users
    private void applyRoleRestrictions() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null && "Guest".equals(currentUser.getRole())) {
            navInventory.setVisible(false);
            navInventory.setManaged(false);
            navSuppliers.setVisible(false);
            navSuppliers.setManaged(false);
            navPurchaseOrders.setVisible(false);
            navPurchaseOrders.setManaged(false);
            quickActionsRow.setVisible(false);
            quickActionsRow.setManaged(false);
        }
    }

    // Queries the database to populate all dashboard widgets
    private void loadDashboardData() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();

            // Total Items
            ps = conn.prepareStatement("SELECT COUNT(*) FROM items");
            rs = ps.executeQuery();
            if (rs.next()) {
                totalItemsLabel.setText(String.valueOf(rs.getInt(1)));
            }
            rs.close();
            ps.close();

            // Low Stock Items
            ps = conn.prepareStatement("SELECT COUNT(*) FROM items WHERE quantity < low_stock_threshold");
            rs = ps.executeQuery();
            if (rs.next()) {
                lowStockLabel.setText(String.valueOf(rs.getInt(1)));
            }
            rs.close();
            ps.close();

            // Total Suppliers
            ps = conn.prepareStatement("SELECT COUNT(*) FROM suppliers");
            rs = ps.executeQuery();
            if (rs.next()) {
                totalSuppliersLabel.setText(String.valueOf(rs.getInt(1)));
            }
            rs.close();
            ps.close();

            // Pending Orders
            ps = conn.prepareStatement("SELECT COUNT(*) FROM purchase_orders WHERE status = 'Pending'");
            rs = ps.executeQuery();
            if (rs.next()) {
                pendingOrdersLabel.setText(String.valueOf(rs.getInt(1)));
            }
            rs.close();
            ps.close();

            // Low Stock Alerts list
            ps = conn.prepareStatement("SELECT item_name, item_id, quantity, low_stock_threshold FROM items " +
                    "WHERE quantity < low_stock_threshold ORDER BY quantity ASC LIMIT 5");
            rs = ps.executeQuery();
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
            rs.close();
            ps.close();

            // Recent Purchase Orders
            colOrderId.setCellValueFactory(new PropertyValueFactory<>("orderId"));
            colSupplier.setCellValueFactory(new PropertyValueFactory<>("supplier"));
            colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
            colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

            ObservableList<DashboardRow> orderData = FXCollections.observableArrayList();

            ps = conn.prepareStatement("SELECT po.order_id, s.supplier_name, po.order_date, po.status " +
                    "FROM purchase_orders po " +
                    "JOIN suppliers s ON po.supplier_id = s.supplier_id " +
                    "ORDER BY po.order_date DESC LIMIT 5");
            rs = ps.executeQuery();
            while (rs.next()) {
                orderData.add(new DashboardRow("#PO-" + rs.getInt("order_id"), rs.getString("supplier_name"),
                        rs.getString("order_date"), rs.getString("status"), ""));
            }
            rs.close();
            ps.close();

            recentOrdersTable.setItems(orderData);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(javafx.scene.control.Alert.AlertType.ERROR, "Database Error",
                    "Failed to load dashboard data. Please check your database connection.");
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }
    }

}