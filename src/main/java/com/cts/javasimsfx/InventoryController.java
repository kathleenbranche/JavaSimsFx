package com.cts.javasimsfx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;
import java.util.logging.Logger;

public class InventoryController implements Initializable {

    private static final Logger logger = Logger.getLogger(InventoryController.class.getName());

    // --- Toolbar ---
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbCategory;
    @FXML private ComboBox<String> cmbCondition;
    @FXML private Button btnEditItem;
    @FXML private Button btnDeleteItem;

    // --- Table ---
    @FXML private TableView<InventoryItem> tableInventory;
    @FXML private TableColumn<InventoryItem, String>  colItemName;
    @FXML private TableColumn<InventoryItem, String>  colCategory;
    @FXML private TableColumn<InventoryItem, Integer> colQuantity;
    @FXML private TableColumn<InventoryItem, String>  colLocation;
    @FXML private TableColumn<InventoryItem, String>  colCondition;
    @FXML private TableColumn<InventoryItem, String>  colSupplier;

    // --- Footer ---
    @FXML private Label lblShowing;
    @FXML private Label lblPage;

    // --- System alert ---
    @FXML private Label lblSystemAlert;
    @FXML private VBox  vboxSystemAlert;

    // --- Nav ---
    @FXML private Button btnLogout;

    // --- Pagination state ---
    private static final int PAGE_SIZE = 8;
    private int currentPage = 1;

    // --- Data (loaded from database) ---
    static final ObservableList<InventoryItem> masterData = FXCollections.observableArrayList();

    private FilteredList<InventoryItem> filteredData;

