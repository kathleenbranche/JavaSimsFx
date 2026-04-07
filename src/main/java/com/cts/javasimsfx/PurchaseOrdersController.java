package com.cts.javasimsfx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the purchase orders screen. Displays orders in a
 * filterable TableView with a detail panel for line items, totals,
 * and status workflow actions (approve, receive, cancel, edit).
 *
 * @author Kathleen Branche, Nathania
 * @version 1.0
 */
public class PurchaseOrdersController extends BaseController implements Initializable {

    // Returns the orders table node for stage resolution
    @Override
    protected Node getStageNode() { return ordersTable; }

    // Returns the page title for polymorphic identification
    @Override
    protected String getPageTitle() { return "Purchase Orders"; }

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> statusFilter;

    @FXML
    private Button newOrderBtn;

    @FXML
    private TableView<PurchaseOrder> ordersTable;

    @FXML
    private TableColumn<PurchaseOrder, Integer> colOrderId;

    @FXML
    private TableColumn<PurchaseOrder, String> colSupplier;

    @FXML
    private TableColumn<PurchaseOrder, String> colCreatedBy;

    @FXML
    private TableColumn<PurchaseOrder, String> colOrderDate;

    @FXML
    private TableColumn<PurchaseOrder, Integer> colItemCount;

    @FXML
    private TableColumn<PurchaseOrder, Double> colTotal;

    @FXML
    private Label detailOrderId;

    @FXML
    private Label detailSupplierName;

    @FXML
    private Label detailStatusBadge;

    @FXML
    private Label detailDate;

    @FXML
    private Label detailRequestedBy;

    @FXML
    private Label detailNotes;

    @FXML
    private VBox lineItemsContainer;

    @FXML
    private Label detailSubtotal;

    @FXML
    private Label detailTotal;

    @FXML
    private Button approveOrderBtn;

    @FXML
    private Button markReceivedBtn;

    @FXML
    private Button editOrderBtn;

    @FXML
    private Button cancelOrderBtn;

    @FXML
    private Label sidebarUserName;

    @FXML
    private Label sidebarUserRole;

    @FXML
    private Button navInventory;

    @FXML
    private Button navSuppliers;

    @FXML
    private Button navPurchaseOrders;

    private ObservableList<PurchaseOrder> orderList = FXCollections.observableArrayList();
    private PurchaseOrderDAO orderDAO = new PurchaseOrderDAO();
    private PurchaseOrder selectedOrder = null;

    // Sets up table columns, filters, detail panel, and loads orders
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        printPageInfo();
        applyRoleRestrictions();
        // 1-2. Set sidebar user info
        if (SessionManager.getCurrentUser() != null) {
            sidebarUserName.setText(SessionManager.getCurrentUser().getFullName());
            sidebarUserRole.setText(SessionManager.getCurrentUser().getRole());
        }

        // 3. Populate status filter
        statusFilter.setItems(FXCollections.observableArrayList(
                "All", "Draft", "Pending", "Approved", "Received", "Cancelled"));
        statusFilter.setValue("All");

