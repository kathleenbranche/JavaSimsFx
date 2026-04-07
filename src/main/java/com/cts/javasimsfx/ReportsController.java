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
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

/**
 * Controller for the reports screen. Displays low stock items, damaged
 * items, and inventory-by-category data in tabbed TableViews with
 * summary statistics and PDF export functionality.
 *
 * @author Kathleen Branche, Nathania
 * @version 1.0
 */
public class ReportsController extends BaseController implements Initializable {

    // Returns the export button node for stage resolution
    @Override
    protected Node getStageNode() { return exportPdfBtn; }

    // Returns the page title for polymorphic identification
    @Override
    protected String getPageTitle() { return "Reports"; }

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
    private TableView<ReportRow> lowStockTable;

    @FXML
    private TableColumn<ReportRow, String> colLsItemName;

    @FXML
    private TableColumn<ReportRow, String> colLsCategory;

    @FXML
    private TableColumn<ReportRow, String> colLsQuantity;

    @FXML
    private TableColumn<ReportRow, String> colLsThreshold;

    @FXML
    private TableColumn<ReportRow, String> colLsSupplier;

    @FXML
    private TableView<ReportRow> damagedTable;

    @FXML
    private TableColumn<ReportRow, String> colDmItemName;

    @FXML
    private TableColumn<ReportRow, String> colDmCategory;

    @FXML
    private TableColumn<ReportRow, String> colDmLocation;

    @FXML
    private TableColumn<ReportRow, String> colDmCondition;

    @FXML
    private TableColumn<ReportRow, String> colDmSupplier;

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
    private Button exportPdfBtn;

    @FXML
    private Button navInventory;

    @FXML
    private Button navSuppliers;

    @FXML
    private Button navPurchaseOrders;

    private String activeTab = "lowStock";

