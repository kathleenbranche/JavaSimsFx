package com.cts.javasimsfx;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.ResourceBundle;

/**
 * Controller for the add/edit item dialog. Supports both creating
 * new inventory items and editing existing ones, with form validation,
 * combo box population from the database, and save/cancel actions.
 *
 * @author Kathleen Branche, Nathania
 * @version 1.0
 */
public class AddEditItemController implements Initializable {

    @FXML
    private Label titleLabel;

    @FXML
    private Button closeBtn;

    @FXML
    private TextField itemNameField;

    @FXML
    private ComboBox<String> locationCombo;

    @FXML
    private ComboBox<String> categoryCombo;

    @FXML
    private ComboBox<String> supplierCombo;

    @FXML
    private TextField quantityField;

    @FXML
    private TextField barcodeField;

    @FXML
    private ComboBox<String> conditionCombo;

    @FXML
    private TextField thresholdField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private Button saveBtn;

    @FXML
    private Button cancelBtn;

    private Item currentItem = null;
    private ItemDAO itemDAO = new ItemDAO();
    private boolean editMode = false;

    // Loads combo box options for categories, locations, and conditions
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // 1-2. Categories
        categoryCombo.setItems(FXCollections.observableArrayList(itemDAO.getAllCategories()));

        // 3. Conditions
        conditionCombo.setItems(FXCollections.observableArrayList(
                "NEW", "GOOD", "FAIR", "IN USE", "LOW STOCK", "OUT OF STOCK", "DAMAGED"));
        conditionCombo.setValue("NEW");

        // 4. Locations
        locationCombo.setItems(FXCollections.observableArrayList(loadLocations()));

        // 5. Suppliers
        supplierCombo.setItems(FXCollections.observableArrayList(loadSuppliers()));
    }

    // Pre-populates the form with existing item data for editing
    public void setItem(Item item) {
        this.currentItem = item;
        if (item == null) {
            editMode = false;
            titleLabel.setText("Add New Item");
            saveBtn.setText("Add Item");
        } else {
            editMode = true;
            titleLabel.setText("Edit Item: " + item.getItemName());
            saveBtn.setText("Save Changes");
            itemNameField.setText(item.getItemName());
            categoryCombo.setValue(item.getCategoryName());
            locationCombo.setValue(item.getLocationName());
            supplierCombo.setValue(item.getSupplierName());
            quantityField.setText(String.valueOf(item.getQuantity()));
            thresholdField.setText(String.valueOf(item.getLowStockThreshold()));
            conditionCombo.setValue(item.getItemCondition());
            barcodeField.setText(item.getBarcode() != null ? item.getBarcode() : "");
            descriptionArea.setText(item.getDescription() != null ? item.getDescription() : "");
        }
    }

    // Validates input fields and saves the item to the database
    @FXML
    private void handleSave() {
        // 1. Validate required fields
        String itemName = itemNameField.getText().trim();
        String category = categoryCombo.getValue();
        String location = locationCombo.getValue();
        String condition = conditionCombo.getValue();

        if (itemName.isEmpty() || category == null || location == null || condition == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Validation Error");
            alert.setHeaderText(null);
            alert.setContentText("Please fill all required fields marked with *");
            alert.showAndWait();
            return;
        }

        // 2. Parse quantity and threshold
        int qty = 0;
        int threshold = 5;
        try {
            qty = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            qty = 0;
        }
        try {
            threshold = Integer.parseInt(thresholdField.getText().trim());
        } catch (NumberFormatException e) {
            threshold = 5;
        }

        // 3. Build Item object
        Item item = new Item();
        item.setItemName(itemName);
        item.setDescription(descriptionArea.getText());
        item.setQuantity(qty);
        item.setLowStockThreshold(threshold);
        item.setItemCondition(condition);
        item.setBarcode(barcodeField.getText().trim());
        item.setCategoryId(lookupCategoryId(category));
        item.setLocationId(lookupLocationId(location));

        String supplier = supplierCombo.getValue();
        if (supplier != null && !supplier.isEmpty()) {
            item.setSupplierId(lookupSupplierId(supplier));
        }

        // 3/4. Save or update
        boolean success;
        if (editMode) {
            item.setItemId(currentItem.getItemId());
            success = itemDAO.updateItem(item);
        } else {
            if (SessionManager.getCurrentUser() != null) {
                item.setAddedBy(SessionManager.getCurrentUser().getUserId());
            }
            success = itemDAO.addItem(item);
        }

        if (success) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText(null);
            alert.setContentText(editMode ? "Item updated successfully." : "Item added successfully.");
            alert.showAndWait();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Failed to save item. Please try again.");
            alert.showAndWait();
            return;
        }

        // 5. Close dialog
        Stage stage = (Stage) saveBtn.getScene().getWindow();
        stage.close();
    }

    // Closes the add/edit item dialog
    @FXML
    private void handleClose() {
        Stage stage = (Stage) closeBtn.getScene().getWindow();
        stage.close();
    }

    // Fetches location names from the database for the dropdown
    private ArrayList<String> loadLocations() {
        ArrayList<String> locations = new ArrayList<>();
        String sql = "SELECT location_name FROM locations ORDER BY location_name ASC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                locations.add(rs.getString("location_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return locations;
    }

    // Fetches supplier names from the database for the dropdown
    private ArrayList<String> loadSuppliers() {
        ArrayList<String> suppliers = new ArrayList<>();
        String sql = "SELECT supplier_name FROM suppliers ORDER BY supplier_name ASC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                suppliers.add(rs.getString("supplier_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return suppliers;
    }

    // Looks up a category ID by name from the database
    private int lookupCategoryId(String categoryName) {
        String sql = "SELECT category_id FROM categories WHERE category_name = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, categoryName);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("category_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return 0;
    }

    // Looks up a location ID by name from the database
    private int lookupLocationId(String locationName) {
        String sql = "SELECT location_id FROM locations WHERE location_name = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, locationName);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("location_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return 0;
    }

    // Looks up a supplier ID by name from the database
    private int lookupSupplierId(String supplierName) {
        String sql = "SELECT supplier_id FROM suppliers WHERE supplier_name = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, supplierName);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("supplier_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return 0;
    }
}
