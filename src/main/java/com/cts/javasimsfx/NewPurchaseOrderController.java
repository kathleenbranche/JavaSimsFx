package com.cts.javasimsfx;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class NewPurchaseOrderController implements Initializable {

    @FXML
    private ComboBox<String> supplierCombo;

    @FXML
    private DatePicker orderDatePicker;

    @FXML
    private Label statusLabel;

    @FXML
    private TextArea notesArea;

    @FXML
    private VBox lineItemsContainer;

    @FXML
    private Label orderTotalLabel;

    @FXML
    private Button addLineItemBtn;

    @FXML
    private Button cancelBtn;

    @FXML
    private Button saveDraftBtn;

    @FXML
    private Button submitOrderBtn;

    @FXML
    private Label headerUserName;

    @FXML
    private Label headerUserRole;

    private List<HBox> lineItemRows = new ArrayList<>();
    private PurchaseOrderDAO orderDAO = new PurchaseOrderDAO();
    private SupplierDAO supplierDAO = new SupplierDAO();
    private ItemDAO itemDAO = new ItemDAO();
    private int editOrderId = -1;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // 1-2. Set user info
        if (SessionManager.getCurrentUser() != null) {
            headerUserName.setText(SessionManager.getCurrentUser().getFullName());
            headerUserRole.setText(SessionManager.getCurrentUser().getRole());
        }

        // 3. Populate supplier combo
        List<Supplier> suppliers = supplierDAO.getAllSuppliers();
        List<String> supplierNames = new ArrayList<>();
        for (Supplier s : suppliers) {
            supplierNames.add(s.getSupplierName());
        }
        supplierCombo.setItems(FXCollections.observableArrayList(supplierNames));

        // 4. Set date to today
        orderDatePicker.setValue(LocalDate.now());

        // 5. Add one empty line item row
        addNewLineItemRow();
    }

    public void setOrderForEdit(PurchaseOrder order) {
        editOrderId = order.getOrderId();
        supplierCombo.setValue(order.getSupplierName());
        statusLabel.setText(order.getStatus() != null ? order.getStatus() : "DRAFT");
        notesArea.setText(order.getNotes() != null ? order.getNotes() : "");

        // Clear default row
        lineItemsContainer.getChildren().clear();
        lineItemRows.clear();

        // Load existing line items
        List<String[]> items = orderDAO.getLineItems(order.getOrderId());
        for (String[] item : items) {
            addNewLineItemRow();
            HBox row = lineItemRows.get(lineItemRows.size() - 1);

            TextField descField = (TextField) row.getChildren().get(1);
            Spinner<?> qtySpinner = (Spinner<?>) row.getChildren().get(3);
            TextField priceField = (TextField) row.getChildren().get(4);

            descField.setText(item[0] != null ? item[0] : "");
            ((SpinnerValueFactory.IntegerSpinnerValueFactory) qtySpinner.getValueFactory())
                    .setValue(Integer.parseInt(item[1]));
            priceField.setText(item[2]);
        }

        recalculateTotal();
    }

    private void addNewLineItemRow() {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 4 0 4 0;");

        // Row number
        Label rowNum = new Label(String.valueOf(lineItemRows.size() + 1));
        rowNum.setPrefWidth(30);
        rowNum.setStyle("-fx-font-size: 13px; -fx-text-fill: #6B7280;");

        // Item description
        TextField descField = new TextField();
        descField.setPromptText("Item description");
        descField.setPrefWidth(220);
        HBox.setHgrow(descField, Priority.ALWAYS);
        descField.setStyle("-fx-background-color: #F5F5F5; -fx-border-color: #E0E0E0; -fx-background-radius: 4; -fx-border-radius: 4; -fx-padding: 8 10 8 10; -fx-font-size: 13px;");

        // Link to existing item
        ComboBox<String> itemLink = new ComboBox<>();
        itemLink.setPromptText("[none]");
        itemLink.setPrefWidth(160);
        itemLink.setStyle("-fx-background-color: #F5F5F5; -fx-border-color: #E0E0E0; -fx-border-radius: 4; -fx-font-size: 13px;");
        List<String> itemNames = new ArrayList<>();
        itemNames.add("[none]");
        for (Item item : itemDAO.getAllItems()) {
            itemNames.add(item.getItemName());
        }
        itemLink.setItems(FXCollections.observableArrayList(itemNames));

        // Qty spinner
        Spinner<Integer> qtySpinner = new Spinner<>();
        qtySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 9999, 1));
        qtySpinner.setPrefWidth(100);
        qtySpinner.setPrefHeight(34);
        qtySpinner.valueProperty().addListener((obs, oldVal, newVal) -> recalculateTotal());

        // Unit price
        TextField priceField = new TextField();
        priceField.setPromptText("0.00");
        priceField.setPrefWidth(100);
        priceField.setStyle("-fx-background-color: #F5F5F5; -fx-border-color: #E0E0E0; -fx-background-radius: 4; -fx-border-radius: 4; -fx-padding: 8 10 8 10; -fx-font-size: 13px;");
        priceField.textProperty().addListener((obs, oldVal, newVal) -> recalculateTotal());

        // Line total
        Label lineTotalLabel = new Label("£0.00");
        lineTotalLabel.setPrefWidth(100);
        lineTotalLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1a1a1a;");

        // Delete button
        Button deleteBtn = new Button("✕");
        deleteBtn.setPrefWidth(30);
        deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-font-size: 14px; -fx-cursor: hand; -fx-border-color: transparent;");
        deleteBtn.setOnAction(e -> {
            lineItemsContainer.getChildren().remove(row);
            lineItemRows.remove(row);
            renumberRows();
            recalculateTotal();
        });

        row.getChildren().addAll(rowNum, descField, itemLink, qtySpinner, priceField, lineTotalLabel, deleteBtn);
        lineItemsContainer.getChildren().add(row);
        lineItemRows.add(row);
    }

    @FXML
    private void handleAddLineItem() {
        addNewLineItemRow();
    }

    private void renumberRows() {
        for (int i = 0; i < lineItemRows.size(); i++) {
            Label rowNum = (Label) lineItemRows.get(i).getChildren().get(0);
            rowNum.setText(String.valueOf(i + 1));
        }
    }

    private void recalculateTotal() {
        double total = 0;
        for (HBox row : lineItemRows) {
            Spinner<?> qtySpinner = (Spinner<?>) row.getChildren().get(3);
            TextField priceField = (TextField) row.getChildren().get(4);
            Label lineTotalLabel = (Label) row.getChildren().get(5);

            int qty = (Integer) qtySpinner.getValue();
            double price = 0;
            try {
                price = Double.parseDouble(priceField.getText());
            } catch (NumberFormatException ignored) {
            }

            double lineTotal = qty * price;
            lineTotalLabel.setText(String.format("%.2f", lineTotal));
            total += lineTotal;
        }
        orderTotalLabel.setText("Order Total: £" + String.format("%.2f", total));
    }

    private void saveOrder(String status) {
        // Validate supplier
        if (supplierCombo.getValue() == null || supplierCombo.getValue().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please select a supplier.");
            return;
        }

        // Validate at least one line item
        if (lineItemRows.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please add at least one line item.");
            return;
        }

        // Validate descriptions not empty
        for (HBox row : lineItemRows) {
            TextField descField = (TextField) row.getChildren().get(1);
            if (descField.getText().trim().isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "All item descriptions are required.");
                return;
            }
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            int supplierId = lookupSupplierId(conn, supplierCombo.getValue());
            int createdBy = SessionManager.getCurrentUser() != null
                    ? SessionManager.getCurrentUser().getUserId() : 0;

            int orderId;

            if (editOrderId > 0) {
                // Update existing order
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE purchase_orders SET supplier_id=?, status=?, notes=? WHERE order_id=?")) {
                    ps.setInt(1, supplierId);
                    ps.setString(2, status);
                    ps.setString(3, notesArea.getText());
                    ps.setInt(4, editOrderId);
                    ps.executeUpdate();
                }

                // Delete existing line items
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM purchase_order_items WHERE order_id=?")) {
                    ps.setInt(1, editOrderId);
                    ps.executeUpdate();
                }

                orderId = editOrderId;
            } else {
                // Insert new order
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO purchase_orders (supplier_id, created_by, status, notes) VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, supplierId);
                    ps.setInt(2, createdBy);
                    ps.setString(3, status);
                    ps.setString(4, notesArea.getText());
                    ps.executeUpdate();

                    ResultSet keys = ps.getGeneratedKeys();
                    if (keys.next()) {
                        orderId = keys.getInt(1);
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Error", "Failed to create order.");
                        return;
                    }
                }
            }

            // Insert line items
            for (HBox row : lineItemRows) {
                TextField descField = (TextField) row.getChildren().get(1);
                ComboBox<?> itemLink = (ComboBox<?>) row.getChildren().get(2);
                Spinner<?> qtySpinner = (Spinner<?>) row.getChildren().get(3);
                TextField priceField = (TextField) row.getChildren().get(4);

                String desc = descField.getText().trim();
                int qty = (Integer) qtySpinner.getValue();
                double price = 0;
                try {
                    price = Double.parseDouble(priceField.getText());
                } catch (NumberFormatException ignored) {
                }

                // Look up item_id if linked
                String linkedItem = itemLink.getValue() != null ? itemLink.getValue().toString() : null;
                Integer itemId = null;
                if (linkedItem != null && !"[none]".equals(linkedItem) && !linkedItem.isEmpty()) {
                    itemId = lookupItemId(conn, linkedItem);
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO purchase_order_items (order_id, item_id, item_description, quantity_ordered, unit_price) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setInt(1, orderId);
                    if (itemId != null) {
                        ps.setInt(2, itemId);
                    } else {
                        ps.setNull(2, java.sql.Types.INTEGER);
                    }
                    ps.setString(3, desc);
                    ps.setInt(4, qty);
                    ps.setDouble(5, price);
                    ps.executeUpdate();
                }
            }

            showAlert(Alert.AlertType.INFORMATION, "Success",
                    editOrderId > 0 ? "Order updated successfully." : "Order created successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to save order.");
        }
    }

    private int lookupSupplierId(Connection conn, String supplierName) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT supplier_id FROM suppliers WHERE supplier_name = ?")) {
            ps.setString(1, supplierName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    private Integer lookupItemId(Connection conn, String itemName) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT item_id FROM items WHERE item_name = ?")) {
            ps.setString(1, itemName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return null;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleSaveDraft() throws IOException {
        saveOrder("Draft");
        navigateTo("/com/cts/javasimsfx/purchase-orders-view.fxml", "SIMS - Purchase Orders");
    }

    @FXML
    private void handleSubmitOrder() throws IOException {
        saveOrder("Pending");
        navigateTo("/com/cts/javasimsfx/purchase-orders-view.fxml", "SIMS - Purchase Orders");
    }

    @FXML
    private void handleCancel() throws IOException {
        navigateTo("/com/cts/javasimsfx/purchase-orders-view.fxml", "SIMS - Purchase Orders");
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

    @FXML
    private void goToSettings() throws IOException {
        navigateTo("/com/cts/javasimsfx/settings-view.fxml", "SIMS - Settings");
    }

    private void navigateTo(String fxmlPath, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root = loader.load();
        Stage stage = (Stage) submitOrderBtn.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle(title);
    }
}
