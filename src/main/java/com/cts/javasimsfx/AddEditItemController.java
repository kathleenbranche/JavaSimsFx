package com.cts.javasimsfx;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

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
    private Spinner<Integer> quantitySpinner;

    @FXML
    private TextField barcodeField;

    @FXML
    private ComboBox<String> conditionCombo;

    @FXML
    private Spinner<Integer> thresholdSpinner;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private Button saveBtn;

    @FXML
    private Button cancelBtn;

    private Item currentItem = null;
    private ItemDAO itemDAO = new ItemDAO();
    private boolean editMode = false;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // 1. Quantity spinner
        quantitySpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 99999, 0));

        // 2. Threshold spinner
        thresholdSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 9999, 5));

        // 3. Categories
        categoryCombo.setItems(FXCollections.observableArrayList(itemDAO.getAllCategories()));

        // 4. Conditions
        conditionCombo.setItems(FXCollections.observableArrayList(
                "NEW", "GOOD", "FAIR", "IN USE", "LOW STOCK", "OUT OF STOCK", "DAMAGED"));
        conditionCombo.setValue("NEW");

        // 5. Locations
        locationCombo.setItems(FXCollections.observableArrayList(loadLocations()));

        // 6. Suppliers
        supplierCombo.setItems(FXCollections.observableArrayList(loadSuppliers()));

        // 7. Disable save until item name is filled
        saveBtn.disableProperty().bind(
                itemNameField.textProperty().isEmpty()
        );
    }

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
            quantitySpinner.getValueFactory().setValue(item.getQuantity());
            thresholdSpinner.getValueFactory().setValue(item.getLowStockThreshold());
            conditionCombo.setValue(item.getItemCondition());
            barcodeField.setText(item.getBarcode() != null ? item.getBarcode() : "");
            descriptionArea.setText(item.getDescription() != null ? item.getDescription() : "");
        }
    }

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

        // 2. Build Item object
        Item item = new Item();
        item.setItemName(itemName);
        item.setDescription(descriptionArea.getText());
        item.setQuantity(quantitySpinner.getValue());
        item.setLowStockThreshold(thresholdSpinner.getValue());
        item.setItemCondition(condition);
        item.setBarcode(barcodeField.getText().trim());
        item.setCategoryId(lookupCategoryId(category));
        item.setLocationId(lookupLocationId(location));

        String supplier = supplierCombo.getValue();
        if (supplier != null && !supplier.isEmpty()) {
            item.setSupplierId(lookupSupplierId(supplier));
        }

        // 3/4. Save or update
        if (editMode) {
            item.setItemId(currentItem.getItemId());
            if (itemDAO.updateItem(item)) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText("Item updated successfully.");
                alert.showAndWait();
            }
        } else {
            if (SessionManager.getCurrentUser() != null) {
                item.setAddedBy(SessionManager.getCurrentUser().getUserId());
            }
            if (itemDAO.addItem(item)) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText("Item added successfully.");
                alert.showAndWait();
            }
        }

        // 5. Close dialog
        Stage stage = (Stage) saveBtn.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) closeBtn.getScene().getWindow();
        stage.close();
    }

    private List<String> loadLocations() {
        List<String> locations = new ArrayList<>();
        String sql = "SELECT location_name FROM locations ORDER BY location_name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                locations.add(rs.getString("location_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return locations;
    }

    private List<String> loadSuppliers() {
        List<String> suppliers = new ArrayList<>();
        String sql = "SELECT supplier_name FROM suppliers ORDER BY supplier_name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                suppliers.add(rs.getString("supplier_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return suppliers;
    }

    private int lookupCategoryId(String categoryName) {
        String sql = "SELECT category_id FROM categories WHERE category_name = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, categoryName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("category_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private int lookupLocationId(String locationName) {
        String sql = "SELECT location_id FROM locations WHERE location_name = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, locationName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("location_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private int lookupSupplierId(String supplierName) {
        String sql = "SELECT supplier_id FROM suppliers WHERE supplier_name = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, supplierName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("supplier_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
}
