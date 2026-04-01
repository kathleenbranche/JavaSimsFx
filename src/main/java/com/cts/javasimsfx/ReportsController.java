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
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;

public class ReportsController implements Initializable {

    @FXML
    private Button tabLowStock;

    @FXML
    private Button tabDamagedItems;

    @FXML
    private Button tabInventoryByCategory;

    @FXML
    private Label lowStockBannerLabel;

    @FXML
    private HBox lowStockBanner;

    @FXML
    private VBox lowStockSection;

    @FXML
    private VBox damagedSection;

    @FXML
    private VBox categorySection;

    @FXML
    private TableView<ObservableList<String>> lowStockTable;

    @FXML
    private TableColumn<ObservableList<String>, String> colLsItemName;

    @FXML
    private TableColumn<ObservableList<String>, String> colLsCategory;

    @FXML
    private TableColumn<ObservableList<String>, String> colLsQuantity;

    @FXML
    private TableColumn<ObservableList<String>, String> colLsThreshold;

    @FXML
    private TableColumn<ObservableList<String>, String> colLsSupplier;

    @FXML
    private TableView<ObservableList<String>> damagedTable;

    @FXML
    private TableColumn<ObservableList<String>, String> colDmItemName;

    @FXML
    private TableColumn<ObservableList<String>, String> colDmCategory;

    @FXML
    private TableColumn<ObservableList<String>, String> colDmLocation;

    @FXML
    private TableColumn<ObservableList<String>, String> colDmCondition;

    @FXML
    private TableColumn<ObservableList<String>, String> colDmSupplier;

    @FXML
    private VBox categoryBarsContainer;

    @FXML
    private VBox categoryMiniContainer;

    @FXML
    private Label damagedCountLabel;

    @FXML
    private Label damagedDescLabel;

    @FXML
    private Label totalAssetsLabel;

    @FXML
    private Label netValuationLabel;

    @FXML
    private Label itemsAtRiskLabel;

    @FXML
    private Label totalSuppliersLabel;

    @FXML
    private Label currentUserLabel;

    @FXML
    private Button exportCsvBtn;

