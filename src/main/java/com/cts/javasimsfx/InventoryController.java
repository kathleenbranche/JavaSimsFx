package com.cts.javasimsfx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class InventoryController implements Initializable {

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> categoryFilter;

    @FXML
    private ComboBox<String> conditionFilter;

    @FXML
    private Button scanBarcodeBtn;

    @FXML
    private Button addItemBtn;

    @FXML
    private TableView<Item> inventoryTable;

    @FXML
    private TableColumn<Item, String> colItemName;

    @FXML
    private TableColumn<Item, String> colCategory;

    @FXML
    private TableColumn<Item, Integer> colQuantity;

    @FXML
    private TableColumn<Item, String> colLocation;

    @FXML
    private TableColumn<Item, String> colCondition;

    @FXML
    private TableColumn<Item, String> colBarcode;

    @FXML
    private TableColumn<Item, String> colSupplier;

    @FXML
    private TableColumn<Item, Void> colActions;

    @FXML
    private Label statusLabel;

    private ObservableList<Item> itemList = FXCollections.observableArrayList();
    private ItemDAO itemDAO = new ItemDAO();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // 1. Set up table columns
        colItemName.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colLocation.setCellValueFactory(new PropertyValueFactory<>("locationName"));
        colCondition.setCellValueFactory(new PropertyValueFactory<>("itemCondition"));
        colBarcode.setCellValueFactory(new PropertyValueFactory<>("barcode"));
        colSupplier.setCellValueFactory(new PropertyValueFactory<>("supplierName"));

        // 2. Actions column with Edit and Delete buttons
        colActions.setCellFactory(column -> new TableCell<>() {
            private final Button editBtn = new Button("✏");
            private final Button deleteBtn = new Button("🗑");
            private final HBox hbox = new HBox(8, editBtn, deleteBtn);

            {
                editBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #1565C0; -fx-font-size: 16px; -fx-cursor: hand;");
                deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-font-size: 16px; -fx-cursor: hand;");
                hbox.setAlignment(Pos.CENTER);

                editBtn.setOnAction(event -> {
                    Item item = getTableView().getItems().get(getIndex());
                    handleEditItem(item);
                });

                deleteBtn.setOnAction(event -> {
                    Item item = getTableView().getItems().get(getIndex());
                    handleDeleteItem(item);
                });
            }

            @Override
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : hbox);
            }
        });

        // 3. Condition column with colour-coded badges
        colCondition.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String condition, boolean empty) {
                super.updateItem(condition, empty);
                if (empty || condition == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(condition);
                    String bgColor;
                    String textColor;

                    switch (condition) {
                        case "NEW":
                        case "GOOD":
                            bgColor = "#DCFCE7";
                            textColor = "#16A34A";
                            break;
                        case "IN USE":
                            bgColor = "#DBEAFE";
                            textColor = "#1D4ED8";
                            break;
                        case "FAIR":
                            bgColor = "#FEF9C3";
                            textColor = "#854D0E";
                            break;
                        case "LOW STOCK":
                            bgColor = "#FEF3C7";
                            textColor = "#D97706";
                            break;
                        case "OUT OF STOCK":
                        case "DAMAGED":
                            bgColor = "#FEE2E2";
                            textColor = "#DC2626";
                            break;
                        default:
                            bgColor = "#F3F4F6";
                            textColor = "#374151";
                            break;
                    }

                    badge.setStyle("-fx-background-color: " + bgColor + "; " +
                            "-fx-text-fill: " + textColor + "; " +
                            "-fx-background-radius: 4; " +
                            "-fx-padding: 3 8 3 8; " +
                            "-fx-font-size: 11px; " +
                            "-fx-font-weight: bold;");
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        // 4. Row factory for low stock yellow highlighting
        inventoryTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Item item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                } else if (item.isLowStock()) {
                    setStyle("-fx-background-color: #FFFBEB;");
                } else {
                    setStyle("");
                }
            }
        });

        // 5. Quantity column with warning icon for low stock
        colQuantity.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Integer qty, boolean empty) {
                super.updateItem(qty, empty);
                if (empty || qty == null) {
                    setText(null);
                    setStyle("");
                } else {
                    Item item = getTableView().getItems().get(getIndex());
                    if (item.isLowStock()) {
                        setText("⚠ " + qty);
                        setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
                    } else {
                        setText(String.valueOf(qty));
                        setStyle("");
                    }
                }
            }
        });

        // 6. Populate category filter
        List<String> categories = itemDAO.getAllCategories();
        categories.add(0, "All Categories");
        categoryFilter.setItems(FXCollections.observableArrayList(categories));
        categoryFilter.setValue("All Categories");

        // 7. Populate condition filter
        List<String> conditions = new java.util.ArrayList<>(itemDAO.getAllConditions());
        conditions.add(0, "Any Condition");
        conditionFilter.setItems(FXCollections.observableArrayList(conditions));
        conditionFilter.setValue("Any Condition");

        // 8. Search listener
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        // 9. Category filter listener
        categoryFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        // 10. Condition filter listener
        conditionFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        // 11. Load items
        loadItems();
    }

    private void loadItems() {
        itemList.clear();
        itemList.addAll(itemDAO.getAllItems());
        inventoryTable.setItems(itemList);
        updateStatusLabel();
    }

    private void applyFilters() {
        String search = searchField.getText() != null ? searchField.getText().trim().toLowerCase() : "";
        String category = categoryFilter.getValue();
        String condition = conditionFilter.getValue();

        List<Item> filtered = itemList.stream()
                .filter(item -> {
                    if (!search.isEmpty()) {
                        String name = item.getItemName() != null ? item.getItemName().toLowerCase() : "";
                        String barcode = item.getBarcode() != null ? item.getBarcode().toLowerCase() : "";
                        return name.contains(search) || barcode.contains(search);
                    }
                    return true;
                })
                .filter(item -> {
                    if (category != null && !"All Categories".equals(category)) {
                        return category.equals(item.getCategoryName());
                    }
                    return true;
                })
                .filter(item -> {
                    if (condition != null && !"Any Condition".equals(condition)) {
                        return condition.equals(item.getItemCondition());
                    }
                    return true;
                })
                .collect(Collectors.toList());

        inventoryTable.setItems(FXCollections.observableArrayList(filtered));
        updateStatusLabel();
    }

    private void updateStatusLabel() {
        statusLabel.setText("Showing " + inventoryTable.getItems().size() +
                " of " + itemList.size() + " items");
    }

    @FXML
    private void handleAddItem() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass()
                    .getResource("/com/cts/javasimsfx/add-edit-item-view.fxml"));
            Parent root = loader.load();

            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Add New Item");
            dialog.setScene(new Scene(root));
            dialog.showAndWait();

            loadItems();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleEditItem(Item item) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass()
                    .getResource("/com/cts/javasimsfx/add-edit-item-view.fxml"));
            Parent root = loader.load();

            AddEditItemController controller = loader.getController();
            controller.setItem(item);

            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Edit Item");
            dialog.setScene(new Scene(root));
            dialog.showAndWait();

            loadItems();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleDeleteItem(Item item) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Item");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to delete: " + item.getItemName() + "?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (itemDAO.deleteItem(item.getItemId())) {
                loadItems();

                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setTitle("Item Deleted");
                success.setHeaderText(null);
                success.setContentText("Item deleted successfully.");
                success.showAndWait();
            }
        }
    }

    @FXML
    private void handleScanBarcode() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Scan Barcode");
        dialog.setHeaderText("Enter or scan barcode:");
        dialog.setContentText(null);

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(barcode -> searchField.setText(barcode));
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
        Stage stage = (Stage) inventoryTable.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle(title);
    }
}