        // 4. Set up table columns
        colOrderId.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        colSupplier.setCellValueFactory(new PropertyValueFactory<>("supplierName"));
        colCreatedBy.setCellValueFactory(new PropertyValueFactory<>("createdByName"));
        colOrderDate.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
        colItemCount.setCellValueFactory(new PropertyValueFactory<>("itemCount"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        // 5. Order ID cell factory — blue formatted
        colOrderId.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText("PO-" + String.format("%03d", item));
                    setStyle("-fx-text-fill: #1565C0; -fx-font-weight: bold;");
                }
            }
        });

        // Total column formatted
        colTotal.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("$" + String.format("%.2f", item));
                }
            }
        });

        // 6. Selection listener
        ordersTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        showOrderDetail(newVal);
                    }
                });

        // 7. Search listener
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        // 8. Status filter listener
        statusFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        // 9. Disable action buttons initially
        approveOrderBtn.setDisable(true);
        markReceivedBtn.setDisable(true);
        editOrderBtn.setDisable(true);
        cancelOrderBtn.setDisable(true);

        // 10. Load orders
        loadOrders();
    }

    // Configures UI visibility based on user role
    private void applyRoleRestrictions() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null && "Guest".equals(currentUser.getRole())) {
            navInventory.setVisible(false);
            navInventory.setManaged(false);
            navSuppliers.setVisible(false);
            navSuppliers.setManaged(false);
            navPurchaseOrders.setVisible(false);
            navPurchaseOrders.setManaged(false);
        }
    }

    // Fetches all purchase orders from the database
    private void loadOrders() {
        orderList.clear();
        orderList.addAll(orderDAO.getAllOrders());
        ordersTable.setItems(orderList);
    }

    // Filters orders by search text and status
    private void applyFilters() {
        String keyword = searchField.getText() != null ? searchField.getText().trim().toLowerCase() : "";
        String status = statusFilter.getValue();

        ArrayList<PurchaseOrder> filtered = new ArrayList<>();
        for (PurchaseOrder order : orderList) {
            boolean matchesKeyword = true;
            if (!keyword.isEmpty()) {
                String supplierName = order.getSupplierName() != null ? order.getSupplierName().toLowerCase() : "";
                String orderId = String.valueOf(order.getOrderId());
                String poId = "po-" + String.format("%03d", order.getOrderId());
                matchesKeyword = supplierName.contains(keyword) || orderId.contains(keyword) || poId.contains(keyword);
            }
            boolean matchesStatus = status == null || "All".equals(status) || status.equals(order.getStatus());
            if (matchesKeyword && matchesStatus) {
                filtered.add(order);
            }
        }

        ordersTable.setItems(FXCollections.observableArrayList(filtered));
    }

    // Populates the detail panel with the selected order info
    private void showOrderDetail(PurchaseOrder order) {
        selectedOrder = order;

        detailOrderId.setText("PO-" + String.format("%03d", order.getOrderId()));
        detailSupplierName.setText(order.getSupplierName());
        detailDate.setText(order.getOrderDate());
        detailRequestedBy.setText(order.getCreatedByName());
        detailNotes.setText(order.getNotes() != null && !order.getNotes().isEmpty()
                ? "\"" + order.getNotes() + "\""
                : "No notes.");

        // Status badge styling
        String statusText = order.getStatus();
        detailStatusBadge.setText(statusText != null ? statusText.toUpperCase() : "");
        String bgColor;
        String textColor;

        switch (statusText != null ? statusText : "") {
            case "Received":
                bgColor = "#DCFCE7";
                textColor = "#16A34A";
                break;
            case "Pending":
                bgColor = "#DBEAFE";
                textColor = "#1D4ED8";
                break;
            case "Draft":
                bgColor = "#F3F4F6";
                textColor = "#6B7280";
                break;
            case "Approved":
                bgColor = "#EDE9FE";
                textColor = "#7C3AED";
                break;
            case "Cancelled":
                bgColor = "#FEE2E2";
                textColor = "#DC2626";
                break;
            default:
                bgColor = "#F3F4F6";
                textColor = "#6B7280";
                break;
        }

        detailStatusBadge.setStyle("-fx-background-color: " + bgColor + "; " +
                "-fx-text-fill: " + textColor + "; " +
                "-fx-background-radius: 6; -fx-padding: 4 10 4 10; " +
                "-fx-font-size: 12px; -fx-font-weight: bold;");

        // Load line items
        lineItemsContainer.getChildren().clear();
        List<String[]> items = orderDAO.getLineItems(order.getOrderId());
        double subtotal = 0;

        for (String[] item : items) {
            String desc = item[0] != null ? item[0] : "Unknown Item";
            int qty = Integer.parseInt(item[1]);
            double price = Double.parseDouble(item[2]);
            double lineTotal = qty * price;

            HBox row = new HBox();
            row.setAlignment(Pos.CENTER_LEFT);

            VBox descBox = new VBox(2);
            HBox.setHgrow(descBox, Priority.ALWAYS);

            Label descLabel = new Label(desc);
            descLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1a1a1a;");

            Label qtyLabel = new Label("Qty: " + qty + " × $" + String.format("%.2f", price));
            qtyLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B7280;");

            descBox.getChildren().addAll(descLabel, qtyLabel);

            Label totalLabel = new Label("$" + String.format("%.2f", lineTotal));
            totalLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1a1a1a;");

            row.getChildren().addAll(descBox, totalLabel);
            lineItemsContainer.getChildren().add(row);

            subtotal += lineTotal;
        }

        detailSubtotal.setText("$" + String.format("%.2f", subtotal));
        detailTotal.setText("$" + String.format("%.2f", subtotal));

        // Enable/disable action buttons based on status and role
        // Workflow: Pending → Approved (Admin) → Received (Admin or Employee)
        String status = order.getStatus() != null ? order.getStatus() : "";
        String role = SessionManager.getCurrentUser() != null
                ? SessionManager.getCurrentUser().getRole() : "";
        boolean isAdmin = "Admin".equals(role);
        boolean isEmployee = "Employee".equals(role);

        if (isAdmin) {
            approveOrderBtn.setDisable(!"Pending".equals(status));
            markReceivedBtn.setDisable(!"Approved".equals(status));
            editOrderBtn.setDisable(false);
            cancelOrderBtn.setDisable(false);
        } else if (isEmployee) {
            approveOrderBtn.setDisable(true);
            markReceivedBtn.setDisable(!"Approved".equals(status));
            editOrderBtn.setDisable(true);
            cancelOrderBtn.setDisable(true);
        } else {
            approveOrderBtn.setDisable(true);
            markReceivedBtn.setDisable(true);
            editOrderBtn.setDisable(true);
            cancelOrderBtn.setDisable(true);
        }
    }

    // Validates role and updates order status to Approved
    @FXML
    private void handleApproveOrder() {
        if (selectedOrder == null) return;

        if (SessionManager.getCurrentUser() == null
                || !"Admin".equals(SessionManager.getCurrentUser().getRole())) {
            Alert denied = new Alert(Alert.AlertType.ERROR);
            denied.setTitle("Access Denied");
            denied.setHeaderText(null);
            denied.setContentText("Admin access required to approve orders.");
            denied.showAndWait();
            return;
        }

        if (!"Pending".equals(selectedOrder.getStatus())) {
            Alert denied = new Alert(Alert.AlertType.WARNING);
            denied.setTitle("Invalid Action");
            denied.setHeaderText(null);
            denied.setContentText("Only pending orders can be approved.");
            denied.showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Approve Order");
        alert.setHeaderText(null);
        alert.setContentText("Approve order PO-" + String.format("%03d", selectedOrder.getOrderId()) + "?");

        alert.showAndWait();
        if (alert.getResult() == ButtonType.OK) {
            orderDAO.updateStatus(selectedOrder.getOrderId(), "Approved");
            loadOrders();

            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Success");
            info.setHeaderText(null);
            info.setContentText("Order approved successfully.");
            info.showAndWait();
        }
    }

    // Updates order status to Received
    @FXML
    private void handleMarkReceived() {
        if (selectedOrder == null) return;

        if (!"Approved".equals(selectedOrder.getStatus())) {
            Alert denied = new Alert(Alert.AlertType.WARNING);
            denied.setTitle("Invalid Action");
            denied.setHeaderText(null);
            denied.setContentText("Only approved orders can be marked as received.");
            denied.showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Mark as Received");
        alert.setHeaderText(null);
        alert.setContentText("Mark order PO-" + String.format("%03d", selectedOrder.getOrderId()) + " as Received?");

        alert.showAndWait();
        if (alert.getResult() == ButtonType.OK) {
            orderDAO.updateStatus(selectedOrder.getOrderId(), "Received");
            loadOrders();

            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Success");
            info.setHeaderText(null);
            info.setContentText("Order marked as Received.");
            info.showAndWait();
        }
    }

    // Confirms and cancels the selected order (Admin only)
    @FXML
    private void handleCancelOrder() {
        if (selectedOrder == null) return;

        if (SessionManager.getCurrentUser() == null
                || !"Admin".equals(SessionManager.getCurrentUser().getRole())) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Access Denied");
            alert.setHeaderText(null);
            alert.setContentText("Admin access required for cancellations.");
            alert.showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cancel Order");
        alert.setHeaderText(null);
        alert.setContentText("Cancel order PO-" + String.format("%03d", selectedOrder.getOrderId()) + "?");

        alert.showAndWait();
        if (alert.getResult() == ButtonType.OK) {
            orderDAO.updateStatus(selectedOrder.getOrderId(), "Cancelled");
            loadOrders();
            showAlert(Alert.AlertType.INFORMATION, "Order Cancelled",
                    "Order PO-" + String.format("%03d", selectedOrder.getOrderId()) + " has been cancelled.");
        }
    }

    // Opens the edit form for the selected order
    @FXML
    private void handleEditOrder() {
        if (selectedOrder == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass()
                    .getResource("/com/cts/javasimsfx/new-purchase-order-view.fxml"));
            Parent root = loader.load();

            NewPurchaseOrderController controller = loader.getController();
            controller.setOrderForEdit(selectedOrder);

            Stage stage = (Stage) ordersTable.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("SIMS - Edit Purchase Order");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Navigates to the new purchase order screen
    @FXML
    private void handleNewOrder() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass()
                    .getResource("/com/cts/javasimsfx/new-purchase-order-view.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) newOrderBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("SIMS - New Purchase Order");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Handles row selection in the orders table
    @FXML
    private void handleTableClick() {
        PurchaseOrder selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showOrderDetail(selected);
        }
    }

}