    private String activeTab = "lowStock";

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        if (SessionManager.getCurrentUser() != null) {
            currentUserLabel.setText(SessionManager.getCurrentUser().getFullName());
        }
        loadAllData();
    }

    private void loadAllData() {
        loadLowStockData();
        loadDamagedData();
        loadCategoryData();
        loadSummaryStats();
    }

    private void loadLowStockData() {
        colLsItemName.setCellValueFactory(param -> new SimpleStringProperty(param.getValue().get(0)));
        colLsCategory.setCellValueFactory(param -> new SimpleStringProperty(param.getValue().get(1)));
        colLsQuantity.setCellValueFactory(param -> new SimpleStringProperty(param.getValue().get(2)));
        colLsThreshold.setCellValueFactory(param -> new SimpleStringProperty(param.getValue().get(3)));
        colLsSupplier.setCellValueFactory(param -> new SimpleStringProperty(param.getValue().get(4)));

        // Red quantity column
        colLsQuantity.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
                }
            }
        });

        // Yellow row highlighting
        lowStockTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(ObservableList<String> item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                } else {
                    setStyle("-fx-background-color: #FFFBEB;");
                }
            }
        });

        ObservableList<ObservableList<String>> data = FXCollections.observableArrayList();
        String sql = "SELECT i.item_name, c.category_name, i.quantity, i.low_stock_threshold, " +
                "COALESCE(s.supplier_name, '—') " +
                "FROM items i " +
                "LEFT JOIN categories c ON i.category_id = c.category_id " +
                "LEFT JOIN suppliers s ON i.supplier_id = s.supplier_id " +
                "WHERE i.quantity < i.low_stock_threshold " +
                "ORDER BY i.quantity ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                row.add(rs.getString(1));
                row.add(rs.getString(2));
                row.add(String.valueOf(rs.getInt(3)));
                row.add(String.valueOf(rs.getInt(4)));
                row.add(rs.getString(5));
                data.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        lowStockTable.setItems(data);
        lowStockBannerLabel.setText(data.size() + " items below threshold");
    }

    private void loadDamagedData() {
        colDmItemName.setCellValueFactory(param -> new SimpleStringProperty(param.getValue().get(0)));
        colDmCategory.setCellValueFactory(param -> new SimpleStringProperty(param.getValue().get(1)));
        colDmLocation.setCellValueFactory(param -> new SimpleStringProperty(param.getValue().get(2)));
        colDmCondition.setCellValueFactory(param -> new SimpleStringProperty(param.getValue().get(3)));
        colDmSupplier.setCellValueFactory(param -> new SimpleStringProperty(param.getValue().get(4)));

        ObservableList<ObservableList<String>> data = FXCollections.observableArrayList();
        String sql = "SELECT i.item_name, c.category_name, l.location_name, i.item_condition, " +
                "COALESCE(s.supplier_name, '—') " +
                "FROM items i " +
                "LEFT JOIN categories c ON i.category_id = c.category_id " +
                "LEFT JOIN locations l ON i.location_id = l.location_id " +
                "LEFT JOIN suppliers s ON i.supplier_id = s.supplier_id " +
                "WHERE i.item_condition = 'DAMAGED' " +
                "ORDER BY i.item_name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                row.add(rs.getString(1));
                row.add(rs.getString(2));
                row.add(rs.getString(3));
                row.add(rs.getString(4));
                row.add(rs.getString(5));
                data.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        damagedTable.setItems(data);
        damagedCountLabel.setText(String.valueOf(data.size()));
        damagedDescLabel.setText(data.size() == 1
                ? "item requires immediate assessment"
                : "items require immediate assessment");
    }

    private void loadCategoryData() {
        String sql = "SELECT c.category_name, COUNT(i.item_id) AS item_count " +
                "FROM categories c " +
                "LEFT JOIN items i ON c.category_id = i.category_id " +
                "GROUP BY c.category_id " +
                "ORDER BY item_count DESC";

        categoryMiniContainer.getChildren().clear();
        categoryBarsContainer.getChildren().clear();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int maxCount = 0;
            java.util.List<String[]> categories = new java.util.ArrayList<>();

            while (rs.next()) {
                String name = rs.getString("category_name");
                int count = rs.getInt("item_count");
                if (count > maxCount) maxCount = count;
                categories.add(new String[]{name, String.valueOf(count)});
            }

            for (String[] cat : categories) {
                String name = cat[0];
                int count = Integer.parseInt(cat[1]);
                double progress = maxCount > 0 ? (double) count / maxCount : 0;

                // Mini container row
                VBox catBox = new VBox(4);
                HBox headerRow = new HBox();
                headerRow.setAlignment(Pos.CENTER_LEFT);

                Label nameLabel = new Label(name);
                nameLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1a1a1a;");
                HBox.setHgrow(nameLabel, Priority.ALWAYS);
                nameLabel.setMaxWidth(Double.MAX_VALUE);

                Label countLabel = new Label(count + " Items");
                countLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #1565C0; -fx-font-weight: bold;");

                headerRow.getChildren().addAll(nameLabel, countLabel);

                ProgressBar bar = new ProgressBar(progress);
                bar.setMaxWidth(Double.MAX_VALUE);
                bar.setPrefHeight(8);
                bar.setStyle("-fx-accent: #1565C0;");

                catBox.getChildren().addAll(headerRow, bar);
                categoryMiniContainer.getChildren().add(catBox);

                // Full bars container (for category tab)
                VBox fullCatBox = new VBox(4);
                HBox fullHeader = new HBox();
                fullHeader.setAlignment(Pos.CENTER_LEFT);

                Label fullName = new Label(name);
                fullName.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1a1a1a;");
                HBox.setHgrow(fullName, Priority.ALWAYS);
                fullName.setMaxWidth(Double.MAX_VALUE);

                Label fullCount = new Label(count + " Items");
                fullCount.setStyle("-fx-font-size: 14px; -fx-text-fill: #1565C0; -fx-font-weight: bold;");

                fullHeader.getChildren().addAll(fullName, fullCount);

                ProgressBar fullBar = new ProgressBar(progress);
                fullBar.setMaxWidth(Double.MAX_VALUE);
                fullBar.setPrefHeight(10);
                fullBar.setStyle("-fx-accent: #1565C0;");

                fullCatBox.getChildren().addAll(fullHeader, fullBar);
                categoryBarsContainer.getChildren().add(fullCatBox);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadSummaryStats() {
        try (Connection conn = DatabaseConnection.getConnection()) {

            // Total assets
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM items");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalAssetsLabel.setText(String.valueOf(rs.getInt(1)));
            }

            // Items at risk
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM items WHERE item_condition = 'DAMAGED' OR quantity < low_stock_threshold");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) itemsAtRiskLabel.setText(String.valueOf(rs.getInt(1)));
            }

            // Total suppliers
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM suppliers");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalSuppliersLabel.setText(String.valueOf(rs.getInt(1)));
            }

            // Net valuation
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COALESCE(SUM(quantity * low_stock_threshold), 0) FROM items");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double val = rs.getDouble(1);
                    if (val >= 1000) {
                        netValuationLabel.setText(String.format("$%.1fk", val / 1000));
                    } else {
                        netValuationLabel.setText("$" + String.format("%.0f", val));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void showLowStockTab() {
        lowStockSection.setVisible(true);
        lowStockSection.setManaged(true);
        damagedSection.setVisible(false);
        damagedSection.setManaged(false);
        categorySection.setVisible(false);
        categorySection.setManaged(false);

        tabLowStock.setStyle("-fx-background-color: transparent; -fx-text-fill: #1565C0; -fx-font-size: 14px; -fx-font-weight: bold; -fx-border-color: transparent transparent #1565C0 transparent; -fx-border-width: 0 0 2 0; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        tabDamagedItems.setStyle("-fx-background-color: transparent; -fx-text-fill: #6B7280; -fx-font-size: 14px; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        tabInventoryByCategory.setStyle("-fx-background-color: transparent; -fx-text-fill: #6B7280; -fx-font-size: 14px; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        activeTab = "lowStock";
    }

    @FXML
    private void showDamagedTab() {
        damagedSection.setVisible(true);
        damagedSection.setManaged(true);
        lowStockSection.setVisible(false);
        lowStockSection.setManaged(false);
        categorySection.setVisible(false);
        categorySection.setManaged(false);

        tabDamagedItems.setStyle("-fx-background-color: transparent; -fx-text-fill: #1565C0; -fx-font-size: 14px; -fx-font-weight: bold; -fx-border-color: transparent transparent #1565C0 transparent; -fx-border-width: 0 0 2 0; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        tabLowStock.setStyle("-fx-background-color: transparent; -fx-text-fill: #6B7280; -fx-font-size: 14px; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        tabInventoryByCategory.setStyle("-fx-background-color: transparent; -fx-text-fill: #6B7280; -fx-font-size: 14px; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        activeTab = "damaged";
    }

    @FXML
    private void showCategoryTab() {
        categorySection.setVisible(true);
        categorySection.setManaged(true);
        lowStockSection.setVisible(false);
        lowStockSection.setManaged(false);
        damagedSection.setVisible(false);
        damagedSection.setManaged(false);

        tabInventoryByCategory.setStyle("-fx-background-color: transparent; -fx-text-fill: #1565C0; -fx-font-size: 14px; -fx-font-weight: bold; -fx-border-color: transparent transparent #1565C0 transparent; -fx-border-width: 0 0 2 0; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        tabLowStock.setStyle("-fx-background-color: transparent; -fx-text-fill: #6B7280; -fx-font-size: 14px; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        tabDamagedItems.setStyle("-fx-background-color: transparent; -fx-text-fill: #6B7280; -fx-font-size: 14px; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        activeTab = "category";
    }

    @FXML
    private void handleRefresh() {
        loadAllData();
    }

    @FXML
    private void handleExportCsv() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export CSV");
        fileChooser.setInitialFileName("sims-report.csv");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = fileChooser.showSaveDialog(exportCsvBtn.getScene().getWindow());

        if (file != null) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
                if ("lowStock".equals(activeTab)) {
                    pw.println("Item Name,Category,Quantity,Threshold,Supplier");
                    for (ObservableList<String> row : lowStockTable.getItems()) {
                        pw.println(String.join(",", row));
                    }
                } else if ("damaged".equals(activeTab)) {
                    pw.println("Item Name,Category,Location,Condition,Supplier");
                    for (ObservableList<String> row : damagedTable.getItems()) {
                        pw.println(String.join(",", row));
                    }
                } else {
                    pw.println("Report: Inventory by Category");
                    pw.println("See application for full details.");
                }

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Export Complete");
                alert.setHeaderText(null);
                alert.setContentText("Report exported successfully.");
                alert.showAndWait();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleLogDamage() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Log New Damage");
        dialog.setHeaderText("Enter item name to mark as damaged:");
        dialog.setContentText(null);

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(itemName -> {
            String sql = "UPDATE items SET item_condition = 'DAMAGED' WHERE item_name = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, itemName);
                int updated = ps.executeUpdate();
                if (updated > 0) {
                    loadAllData();
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Success");
                    alert.setHeaderText(null);
                    alert.setContentText("Item marked as damaged.");
                    alert.showAndWait();
                } else {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Not Found");
                    alert.setHeaderText(null);
                    alert.setContentText("Item not found: " + itemName);
                    alert.showAndWait();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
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
    private void goToSettings() throws IOException {
        navigateTo("/com/cts/javasimsfx/settings-view.fxml", "SIMS - Settings");
    }

    private void navigateTo(String fxmlPath, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root = loader.load();
        Stage stage = (Stage) exportCsvBtn.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle(title);
    }
}
