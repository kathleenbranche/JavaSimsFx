package com.cts.javasimsfx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.io.IOException;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ResourceBundle;
import java.util.logging.Logger;

public class AddEditItemController implements Initializable {

    private static final Logger logger = Logger.getLogger(AddEditItemController.class.getName());

    /** Set to null before navigating here to add; set to the item to pre-fill for editing. */
    public static InventoryItem itemToEdit = null;

    @FXML private Label         lblPageTitle;
    @FXML private Label         lblPageSubtitle;
    @FXML private TextField     txtItemName;
    @FXML private ComboBox<String> cmbCategory;
    @FXML private Spinner<Integer> spnQuantity;
    @FXML private ComboBox<String> cmbLocation;
    @FXML private ComboBox<String> cmbCondition;
    @FXML private ComboBox<String> cmbSupplier;
    @FXML private TextArea       txtDescription;
    @FXML private Label          lblError;
    @FXML private Button         btnSave;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        populateComboBoxes();

        if (itemToEdit != null) {
            // Edit mode
            lblPageTitle.setText("Edit Item");
            lblPageSubtitle.setText("Update the details for \"" + itemToEdit.getItemName() + "\".");
            btnSave.setText("Update Item");

            txtItemName.setText(itemToEdit.getItemName());
            cmbCategory.setValue(itemToEdit.getCategory());
            spnQuantity.getValueFactory().setValue(itemToEdit.getQuantity());
            cmbLocation.setValue(itemToEdit.getLocation());
            cmbCondition.setValue(itemToEdit.getCondition());
            cmbSupplier.setValue(itemToEdit.getSupplier());
        }
    }

    private void populateComboBoxes() {
        // Categories from database
        if (CategoriesController.categories.isEmpty()) {
            CategoriesController.loadFromDatabase();
        }
        ObservableList<String> categoryOptions = FXCollections.observableArrayList();
        CategoriesController.categories.stream()
            .map(Category::getName)
            .forEach(categoryOptions::add);
        cmbCategory.setItems(categoryOptions);

        // Locations from database
        ObservableList<String> locationOptions = FXCollections.observableArrayList();
        try {
            DatabaseConnection dc = new DatabaseConnection();
            dc.rst = dc.stat.executeQuery("SELECT name FROM tbllocation WHERE active = 1 ORDER BY name");
            while (dc.rst.next()) {
                locationOptions.add(dc.rst.getString("name"));
            }
        } catch (SQLException e) {
            logger.severe("Failed to load locations: " + e.getMessage());
        }
        cmbLocation.setItems(locationOptions);

        cmbCondition.setItems(FXCollections.observableArrayList(
            "NEW", "GOOD", "FAIR", "LOW STOCK", "OUT OF STOCK"
        ));
        cmbCondition.setValue("NEW");

        // Suppliers from database
        if (SuppliersController.suppliers.isEmpty()) {
            SuppliersController.loadFromDatabase();
        }
        ObservableList<String> supplierOptions = FXCollections.observableArrayList();
        SuppliersController.suppliers.stream()
            .map(Supplier::getName)
            .forEach(supplierOptions::add);
        cmbSupplier.setItems(supplierOptions);
    }

    @FXML
    private void saveItem(ActionEvent event) throws IOException {
        lblError.setText("");

        String name      = txtItemName.getText().trim();
        String category  = cmbCategory.getValue();
        Integer quantity = spnQuantity.getValue();
        String location  = cmbLocation.getValue();
        String condition = cmbCondition.getValue();
        String supplier  = cmbSupplier.getValue() != null ? cmbSupplier.getValue() : "";
        // Validation
        if (name.isEmpty()) {
            lblError.setText("Item Name is required.");
            return;
        }
        if (category == null || category.isEmpty()) {
            lblError.setText("Please select a Category.");
            return;
        }
        if (location == null || location.isEmpty()) {
            lblError.setText("Please select a Location.");
            return;
        }
        if (condition == null || condition.isEmpty()) {
            lblError.setText("Please select a Condition.");
            return;
        }

        try {
            DatabaseConnection dc = new DatabaseConnection();

            // Look up foreign key IDs
            int categoryId = 0;
            dc.ps = dc.con.prepareStatement("SELECT categoryid FROM tblcategory WHERE name = ?");
            dc.ps.setString(1, category);
            dc.rst = dc.ps.executeQuery();
            if (dc.rst.next()) categoryId = dc.rst.getInt("categoryid");

            int locationId = 0;
            dc.ps = dc.con.prepareStatement("SELECT locationid FROM tbllocation WHERE name = ?");
            dc.ps.setString(1, location);
            dc.rst = dc.ps.executeQuery();
            if (dc.rst.next()) locationId = dc.rst.getInt("locationid");

            int supplierId = 0;
            if (!supplier.isEmpty()) {
                dc.ps = dc.con.prepareStatement("SELECT supplierid FROM tblsupplier WHERE name = ?");
                dc.ps.setString(1, supplier);
                dc.rst = dc.ps.executeQuery();
                if (dc.rst.next()) supplierId = dc.rst.getInt("supplierid");
            }

            if (itemToEdit != null && itemToEdit.getItemId() > 0) {
                // Update existing item in database
                dc.ps = dc.con.prepareStatement(
                    "UPDATE tblinventory SET itemname=?, categoryid=?, quantity=?, locationid=?, itemcondition=?, supplierid=? WHERE itemid=?");
                dc.ps.setString(1, name);
                dc.ps.setInt(2, categoryId);
                dc.ps.setInt(3, quantity);
                dc.ps.setInt(4, locationId);
                dc.ps.setString(5, condition);
                dc.ps.setInt(6, supplierId);
                dc.ps.setInt(7, itemToEdit.getItemId());
                dc.ps.executeUpdate();

                // Update in-memory item
                itemToEdit.setItemName(name);
                itemToEdit.setCategory(category);
                itemToEdit.setQuantity(quantity);
                itemToEdit.setLocation(location);
                itemToEdit.setCondition(condition);
                itemToEdit.setSupplier(supplier);
            } else {
                // Insert new item into database
                dc.ps = dc.con.prepareStatement(
                    "INSERT INTO tblinventory (itemname, categoryid, quantity, locationid, itemcondition, supplierid) VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
                dc.ps.setString(1, name);
                dc.ps.setInt(2, categoryId);
                dc.ps.setInt(3, quantity);
                dc.ps.setInt(4, locationId);
                dc.ps.setString(5, condition);
                dc.ps.setInt(6, supplierId);
                dc.ps.executeUpdate();

                int newId = 0;
                ResultSet keys = dc.ps.getGeneratedKeys();
                if (keys.next()) newId = keys.getInt(1);

                InventoryController.masterData.add(
                    new InventoryItem(newId, name, category, quantity, location, condition, supplier)
                );
            }
        } catch (SQLException e) {
            logger.severe("Failed to save item: " + e.getMessage());
            lblError.setText("Database error: " + e.getMessage());
            return;
        }

        itemToEdit = null;
        new JavaSimsFxApp().changeScene("inventory-view.fxml", 1220, 850);
    }

    @FXML
    private void cancel(ActionEvent event) throws IOException {
        itemToEdit = null;
        new JavaSimsFxApp().changeScene("inventory-view.fxml", 1220, 850);
    }

    @FXML private void navDashboard(ActionEvent event) throws IOException {
        itemToEdit = null;
        new JavaSimsFxApp().changeScene("dashboard-view.fxml", 1220, 850);
    }

    @FXML private void navInventory(ActionEvent event) throws IOException {
        itemToEdit = null;
        new JavaSimsFxApp().changeScene("inventory-view.fxml", 1220, 850);
    }

    @FXML private void navCategories(ActionEvent event) throws IOException {
        itemToEdit = null;
        new JavaSimsFxApp().changeScene("categories-view.fxml", 1220, 850);
    }

    @FXML private void navLocations(ActionEvent event) throws IOException {
        itemToEdit = null;
        new JavaSimsFxApp().changeScene("locations-view.fxml", 1220, 850);
    }

    @FXML private void navReports(ActionEvent event) throws IOException {
        itemToEdit = null;
        new JavaSimsFxApp().changeScene("reports-view.fxml", 1220, 850);
    }

    @FXML private void navSuppliers(ActionEvent event) throws IOException {
        itemToEdit = null;
        new JavaSimsFxApp().changeScene("suppliers-view.fxml", 1220, 850);
    }

    @FXML private void navSettings(ActionEvent event) throws IOException {
        itemToEdit = null;
        new JavaSimsFxApp().changeScene("settings-view.fxml", 1220, 850);
    }

    @FXML private void logout(ActionEvent event) throws IOException {
        itemToEdit = null;
        new JavaSimsFxApp().changeScene("login-view.fxml", 1100, 750);
    }
}
