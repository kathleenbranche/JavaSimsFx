package com.cts.javasimsfx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

/**
 * Controller for the suppliers management screen. Displays a master-detail
 * view with a searchable supplier list and a detail panel showing
 * contact information and items supplied.
 *
 * @author Kathleen Branche, Nathania
 * @version 1.0
 */
public class SuppliersController extends BaseController implements Initializable {

    // Returns the suppliers table node for stage resolution
    @Override
    protected Node getStageNode() { return suppliersTable; }

    // Returns the page title for polymorphic identification
    @Override
    protected String getPageTitle() { return "Suppliers"; }

    @FXML
    private TextField searchField;

    @FXML
    private Button addSupplierBtn;

    @FXML
    private TableView<Supplier> suppliersTable;

    @FXML
    private TableColumn<Supplier, String> colSupplierName;

    @FXML
    private TableColumn<Supplier, String> colContactName;

    @FXML
    private TableColumn<Supplier, String> colPhone;

    @FXML
    private TableColumn<Supplier, String> colEmail;

    @FXML
    private TableColumn<Supplier, Void> colEdit;

    @FXML
    private Label detailSupplierName;

    @FXML
    private Label detailVendorLabel;

    @FXML
    private Label detailContactName;

    @FXML
    private Label detailPhone;

    @FXML
    private Label detailEmail;

    @FXML
    private Label detailAddress;

    @FXML
    private TableView<SupplierItem> itemsSuppliedTable;

    @FXML
    private TableColumn<SupplierItem, String> colItemName;

    @FXML
    private TableColumn<SupplierItem, String> colItemCategory;

    @FXML
    private TableColumn<SupplierItem, String> colItemQty;

    @FXML
    private Button newPurchaseOrderBtn;

    @FXML
    private Label currentUserLabel;

    @FXML
    private Button navInventory;

    @FXML
    private Button navSuppliers;

    @FXML
    private Button navPurchaseOrders;

    private ObservableList<Supplier> supplierList = FXCollections.observableArrayList();
    private SupplierDAO supplierDAO = new SupplierDAO();
    private Supplier selectedSupplier = null;

    // Sets up table columns, cell factories, search, and loads data
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        printPageInfo();
        applyRoleRestrictions();
        // 1. Set current user label
        if (SessionManager.getCurrentUser() != null) {
            currentUserLabel.setText(SessionManager.getCurrentUser().getFullName());
        }

        // 2. Supplier table columns
        colSupplierName.setCellValueFactory(new PropertyValueFactory<>("supplierName"));
        colContactName.setCellValueFactory(new PropertyValueFactory<>("contactName"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        // 3. Edit column
        colEdit.setCellFactory(column -> new TableCell<>() {
            private final Button editBtn = new Button("✏");

            {
                editBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #1565C0; -fx-font-size: 14px; -fx-cursor: hand;");
                editBtn.setOnAction(event -> {
                    Supplier supplier = getTableView().getItems().get(getIndex());
                    handleEditSupplier(supplier);
                });
            }

            @Override
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : editBtn);
            }
        });

