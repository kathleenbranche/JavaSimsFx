package com.cts.javasimsfx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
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
import java.util.ArrayList;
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
    private HBox quickActionsRow;

    // Initializes the dashboard and loads all summary data
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        printPageInfo();
        updateRoleBadge();
        loadDashboardData();
        applyRoleRestrictions();
    }

    // Hides navigation and quick actions for Guest role users
    @Override
    protected void applyRoleRestrictions() {
        super.applyRoleRestrictions();
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null && "Guest".equals(currentUser.getRole())) {
            quickActionsRow.setVisible(false);
            quickActionsRow.setManaged(false);
        }
    }

    // Loads all dashboard widgets using DAO methods
    private void loadDashboardData() {
        ItemDAO itemDAO = new ItemDAO();
        SupplierDAO supplierDAO = new SupplierDAO();
        PurchaseOrderDAO orderDAO = new PurchaseOrderDAO();

        // Summary statistics
        totalItemsLabel.setText(String.valueOf(itemDAO.getItemCount()));
        lowStockLabel.setText(String.valueOf(itemDAO.getLowStockCount()));
        totalSuppliersLabel.setText(String.valueOf(supplierDAO.getSupplierCount()));
        pendingOrdersLabel.setText(String.valueOf(orderDAO.getPendingOrderCount()));

        // Low stock alerts list
        lowStockContainer.getChildren().clear();
        ArrayList<String[]> alerts = itemDAO.getLowStockAlerts(5);
        for (String[] alert : alerts) {
            String itemName = alert[0];
            int itemId = Integer.parseInt(alert[1]);
            int quantity = Integer.parseInt(alert[2]);
            int threshold = Integer.parseInt(alert[3]);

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

        // Recent purchase orders table
        colOrderId.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        colSupplier.setCellValueFactory(new PropertyValueFactory<>("supplier"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        ArrayList<DashboardRow> recentOrders = orderDAO.getRecentOrders(5);
        recentOrdersTable.setItems(FXCollections.observableArrayList(recentOrders));
    }

}