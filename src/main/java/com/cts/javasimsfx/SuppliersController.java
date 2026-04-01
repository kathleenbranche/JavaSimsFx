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
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class SuppliersController implements Initializable {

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
    private TableView<ObservableList<String>> itemsSuppliedTable;

    @FXML
    private TableColumn<ObservableList<String>, String> colItemName;

    @FXML
    private TableColumn<ObservableList<String>, String> colItemCategory;

    @FXML
    private TableColumn<ObservableList<String>, String> colItemQty;

    @FXML
    private Button newPurchaseOrderBtn;

    @FXML
    private Label currentUserLabel;

    private ObservableList<Supplier> supplierList = FXCollections.observableArrayList();
    private SupplierDAO supplierDAO = new SupplierDAO();
    private Supplier selectedSupplier = null;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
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
        colItemName.setCellValueFactory(param ->
                new SimpleStringProperty(param.getValue().get(0)));
        colItemCategory.setCellValueFactory(param ->
                new SimpleStringProperty(param.getValue().get(1)));
        colItemQty.setCellValueFactory(param ->
                new SimpleStringProperty(param.getValue().get(2)));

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

    private void loadSuppliers() {
        supplierList.clear();
        supplierList.addAll(supplierDAO.getAllSuppliers());
        suppliersTable.setItems(supplierList);
    }

    private void applySearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadSuppliers();
            return;
        }
        List<Supplier> results = supplierDAO.searchSuppliers(keyword);
        suppliersTable.setItems(FXCollections.observableArrayList(results));
    }

    private void showSupplierDetail(Supplier supplier) {
        selectedSupplier = supplier;
        detailSupplierName.setText(supplier.getSupplierName());
        detailContactName.setText(supplier.getContactName() != null ? supplier.getContactName() : "—");
        detailPhone.setText(supplier.getPhone() != null ? supplier.getPhone() : "—");
        detailEmail.setText(supplier.getEmail() != null ? supplier.getEmail() : "—");
        detailAddress.setText(supplier.getAddress() != null ? supplier.getAddress() : "—");

        // Load items supplied
        List<String[]> items = supplierDAO.getItemsBySupplier(supplier.getSupplierId());
        ObservableList<ObservableList<String>> data = FXCollections.observableArrayList();
        for (String[] row : items) {
            data.add(FXCollections.observableArrayList(row));
        }
        itemsSuppliedTable.setItems(data);
    }

    @FXML
    private void handleAddSupplier() {
        showSupplierDialog(null);
    }

    private void handleEditSupplier(Supplier supplier) {
        showSupplierDialog(supplier);
    }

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

            if (isEdit) {
                supplierDAO.updateSupplier(s);
            } else {
                supplierDAO.addSupplier(s);
            }

            loadSuppliers();

            if (isEdit && selectedSupplier != null
                    && selectedSupplier.getSupplierId() == s.getSupplierId()) {
                showSupplierDetail(s);
            }

            dialog.close();
        });

        root.getChildren().addAll(heading, nameField, contactField, phoneField, emailField, addressField, buttonBar);

        Scene scene = new Scene(root, 420, 380);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    @FXML
    private void handleTableClick() {
        Supplier selected = suppliersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showSupplierDetail(selected);
        }
    }

    @FXML
    private void handleNewPurchaseOrder() throws IOException {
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
        Stage stage = (Stage) suppliersTable.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle(title);
    }
}