    /** Loads all inventory items from the database into masterData. */
    static void loadFromDatabase() {
        masterData.clear();
        try {
            DatabaseConnection dc = new DatabaseConnection();
            String query = "SELECT i.itemid, i.itemname, c.name AS category, i.quantity, " +
                           "l.name AS location, i.itemcondition, s.name AS supplier " +
                           "FROM tblinventory i " +
                           "LEFT JOIN tblcategory c ON i.categoryid = c.categoryid " +
                           "LEFT JOIN tbllocation l ON i.locationid = l.locationid " +
                           "LEFT JOIN tblsupplier s ON i.supplierid = s.supplierid " +
                           "WHERE i.active = 1";
            dc.rst = dc.stat.executeQuery(query);
            while (dc.rst.next()) {
                masterData.add(new InventoryItem(
                    dc.rst.getInt("itemid"),
                    dc.rst.getString("itemname"),
                    dc.rst.getString("category") != null ? dc.rst.getString("category") : "",
                    dc.rst.getInt("quantity"),
                    dc.rst.getString("location") != null ? dc.rst.getString("location") : "",
                    dc.rst.getString("itemcondition") != null ? dc.rst.getString("itemcondition") : "",
                    dc.rst.getString("supplier") != null ? dc.rst.getString("supplier") : ""
                ));
            }
        } catch (SQLException e) {
            Logger.getLogger(InventoryController.class.getName()).severe("Failed to load inventory: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        if (masterData.isEmpty()) {
            loadFromDatabase();
        }
        setupColumns();
        setupFilters();
        updateSystemAlert();
    }

    // --- Column setup --------------------------------------------------------

    private void setupColumns() {
        colItemName .setCellValueFactory(new PropertyValueFactory<>("itemName"));
        colCategory .setCellValueFactory(new PropertyValueFactory<>("category"));
        colQuantity .setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colLocation .setCellValueFactory(new PropertyValueFactory<>("location"));
        colCondition.setCellValueFactory(new PropertyValueFactory<>("condition"));
        colSupplier .setCellValueFactory(new PropertyValueFactory<>("supplier"));

        tableInventory.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Bold item names
        colItemName.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String name, boolean empty) {
                super.updateItem(name, empty);
                if (empty || name == null) { setText(null); } else {
                    setText(name);
                    setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #1e2a3a;");
                }
            }
        });

        // Centered quantity
        colQuantity.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer qty, boolean empty) {
                super.updateItem(qty, empty);
                if (empty || qty == null) { setText(null); } else {
                    setText(String.valueOf(qty));
                    setAlignment(Pos.CENTER);
                    setStyle(qty == 0 ? "-fx-font-weight: bold; -fx-text-fill: #e74c3c;" :
                             qty <= 5 ? "-fx-font-weight: bold; -fx-text-fill: #e67e22;" :
                                        "-fx-font-size: 13px; -fx-text-fill: #2c3e50;");
                }
            }
        });

        // Condition badges
        colCondition.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String cond, boolean empty) {
                super.updateItem(cond, empty);
                if (empty || cond == null) { setGraphic(null); setText(null); } else {
                    Label badge = new Label(cond);
                    badge.setStyle(badgeStyle(cond));
                    setGraphic(badge);
                    setText(null);
                    setAlignment(Pos.CENTER);
                }
            }
        });
    }

    private String badgeStyle(String condition) {
        if (condition == null) {
            return "-fx-background-color: #e8ecf1; -fx-text-fill: #5a6a7a; -fx-font-size: 11px; -fx-padding: 3 8 3 8; -fx-background-radius: 4;";
        }
        switch (condition) {
            case "FAIR":
                return "-fx-background-color: #dde8f5; -fx-text-fill: #3a6ea5; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 4;";
            case "LOW STOCK":
                return "-fx-background-color: #ffe5e5; -fx-text-fill: #e74c3c; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 4;";
            case "OUT OF STOCK":
                return "-fx-background-color: #e74c3c; -fx-text-fill: white;   -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 4;";
            default:
                return "-fx-background-color: #e8ecf1; -fx-text-fill: #5a6a7a; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 4;";
        }
    }

    // --- Filter / pagination -------------------------------------------------

    private void setupFilters() {
        ObservableList<String> categoryOptions = FXCollections.observableArrayList("All Categories");
        CategoriesController.categories.stream()
            .map(Category::getName)
            .forEach(categoryOptions::add);
        cmbCategory.setItems(categoryOptions);
        cmbCategory.setValue("All Categories");

        cmbCondition.setItems(FXCollections.observableArrayList(
            "All Conditions", "NEW", "GOOD", "FAIR", "LOW STOCK", "OUT OF STOCK"
        ));
        cmbCondition.setValue("All Conditions");

        filteredData = new FilteredList<>(masterData, b -> true);

        txtSearch.textProperty().addListener((obs, o, n) -> { currentPage = 1; applyFilters(); });
        cmbCategory.valueProperty().addListener((obs, o, n) -> { currentPage = 1; applyFilters(); });
        cmbCondition.valueProperty().addListener((obs, o, n) -> { currentPage = 1; applyFilters(); });

        loadPage();
    }

    private void applyFilters() {
        filteredData.setPredicate(item -> {
            String search   = txtSearch.getText().toLowerCase().trim();
            String category = cmbCategory.getValue();
            String condition = cmbCondition.getValue();

            boolean matchSearch = search.isEmpty()
                || item.getItemName().toLowerCase().contains(search)
                || item.getCategory().toLowerCase().contains(search)
                || item.getLocation().toLowerCase().contains(search)
                || item.getSupplier().toLowerCase().contains(search);

            boolean matchCat  = category  == null || category.equals("All Categories")  || item.getCategory().equals(category);
            boolean matchCond = condition == null || condition.equals("All Conditions") || item.getCondition().equals(condition);

            return matchSearch && matchCat && matchCond;
        });
        loadPage();
    }

    private void loadPage() {
        int total      = filteredData.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) total / PAGE_SIZE));
        currentPage    = Math.min(currentPage, totalPages);

        int from = (currentPage - 1) * PAGE_SIZE;
        int to   = Math.min(from + PAGE_SIZE, total);

        tableInventory.setItems(FXCollections.observableArrayList(filteredData.subList(from, to)));

        lblShowing.setText("Showing " + (to - from) + " of " + total + " items");
        lblPage.setText(currentPage + " / " + totalPages);
    }

    private void updateSystemAlert() {
        long criticalCount = masterData.stream()
            .filter(i -> i.getCondition().equals("OUT OF STOCK") || i.getCondition().equals("LOW STOCK"))
            .count();
        if (criticalCount > 0) {
            lblSystemAlert.setText(criticalCount + " items are currently critically low or out of stock. Please review and reorder.");
            vboxSystemAlert.setVisible(true);
        } else {
            vboxSystemAlert.setVisible(false);
        }
    }

    // --- Toolbar actions -----------------------------------------------------

    @FXML
    private void addItem(ActionEvent event) throws IOException {
        AddEditItemController.itemToEdit = null;
        new JavaSimsFxApp().changeScene("add-edit-item-view.fxml", 1220, 850);
    }

    @FXML
    private void editItem(ActionEvent event) throws IOException {
        InventoryItem selected = tableInventory.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select an item to edit.");
            return;
        }
        AddEditItemController.itemToEdit = selected;
        new JavaSimsFxApp().changeScene("add-edit-item-view.fxml", 1220, 850);
    }

    @FXML
    private void deleteItem(ActionEvent event) {
        InventoryItem selected = tableInventory.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select an item to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Item");
        confirm.setHeaderText("Delete \"" + selected.getItemName() + "\"?");
        confirm.setContentText("This action cannot be undone.");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                // Delete from database
                if (selected.getItemId() > 0) {
                    try {
                        DatabaseConnection dc = new DatabaseConnection();
                        dc.ps = dc.con.prepareStatement("DELETE FROM tblinventory WHERE itemid = ?");
                        dc.ps.setInt(1, selected.getItemId());
                        dc.ps.executeUpdate();
                    } catch (SQLException e) {
                        logger.severe("Failed to delete item: " + e.getMessage());
                    }
                }
                masterData.remove(selected);
                applyFilters();
                updateSystemAlert();
            }
        });
    }

    @FXML
    private void scanBarcode(ActionEvent event) {
        showAlert(Alert.AlertType.INFORMATION, "Scan Barcode",
            "Connect a barcode scanner or camera to use this feature.");
    }

    @FXML private void prevPage(ActionEvent event) { if (currentPage > 1) { currentPage--; loadPage(); } }
    @FXML private void nextPage(ActionEvent event) {
        int totalPages = Math.max(1, (int) Math.ceil((double) filteredData.size() / PAGE_SIZE));
        if (currentPage < totalPages) { currentPage++; loadPage(); }
    }

    // --- Navigation ----------------------------------------------------------

    @FXML private void navDashboard(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("dashboard-view.fxml", 1220, 850);
    }

    @FXML private void navInventory(ActionEvent event) { /* already here */ }

    @FXML private void navCategories(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("categories-view.fxml", 1220, 850);
    }

    @FXML private void navLocations(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("locations-view.fxml", 1220, 850);
    }

    @FXML private void navReports(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("reports-view.fxml", 1220, 850);
    }

    @FXML private void navSuppliers(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("suppliers-view.fxml", 1220, 850);
    }

    @FXML private void navSettings(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("settings-view.fxml", 1220, 850);
    }

    @FXML private void logout(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("login-view.fxml", 1100, 750);
    }

    // --- Helpers -------------------------------------------------------------

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert a = new Alert(type);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(content);
        a.showAndWait();
    }
}