        // 4. Items supplied table columns
        colItemName.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        colItemCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colItemQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        // 5. Selection listener
        suppliersTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        showSupplierDetail(newVal);
                    }
                });

        // 6. Search listener
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applySearch());

        // 7. Load suppliers
        loadSuppliers();
    }

    // Hides supplier features for Guest role users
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

    // Fetches all suppliers from the database and refreshes the table
    private void loadSuppliers() {
        supplierList.clear();
        supplierList.addAll(supplierDAO.getAllSuppliers());
        suppliersTable.setItems(supplierList);
    }

    // Filters the supplier list by search keyword
    private void applySearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadSuppliers();
            return;
        }
        ArrayList<Supplier> results = supplierDAO.searchSuppliers(keyword);
        suppliersTable.setItems(FXCollections.observableArrayList(results));
    }

    // Populates the detail panel with the selected supplier info
    private void showSupplierDetail(Supplier supplier) {
        selectedSupplier = supplier;
        detailSupplierName.setText(supplier.getSupplierName());
        detailContactName.setText(supplier.getContactName() != null ? supplier.getContactName() : "—");
        detailPhone.setText(supplier.getPhone() != null ? supplier.getPhone() : "—");
        detailEmail.setText(supplier.getEmail() != null ? supplier.getEmail() : "—");
        detailAddress.setText(supplier.getAddress() != null ? supplier.getAddress() : "—");

        // Load items supplied
        ArrayList<String[]> items = supplierDAO.getItemsBySupplier(supplier.getSupplierId());
        ObservableList<SupplierItem> data = FXCollections.observableArrayList();
        for (String[] row : items) {
            data.add(new SupplierItem(row[0], row[1], row[2]));
        }
        itemsSuppliedTable.setItems(data);
    }

    // Opens the add supplier dialog
    @FXML
    private void handleAddSupplier() {
        showSupplierDialog(null);
    }

    // Opens the edit dialog for the selected supplier
    private void handleEditSupplier(Supplier supplier) {
        showSupplierDialog(supplier);
    }

    // Creates and shows a modal dialog for adding or editing a supplier
    private void showSupplierDialog(Supplier supplier) {
        boolean isEdit = supplier != null;

        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(isEdit ? "Edit Supplier" : "Add Supplier");

        VBox root = new VBox(12);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: white;");

        Label heading = new Label(isEdit ? "Edit Supplier" : "Add New Supplier");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1a1a1a;");

        TextField nameField = new TextField();
        nameField.setPromptText("Supplier Name *");
        nameField.setStyle("-fx-background-color: #F5F5F5; -fx-background-radius: 6; -fx-border-color: #E0E0E0; -fx-border-radius: 6; -fx-padding: 10 12 10 12; -fx-font-size: 13px;");

        TextField contactField = new TextField();
        contactField.setPromptText("Contact Name");
        contactField.setStyle(nameField.getStyle());

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");
        phoneField.setStyle(nameField.getStyle());

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setStyle(nameField.getStyle());

        TextField addressField = new TextField();
        addressField.setPromptText("Address");
        addressField.setStyle(nameField.getStyle());

        if (isEdit) {
            nameField.setText(supplier.getSupplierName());
            contactField.setText(supplier.getContactName() != null ? supplier.getContactName() : "");
            phoneField.setText(supplier.getPhone() != null ? supplier.getPhone() : "");
            emailField.setText(supplier.getEmail() != null ? supplier.getEmail() : "");
            addressField.setText(supplier.getAddress() != null ? supplier.getAddress() : "");
        }

        Button saveButton = new Button(isEdit ? "Save Changes" : "Add Supplier");
        saveButton.setStyle("-fx-background-color: #1565C0; -fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 10 24 10 24; -fx-cursor: hand;");

        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle("-fx-background-color: white; -fx-text-fill: #374151; -fx-font-size: 13px; -fx-border-color: #D1D5DB; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 10 24 10 24; -fx-cursor: hand;");

        HBox buttonBar = new HBox(12, cancelButton, saveButton);
        buttonBar.setAlignment(Pos.CENTER_RIGHT);
        buttonBar.setPadding(new Insets(8, 0, 0, 0));

        cancelButton.setOnAction(e -> dialog.close());

        saveButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Validation Error");
                alert.setHeaderText(null);
                alert.setContentText("Supplier name is required.");
                alert.showAndWait();
                return;
            }

            Supplier s = isEdit ? supplier : new Supplier();
            s.setSupplierName(name);
            s.setContactName(contactField.getText().trim());
            s.setPhone(phoneField.getText().trim());
            s.setEmail(emailField.getText().trim());
            s.setAddress(addressField.getText().trim());

            boolean success;
            if (isEdit) {
                success = supplierDAO.updateSupplier(s);
            } else {
                success = supplierDAO.addSupplier(s);
            }

            if (success) {
                loadSuppliers();
                if (isEdit && selectedSupplier != null
                        && selectedSupplier.getSupplierId() == s.getSupplierId()) {
                    showSupplierDetail(s);
                }
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        isEdit ? "Supplier updated successfully." : "Supplier added successfully.");
                dialog.close();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to save supplier.");
            }
        });

        root.getChildren().addAll(heading, nameField, contactField, phoneField, emailField, addressField, buttonBar);

        Scene scene = new Scene(root, 420, 380);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    // Handles row selection in the suppliers table
    @FXML
    private void handleTableClick() {
        Supplier selected = suppliersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showSupplierDetail(selected);
        }
    }

    // Navigates to the purchase orders screen
    @FXML
    private void handleNewPurchaseOrder() throws IOException {
        navigateTo("/com/cts/javasimsfx/purchase-orders-view.fxml", "SIMS - Purchase Orders");
    }

}