    // Initializes the reports view and loads all report data
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        printPageInfo();
        applyRoleRestrictions();
        loadAllData();
    }

    // Hides report features for Guest role users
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

    // Loads all report sections: low stock, damaged, category, stats
    private void loadAllData() {
        loadLowStockData();
        loadDamagedData();
        loadCategoryData();
        loadSummaryStats();
    }

    // Queries and displays items below their stock threshold
    private void loadLowStockData() {
        colLsItemName.setCellValueFactory(new PropertyValueFactory<>("col1"));
        colLsCategory.setCellValueFactory(new PropertyValueFactory<>("col2"));
        colLsQuantity.setCellValueFactory(new PropertyValueFactory<>("col3"));
        colLsThreshold.setCellValueFactory(new PropertyValueFactory<>("col4"));
        colLsSupplier.setCellValueFactory(new PropertyValueFactory<>("col5"));

        ObservableList<ReportRow> data = FXCollections.observableArrayList();
        String sql = "SELECT i.item_name, c.category_name, i.quantity, i.low_stock_threshold, " +
                "COALESCE(s.supplier_name, '—') " +
                "FROM items i " +
                "LEFT JOIN categories c ON i.category_id = c.category_id " +
                "LEFT JOIN suppliers s ON i.supplier_id = s.supplier_id " +
                "WHERE i.quantity < i.low_stock_threshold " +
                "ORDER BY i.quantity ASC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                data.add(new ReportRow(rs.getString(1), rs.getString(2),
                        String.valueOf(rs.getInt(3)), String.valueOf(rs.getInt(4)), rs.getString(5)));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        lowStockTable.setItems(data);
        lowStockBannerLabel.setText(data.size() + " items below threshold");
    }

    // Queries and displays items with damaged condition
    private void loadDamagedData() {
        colDmItemName.setCellValueFactory(new PropertyValueFactory<>("col1"));
        colDmCategory.setCellValueFactory(new PropertyValueFactory<>("col2"));
        colDmLocation.setCellValueFactory(new PropertyValueFactory<>("col3"));
        colDmCondition.setCellValueFactory(new PropertyValueFactory<>("col4"));
        colDmSupplier.setCellValueFactory(new PropertyValueFactory<>("col5"));

        ObservableList<ReportRow> data = FXCollections.observableArrayList();
        String sql = "SELECT i.item_name, c.category_name, l.location_name, i.item_condition, " +
                "COALESCE(s.supplier_name, '—') " +
                "FROM items i " +
                "LEFT JOIN categories c ON i.category_id = c.category_id " +
                "LEFT JOIN locations l ON i.location_id = l.location_id " +
                "LEFT JOIN suppliers s ON i.supplier_id = s.supplier_id " +
                "WHERE i.item_condition = 'DAMAGED' " +
                "ORDER BY i.item_name ASC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                data.add(new ReportRow(rs.getString(1), rs.getString(2),
                        rs.getString(3), rs.getString(4), rs.getString(5)));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        damagedTable.setItems(data);
        damagedCountLabel.setText(String.valueOf(data.size()));
        damagedDescLabel.setText(data.size() == 1
                ? "item requires immediate assessment"
                : "items require immediate assessment");
    }

    // Queries and displays inventory breakdown by category
    private void loadCategoryData() {
        String sql = "SELECT c.category_name, COUNT(i.item_id) AS item_count " +
                "FROM categories c " +
                "LEFT JOIN items i ON c.category_id = i.category_id " +
                "GROUP BY c.category_id " +
                "ORDER BY item_count DESC";

        categoryMiniContainer.getChildren().clear();
        categoryBarsContainer.getChildren().clear();

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            int maxCount = 0;
            java.util.ArrayList<String[]> categories = new java.util.ArrayList<>();

            while (rs.next()) {
                String name = rs.getString("category_name");
                int count = rs.getInt("item_count");
                if (count > maxCount)
                    maxCount = count;
                categories.add(new String[] { name, String.valueOf(count) });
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
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }
    }

    // Queries and displays executive summary statistics
    private void loadSummaryStats() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();

            // Total assets
            ps = conn.prepareStatement("SELECT COUNT(*) FROM items");
            rs = ps.executeQuery();
            if (rs.next())
                totalAssetsLabel.setText(String.valueOf(rs.getInt(1)));
            rs.close();
            ps.close();

            // Items at risk
            ps = conn.prepareStatement("SELECT COUNT(*) FROM items WHERE item_condition = 'DAMAGED' OR quantity < low_stock_threshold");
            rs = ps.executeQuery();
            if (rs.next())
                itemsAtRiskLabel.setText(String.valueOf(rs.getInt(1)));
            rs.close();
            ps.close();

            // Total suppliers
            ps = conn.prepareStatement("SELECT COUNT(*) FROM suppliers");
            rs = ps.executeQuery();
            if (rs.next())
                totalSuppliersLabel.setText(String.valueOf(rs.getInt(1)));
            rs.close();
            ps.close();

            // Net valuation
            ps = conn.prepareStatement("SELECT COALESCE(SUM(quantity * low_stock_threshold), 0) FROM items");
            rs = ps.executeQuery();
            if (rs.next()) {
                double val = rs.getDouble(1);
                if (val >= 1000) {
                    netValuationLabel.setText(String.format("$%.1fk", val / 1000));
                } else {
                    netValuationLabel.setText("$" + String.format("%.0f", val));
                }
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }
    }

    // Switches to the low stock items tab
    @FXML
    private void showLowStockTab() {
        lowStockSection.setVisible(true);
        lowStockSection.setManaged(true);
        damagedSection.setVisible(false);
        damagedSection.setManaged(false);
        categorySection.setVisible(false);
        categorySection.setManaged(false);

        tabLowStock.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #1565C0; -fx-font-size: 14px; -fx-font-weight: bold; -fx-border-color: transparent transparent #1565C0 transparent; -fx-border-width: 0 0 2 0; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        tabDamagedItems.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #6B7280; -fx-font-size: 14px; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        tabInventoryByCategory.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #6B7280; -fx-font-size: 14px; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        activeTab = "lowStock";
    }

    // Switches to the damaged items tab
    @FXML
    private void showDamagedTab() {
        damagedSection.setVisible(true);
        damagedSection.setManaged(true);
        lowStockSection.setVisible(false);
        lowStockSection.setManaged(false);
        categorySection.setVisible(false);
        categorySection.setManaged(false);

        tabDamagedItems.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #1565C0; -fx-font-size: 14px; -fx-font-weight: bold; -fx-border-color: transparent transparent #1565C0 transparent; -fx-border-width: 0 0 2 0; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        tabLowStock.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #6B7280; -fx-font-size: 14px; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        tabInventoryByCategory.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #6B7280; -fx-font-size: 14px; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        activeTab = "damaged";
    }

    // Switches to the inventory by category tab
    @FXML
    private void showCategoryTab() {
        categorySection.setVisible(true);
        categorySection.setManaged(true);
        lowStockSection.setVisible(false);
        lowStockSection.setManaged(false);
        damagedSection.setVisible(false);
        damagedSection.setManaged(false);

        tabInventoryByCategory.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #1565C0; -fx-font-size: 14px; -fx-font-weight: bold; -fx-border-color: transparent transparent #1565C0 transparent; -fx-border-width: 0 0 2 0; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        tabLowStock.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #6B7280; -fx-font-size: 14px; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        tabDamagedItems.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #6B7280; -fx-font-size: 14px; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 0 16 0 16;");
        activeTab = "category";
    }

    // Reloads all report data
    @FXML
    private void handleRefresh() {
        loadAllData();
    }

    // Generates and saves a PDF report to the user's home folder
    @FXML
    private void handleExportPdf() {
        String outputPath = System.getProperty("user.home") + java.io.File.separator + "OneDrive" + java.io.File.separator + "Desktop" + java.io.File.separator + "sims-report.pdf";
        try {
            ReportGenerator generator = new ReportGenerator(new java.io.File(outputPath));
            generator.generate();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Export Complete");
            alert.setHeaderText(null);
            alert.setContentText("PDF report saved to: " + outputPath);
            alert.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Export Failed");
            alert.setHeaderText(null);
            alert.setContentText("Failed to export: " + e.getMessage());
            alert.showAndWait();
        }
    }

    // Opens a dialog to mark an item as damaged
    @FXML
    private void handleLogDamage() {
        Stage dialog = new Stage();
        dialog.setTitle("Log New Damage");
        VBox vbox = new VBox(12);
        vbox.setStyle("-fx-padding: 20;");
        Label prompt = new Label("Enter item name to mark as damaged:");
        TextField nameField = new TextField();
        nameField.setPromptText("Item name");
        Button okBtn = new Button("Mark Damaged");
        Button cancelBtn = new Button("Cancel");
        HBox buttons = new HBox(10, okBtn, cancelBtn);
        vbox.getChildren().addAll(prompt, nameField, buttons);
        dialog.setScene(new Scene(vbox, 320, 160));
        okBtn.setOnAction(e -> {
            String itemName = nameField.getText().trim();
            if (!itemName.isEmpty()) {
                String sql = "UPDATE items SET item_condition = 'DAMAGED' WHERE item_name = ?";
                Connection conn = null;
                PreparedStatement ps = null;
                try {
                    conn = DatabaseConnection.getConnection();
                    ps = conn.prepareStatement(sql);
                    ps.setString(1, itemName);
                    int updated = ps.executeUpdate();
                    if (updated > 0) {
                        loadAllData();
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Item marked as damaged.");
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Not Found", "Item not found: " + itemName);
                    }
                } catch (java.sql.SQLException ex) {
                    ex.printStackTrace();
                } finally {
                    if (ps != null) { try { ps.close(); } catch (java.sql.SQLException ignored) {} }
                    if (conn != null) { try { conn.close(); } catch (java.sql.SQLException ignored) {} }
                }
            }
            dialog.close();
        });
        cancelBtn.setOnAction(e -> dialog.close());
        dialog.showAndWait();
    }

}