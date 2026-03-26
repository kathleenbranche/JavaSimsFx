package com.cts.javasimsfx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class LocationsController implements Initializable {

    // Column widths — shared by header row and every data row
    private static final double COL_LOCATION  = 240;
    private static final double COL_QUANTITY  = 110;
    private static final double COL_CONDITION = 160;
    private static final double COL_ACTION    = 110;
    // ITEM NAME fills the remaining width via HBox.hgrow = ALWAYS

    private static final Logger logger = Logger.getLogger(LocationsController.class.getName());

    @FXML private ComboBox<String> cmbSelectItem;
    @FXML private ComboBox<String> cmbTargetLocation;
    @FXML private VBox             vboxTable;
    @FXML private Label            lblTotalLocations;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        if (InventoryController.masterData.isEmpty()) {
            InventoryController.loadFromDatabase();
        }
        populateComboBoxes();
        buildLocationTable();
    }

    // --- Setup ---------------------------------------------------------------

    private void populateComboBoxes() {
        ObservableList<String> itemNames = FXCollections.observableArrayList();
        for (InventoryItem item : InventoryController.masterData) {
            itemNames.add(item.getItemName());
        }
        cmbSelectItem.setItems(itemNames);
        if (!itemNames.isEmpty()) cmbSelectItem.setValue(itemNames.get(0));

        // Load locations from database
        ObservableList<String> locations = FXCollections.observableArrayList();
        try {
            DatabaseConnection dc = new DatabaseConnection();
            dc.rst = dc.stat.executeQuery("SELECT name FROM tbllocation WHERE active = 1 ORDER BY name");
            while (dc.rst.next()) {
                locations.add(dc.rst.getString("name"));
            }
        } catch (SQLException e) {
            logger.severe("Failed to load locations: " + e.getMessage());
            // Fallback to deriving from inventory data
            locations.addAll(
                InventoryController.masterData.stream()
                    .map(InventoryItem::getLocation)
                    .distinct()
                    .sorted()
                    .collect(Collectors.toList())
            );
        }
        cmbTargetLocation.setItems(locations);
        if (!locations.isEmpty()) cmbTargetLocation.setValue(locations.get(0));
    }

    // --- Table building ------------------------------------------------------

    private void buildLocationTable() {
        vboxTable.getChildren().clear();
        vboxTable.getChildren().add(buildColumnHeader());

        List<String> sortedLocations = InventoryController.masterData.stream()
            .map(InventoryItem::getLocation)
            .distinct()
            .sorted()
            .collect(Collectors.toList());

        for (String loc : sortedLocations) {
            List<InventoryItem> items = InventoryController.masterData.stream()
                .filter(item -> item.getLocation().equals(loc))
                .collect(Collectors.toList());
            vboxTable.getChildren().add(buildLocationHeader(loc, items.size()));
            for (InventoryItem item : items) {
                vboxTable.getChildren().add(buildItemRow(item));
            }
        }

        lblTotalLocations.setText(String.valueOf(sortedLocations.size()));
    }

    private HBox buildColumnHeader() {
        String hStyle = "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #8a9ab0;";

        Label hLoc  = new Label("LOCATION");
        hLoc.setMinWidth(COL_LOCATION);
        hLoc.setMaxWidth(COL_LOCATION);
        hLoc.setStyle(hStyle + " -fx-padding: 0 0 0 16;");

        Label hName = new Label("ITEM NAME");
        HBox.setHgrow(hName, Priority.ALWAYS);
        hName.setStyle(hStyle);

        Label hQty  = new Label("QUANTITY");
        hQty.setMinWidth(COL_QUANTITY);
        hQty.setMaxWidth(COL_QUANTITY);
        hQty.setAlignment(Pos.CENTER);
        hQty.setStyle(hStyle);

        Label hCond = new Label("CONDITION");
        hCond.setMinWidth(COL_CONDITION);
        hCond.setMaxWidth(COL_CONDITION);
        hCond.setAlignment(Pos.CENTER);
        hCond.setStyle(hStyle);

        Label hAct  = new Label("ACTION");
        hAct.setMinWidth(COL_ACTION);
        hAct.setMaxWidth(COL_ACTION);
        hAct.setAlignment(Pos.CENTER);
        hAct.setStyle(hStyle);

        HBox header = new HBox(0);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #f8fafc; -fx-padding: 10 16 10 0; " +
                        "-fx-border-color: transparent transparent #dde3ed transparent; -fx-border-width: 0 0 1 0;");
        header.getChildren().addAll(hLoc, hName, hQty, hCond, hAct);
        return header;
    }

    private HBox buildLocationHeader(String location, int count) {
        Label iconLabel = new Label(getLocationIcon(location));
        iconLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #5a6a7a;");

        Label nameLabel = new Label(location + " \u2014 " + count + (count == 1 ? " item" : " items"));
        nameLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #3a5075;");

        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: #eef2f8; -fx-padding: 10 16 10 16; " +
                     "-fx-border-color: transparent transparent #dde3ed transparent; -fx-border-width: 0 0 1 0;");
        row.getChildren().addAll(iconLabel, nameLabel);
        return row;
    }

    private HBox buildItemRow(InventoryItem item) {
        Label lblDash = new Label("\u2014");
        lblDash.setMinWidth(COL_LOCATION);
        lblDash.setMaxWidth(COL_LOCATION);
        lblDash.setStyle("-fx-font-size: 13px; -fx-text-fill: #aab4c4; -fx-padding: 0 0 0 16;");

        Label lblName = new Label(item.getItemName());
        HBox.setHgrow(lblName, Priority.ALWAYS);
        lblName.setStyle("-fx-font-size: 13px; -fx-text-fill: #2c3e50;");

        Label lblQty = new Label(String.format("%02d", item.getQuantity()));
        lblQty.setMinWidth(COL_QUANTITY);
        lblQty.setMaxWidth(COL_QUANTITY);
        lblQty.setAlignment(Pos.CENTER);
        lblQty.setStyle("-fx-font-size: 13px; -fx-text-fill: #2c3e50;");

        Label badge = new Label(item.getCondition());
        badge.setMinWidth(COL_CONDITION);
        badge.setMaxWidth(COL_CONDITION);
        badge.setAlignment(Pos.CENTER);
        badge.setStyle(conditionBadgeStyle(item.getCondition()));

        Button btnManage = new Button("Manage");
        btnManage.setMinWidth(COL_ACTION);
        btnManage.setMaxWidth(COL_ACTION);
        btnManage.setAlignment(Pos.CENTER);
        btnManage.setStyle("-fx-background-color: transparent; -fx-text-fill: #3a6ea5; -fx-font-size: 13px; " +
                           "-fx-cursor: hand; -fx-border-color: transparent; -fx-font-weight: bold;");
        btnManage.setOnAction(e -> manageItem(item));

        HBox row = new HBox(0);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: white; -fx-padding: 12 16 12 0; " +
                     "-fx-border-color: transparent transparent #dde3ed transparent; -fx-border-width: 0 0 1 0;");
        row.getChildren().addAll(lblDash, lblName, lblQty, badge, btnManage);
        return row;
    }

    // --- Styling helpers -----------------------------------------------------

    private String conditionBadgeStyle(String condition) {
        if (condition == null) return inStockStyle();
        switch (condition) {
            case "FAIR":
                return "-fx-background-color: #e8ecf1; -fx-text-fill: #5a6a7a; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 4;";
            case "LOW STOCK":
                return "-fx-background-color: #ffe5e5; -fx-text-fill: #e74c3c; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 4;";
            case "OUT OF STOCK":
                return "-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 4;";
            default:
                return inStockStyle();
        }
    }

    private String inStockStyle() {
        return "-fx-background-color: #dde8f5; -fx-text-fill: #3a6ea5; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 4;";
    }

    private String getLocationIcon(String location) {
        if (location == null) return "\u25C6";
        String l = location.toLowerCase();
        if (l.contains("science") || l.contains("lab")) return "\u2697";
        if (l.contains("library"))                       return "\u2261";
        if (l.contains("gym"))                           return "\u25CE";
        if (l.contains("server") || l.contains("it storage")) return "\u2328";
        if (l.contains("music"))                         return "\u266B";
        if (l.contains("art"))                           return "\u266A";
        if (l.contains("math"))                          return "\u2211";
        if (l.contains("geo"))                           return "\u25CB";
        if (l.contains("class"))                         return "\u25A1";
        if (l.contains("storage") || l.contains("store") || l.contains("closet") || l.contains("archive")) return "\u25A3";
        return "\u25C6";
    }

    // --- Actions -------------------------------------------------------------

    @FXML
    private void assignAsset(ActionEvent event) {
        String selectedItemName = cmbSelectItem.getValue();
        String targetLocation   = cmbTargetLocation.getValue();

        if (selectedItemName == null || targetLocation == null) {
            showAlert(Alert.AlertType.WARNING, "Assign Asset",
                "Please select both an item and a target location.");
            return;
        }

        InventoryController.masterData.stream()
            .filter(item -> item.getItemName().equals(selectedItemName))
            .findFirst()
            .ifPresent(item -> {
                item.setLocation(targetLocation);
                // Update location in database
                if (item.getItemId() > 0) {
                    try {
                        DatabaseConnection dc = new DatabaseConnection();
                        dc.ps = dc.con.prepareStatement(
                            "UPDATE tblinventory SET locationid = (SELECT locationid FROM tbllocation WHERE name = ?) WHERE itemid = ?");
                        dc.ps.setString(1, targetLocation);
                        dc.ps.setInt(2, item.getItemId());
                        dc.ps.executeUpdate();
                    } catch (SQLException e) {
                        logger.severe("Failed to update item location: " + e.getMessage());
                    }
                }
                buildLocationTable();
            });
    }

    private void manageItem(InventoryItem item) {
        AddEditItemController.itemToEdit = item;
        try {
            new JavaSimsFxApp().changeScene("add-edit-item-view.fxml", 1220, 850);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(content);
        a.showAndWait();
    }

    // --- Navigation ----------------------------------------------------------

    @FXML private void navDashboard(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("dashboard-view.fxml", 1220, 850);
    }

    @FXML private void navInventory(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("inventory-view.fxml", 1220, 850);
    }

    @FXML private void navCategories(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("categories-view.fxml", 1220, 850);
    }

    @FXML private void navLocations(ActionEvent event) { /* already here */ }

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
}
