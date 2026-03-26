package com.cts.javasimsfx;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

public class ReportsController implements Initializable {

    // Column widths — Low Stock & Damaged tables
    private static final double RC_CATEGORY = 180;
    private static final double RC_QUANTITY = 130;
    private static final double RC_LOCATION = 200;
    private static final double RC_STATUS   = 130;

    // Column widths — Inventory by Category table
    private static final double CC_CATEGORY  = 220;
    private static final double CC_ITEMS     = 130;
    private static final double CC_QTY       = 130;
    private static final double CC_LOWSTOCK  = 160;

    private enum Tab { LOW_STOCK, DAMAGED, CATEGORY }
    private Tab activeTab = Tab.LOW_STOCK;

    @FXML private Button btnTabLowStock;
    @FXML private Button btnTabDamaged;
    @FXML private Button btnTabCategory;
    @FXML private HBox   hboxAlert;
    @FXML private Label  lblAlertText;
    @FXML private VBox   vboxContent;
    @FXML private HBox   hboxChart;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        updateTabLabels();
        showLowStock(null);
        buildBarChart();
    }

    // --- Tab switching -------------------------------------------------------

    @FXML
    private void showLowStock(ActionEvent event) {
        activeTab = Tab.LOW_STOCK;
        setActiveTab(btnTabLowStock);

        List<InventoryItem> items = InventoryController.masterData.stream()
            .filter(i -> i.getCondition().equals("LOW STOCK") || i.getCondition().equals("OUT OF STOCK"))
            .collect(Collectors.toList());

        showAlert(items.isEmpty() ? null :
            items.size() + " item" + (items.size() == 1 ? " is" : "s are") +
            " below the stock threshold and require immediate procurement.");

        buildStockTable(items);
    }

    @FXML
    private void showDamaged(ActionEvent event) {
        activeTab = Tab.DAMAGED;
        setActiveTab(btnTabDamaged);

        List<InventoryItem> items = InventoryController.masterData.stream()
            .filter(i -> i.getCondition().equals("FAIR"))
            .collect(Collectors.toList());

        showAlert(items.isEmpty() ? null :
            items.size() + " item" + (items.size() == 1 ? " is" : "s are") +
            " reported as damaged or in fair condition and require review.");

        buildStockTable(items);
    }

    @FXML
    private void showByCategory(ActionEvent event) {
        activeTab = Tab.CATEGORY;
        setActiveTab(btnTabCategory);
        showAlert(null);
        buildCategoryTable();
    }

    private void setActiveTab(Button active) {
        String on  = "-fx-background-color: transparent; -fx-text-fill: #1e2a3a; -fx-font-weight: bold; " +
                     "-fx-font-size: 14px; -fx-border-color: transparent transparent #1e2a3a transparent; " +
                     "-fx-border-width: 0 0 3 0; -fx-padding: 10 20 10 0; -fx-cursor: hand;";
        String off = "-fx-background-color: transparent; -fx-text-fill: #8a9ab0; -fx-font-size: 14px; " +
                     "-fx-border-color: transparent; -fx-padding: 10 20 10 20; -fx-cursor: hand;";
        btnTabLowStock.setStyle(off);
        btnTabDamaged .setStyle(off);
        btnTabCategory.setStyle(off);
        active.setStyle(on);
    }

    private void showAlert(String message) {
        if (message == null) {
            hboxAlert.setVisible(false);
            hboxAlert.setManaged(false);
        } else {
            lblAlertText.setText(message);
            hboxAlert.setVisible(true);
            hboxAlert.setManaged(true);
        }
    }

    private void updateTabLabels() {
        long lowCount = InventoryController.masterData.stream()
            .filter(i -> i.getCondition().equals("LOW STOCK") || i.getCondition().equals("OUT OF STOCK"))
            .count();
        long damCount = InventoryController.masterData.stream()
            .filter(i -> i.getCondition().equals("FAIR"))
            .count();
        btnTabLowStock.setText("Low Stock (" + lowCount + ")");
        btnTabDamaged .setText("Damaged Items (" + damCount + ")");
    }

    // --- Stock / Damaged table -----------------------------------------------

    private void buildStockTable(List<InventoryItem> items) {
        vboxContent.getChildren().clear();
        vboxContent.getChildren().add(buildStockHeader());
        for (InventoryItem item : items) {
            vboxContent.getChildren().add(buildStockRow(item));
        }
        if (items.isEmpty()) {
            Label empty = new Label("No items to display for this report.");
            empty.setStyle("-fx-font-size: 13px; -fx-text-fill: #8a9ab0; -fx-padding: 20 16 20 16;");
            vboxContent.getChildren().add(empty);
        }
    }

    private HBox buildStockHeader() {
        String hs = "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #8a9ab0;";
        Label hName = new Label("ITEM NAME");
        HBox.setHgrow(hName, Priority.ALWAYS);
        hName.setStyle(hs);
        Label hCat  = fixed("CATEGORY", RC_CATEGORY, hs);
        Label hQty  = fixed("QUANTITY",  RC_QUANTITY, hs);
        Label hLoc  = fixed("LOCATION",  RC_LOCATION, hs);
        Label hStat = fixed("STATUS",    RC_STATUS,   hs);
        hStat.setAlignment(Pos.CENTER);

        HBox row = new HBox(0, hName, hCat, hQty, hLoc, hStat);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: #f8fafc; -fx-padding: 10 16 10 16; " +
                     "-fx-border-color: transparent transparent #dde3ed transparent; -fx-border-width: 0 0 1 0;");
        return row;
    }

    private HBox buildStockRow(InventoryItem item) {
        Label lName = new Label(item.getItemName());
        HBox.setHgrow(lName, Priority.ALWAYS);
        lName.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1e2a3a;");

        Label lCat  = fixed(item.getCategory(), RC_CATEGORY, "-fx-font-size: 13px; -fx-text-fill: #5a6a7a;");
        Label lQty  = fixed(String.valueOf(item.getQuantity()), RC_QUANTITY, "-fx-font-size: 13px; -fx-text-fill: #2c3e50;");
        Label lLoc  = fixed(item.getLocation(), RC_LOCATION,  "-fx-font-size: 13px; -fx-text-fill: #5a6a7a;");

        Label lStat = new Label(mapStatus(item.getCondition()));
        lStat.setMinWidth(RC_STATUS);
        lStat.setMaxWidth(RC_STATUS);
        lStat.setAlignment(Pos.CENTER);
        lStat.setStyle(statusBadgeStyle(item.getCondition()));

        HBox row = new HBox(0, lName, lCat, lQty, lLoc, lStat);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: white; -fx-padding: 14 16 14 16; " +
                     "-fx-border-color: transparent transparent #dde3ed transparent; -fx-border-width: 0 0 1 0;");
        return row;
    }

    // --- Category summary table ----------------------------------------------

    private void buildCategoryTable() {
        vboxContent.getChildren().clear();
        vboxContent.getChildren().add(buildCategoryHeader());

        Map<String, List<InventoryItem>> grouped = InventoryController.masterData.stream()
            .collect(Collectors.groupingBy(InventoryItem::getCategory));

        List<String> cats = new ArrayList<>(grouped.keySet());
        Collections.sort(cats);

        for (String cat : cats) {
            vboxContent.getChildren().add(buildCategoryRow(cat, grouped.get(cat)));
        }
    }

    private HBox buildCategoryHeader() {
        String hs = "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #8a9ab0;";
        Label hCat  = fixed("CATEGORY",       CC_CATEGORY, hs);
        Label hItm  = fixed("ITEMS",           CC_ITEMS,    hs);
        Label hQty  = fixed("TOTAL QTY",       CC_QTY,      hs);
        Label hLow  = fixed("LOW / CRITICAL",  CC_LOWSTOCK, hs);
        Label hStat = new Label("STATUS");
        HBox.setHgrow(hStat, Priority.ALWAYS);
        hStat.setStyle(hs);

        HBox row = new HBox(0, hCat, hItm, hQty, hLow, hStat);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: #f8fafc; -fx-padding: 10 16 10 16; " +
                     "-fx-border-color: transparent transparent #dde3ed transparent; -fx-border-width: 0 0 1 0;");
        return row;
    }

    private HBox buildCategoryRow(String category, List<InventoryItem> items) {
        int totalItems = items.size();
        int totalQty   = items.stream().mapToInt(InventoryItem::getQuantity).sum();
        long critical  = items.stream()
            .filter(i -> i.getCondition().equals("LOW STOCK") || i.getCondition().equals("OUT OF STOCK"))
            .count();

        Label lCat  = fixed(category,                    CC_CATEGORY,
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1e2a3a;");
        Label lItm  = fixed(String.valueOf(totalItems),  CC_ITEMS,
            "-fx-font-size: 13px; -fx-text-fill: #2c3e50;");
        Label lQty  = fixed(String.valueOf(totalQty),    CC_QTY,
            "-fx-font-size: 13px; -fx-text-fill: #2c3e50;");
        Label lLow  = fixed(String.valueOf(critical),    CC_LOWSTOCK,
            critical > 0 ? "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;"
                         : "-fx-font-size: 13px; -fx-text-fill: #2c3e50;");

        Label lStat = new Label(critical > 0 ? "ACTION NEEDED" : "HEALTHY");
        HBox.setHgrow(lStat, Priority.ALWAYS);
        lStat.setStyle(critical > 0
            ? "-fx-background-color: #ffe5e5; -fx-text-fill: #e74c3c; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 10 3 10; -fx-background-radius: 4;"
            : "-fx-background-color: #e6f9ef; -fx-text-fill: #27ae60; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 10 3 10; -fx-background-radius: 4;");

        HBox row = new HBox(0, lCat, lItm, lQty, lLow, lStat);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: white; -fx-padding: 14 16 14 16; " +
                     "-fx-border-color: transparent transparent #dde3ed transparent; -fx-border-width: 0 0 1 0;");
        return row;
    }

    // --- Bar chart -----------------------------------------------------------

    private void buildBarChart() {
        hboxChart.getChildren().clear();

        Map<String, Long> counts = InventoryController.masterData.stream()
            .collect(Collectors.groupingBy(InventoryItem::getCategory, Collectors.counting()));

        long maxCount = counts.values().stream().mapToLong(Long::longValue).max().orElse(1);

        List<Map.Entry<String, Long>> entries = new ArrayList<>(counts.entrySet());
        entries.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        if (entries.size() > 8) entries = entries.subList(0, 8);

        for (Map.Entry<String, Long> entry : entries) {
            double ratio  = (double) entry.getValue() / maxCount;
            double height = Math.max(8, 80 * ratio);

            Region bar = new Region();
            bar.setPrefWidth(44);
            bar.setPrefHeight(height);
            bar.setStyle("-fx-background-color: #1e3a5f; -fx-background-radius: 3 3 0 0;");

            VBox wrapper = new VBox(bar);
            wrapper.setAlignment(Pos.BOTTOM_CENTER);
            wrapper.setPrefHeight(90);
            wrapper.setPrefWidth(50);
            hboxChart.getChildren().add(wrapper);
        }
    }

    // --- Helpers -------------------------------------------------------------

    /** Creates a Label with fixed min/max width. */
    private Label fixed(String text, double width, String style) {
        Label l = new Label(text);
        l.setMinWidth(width);
        l.setMaxWidth(width);
        l.setStyle(style);
        return l;
    }

    private String mapStatus(String condition) {
        switch (condition) {
            case "OUT OF STOCK": return "CRITICAL";
            case "LOW STOCK":    return "LOW STOCK";
            case "FAIR":         return "DAMAGED";
            default:             return condition;
        }
    }

    private String statusBadgeStyle(String condition) {
        switch (condition) {
            case "OUT OF STOCK":
                return "-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 10 3 10; -fx-background-radius: 4;";
            case "LOW STOCK":
                return "-fx-background-color: #ffe5e5; -fx-text-fill: #e74c3c; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 10 3 10; -fx-background-radius: 4;";
            case "FAIR":
                return "-fx-background-color: #fff3e0; -fx-text-fill: #e67e22; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 10 3 10; -fx-background-radius: 4;";
            default:
                return "-fx-background-color: #e8ecf1; -fx-text-fill: #5a6a7a; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 10 3 10; -fx-background-radius: 4;";
        }
    }

    // --- Toolbar actions -----------------------------------------------------

    @FXML
    private void refreshData(ActionEvent event) {
        updateTabLabels();
        switch (activeTab) {
            case LOW_STOCK: showLowStock(null);    break;
            case DAMAGED:   showDamaged(null);     break;
            case CATEGORY:  showByCategory(null);  break;
        }
        buildBarChart();
    }

    @FXML
    private void exportToCsv(ActionEvent event) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Export to CSV");
        a.setHeaderText(null);
        a.setContentText("CSV export will be available in the next release.");
        a.showAndWait();
    }

    // --- Navigation ----------------------------------------------------------

    @FXML private void navOverview(ActionEvent event)  { /* placeholder */ }
    @FXML private void navAuditLog(ActionEvent event)  { /* placeholder */ }
    @FXML private void navReports(ActionEvent event)   { /* already here */ }

    @FXML private void navDashboard(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("dashboard-view.fxml", 1220, 850);
    }
    @FXML private void navInventory(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("inventory-view.fxml", 1220, 850);
    }
    @FXML private void navCategories(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("categories-view.fxml", 1220, 850);
    }
    @FXML private void navLocations(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("locations-view.fxml", 1220, 850);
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
}
