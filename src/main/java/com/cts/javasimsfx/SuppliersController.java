package com.cts.javasimsfx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.io.IOException;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class SuppliersController implements Initializable {

    private static final Logger logger = Logger.getLogger(SuppliersController.class.getName());

    // Column widths for supplier list table
    private static final double COL_NAME  = 200;
    private static final double COL_PHONE = 160;
    // EMAIL fills remaining width via hgrow = ALWAYS

    @FXML private VBox  vboxSupplierList;
    @FXML private Label lblCompanyName;
    @FXML private Label lblPhone;
    @FXML private Label lblEmail;
    @FXML private Label lblAddress;
    @FXML private Label lblItemsActive;
    @FXML private VBox  vboxItemsSupplied;

    static final ObservableList<Supplier> suppliers = FXCollections.observableArrayList();

    private Supplier selectedSupplier = null;

    /** Loads all suppliers from the database. */
    static void loadFromDatabase() {
        suppliers.clear();
        try {
            DatabaseConnection dc = new DatabaseConnection();
            String query = "SELECT supplierid, name, phone, email, address FROM tblsupplier WHERE active = 1";
            dc.rst = dc.stat.executeQuery(query);
            while (dc.rst.next()) {
                suppliers.add(new Supplier(
                    dc.rst.getInt("supplierid"),
                    dc.rst.getString("name"),
                    dc.rst.getString("phone") != null ? dc.rst.getString("phone") : "",
                    dc.rst.getString("email") != null ? dc.rst.getString("email") : "",
                    dc.rst.getString("address") != null ? dc.rst.getString("address") : ""
                ));
            }
        } catch (SQLException e) {
            logger.severe("Failed to load suppliers: " + e.getMessage());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        if (suppliers.isEmpty()) {
            loadFromDatabase();
        }
        if (!suppliers.isEmpty()) {
            selectedSupplier = suppliers.get(0);
        }
        buildSupplierList();
        updateDetailPanel();
    }

    // --- List rendering ------------------------------------------------------

    private void buildSupplierList() {
        vboxSupplierList.getChildren().clear();
        vboxSupplierList.getChildren().add(buildListHeader());
        for (Supplier s : suppliers) {
            boolean sel = (selectedSupplier != null && selectedSupplier.getName().equals(s.getName()));
            vboxSupplierList.getChildren().add(buildSupplierRow(s, sel));
        }
    }

    private HBox buildListHeader() {
        String hs = "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #8a9ab0;";
        Label hName  = fixed("NAME",  COL_NAME,  hs);
        Label hPhone = fixed("PHONE", COL_PHONE, hs);
        Label hEmail = new Label("EMAIL");
        HBox.setHgrow(hEmail, Priority.ALWAYS);
        hEmail.setStyle(hs);

        HBox header = new HBox(0, hName, hPhone, hEmail);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #f8fafc; -fx-padding: 10 16 10 16; " +
                        "-fx-border-color: transparent transparent #dde3ed transparent; -fx-border-width: 0 0 1 0;");
        return header;
    }

    private HBox buildSupplierRow(Supplier s, boolean selected) {
        String nameStyle  = selected
            ? "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1e2a3a;"
            : "-fx-font-size: 13px; -fx-text-fill: #2c3e50;";
        String otherStyle = "-fx-font-size: 13px; -fx-text-fill: #5a6a7a;";
        String emailStyle = "-fx-font-size: 12px; -fx-text-fill: #3a6ea5;";

        Label lName  = fixed(s.getName(),  COL_NAME,  nameStyle);
        lName.setWrapText(true);
        Label lPhone = fixed(s.getPhone(), COL_PHONE, otherStyle);

        Label lEmail = new Label(s.getEmail());
        HBox.setHgrow(lEmail, Priority.ALWAYS);
        lEmail.setStyle(emailStyle);

        HBox row = new HBox(0, lName, lPhone, lEmail);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setCursor(Cursor.HAND);

        if (selected) {
            row.setStyle("-fx-background-color: #e8f0fb; " +
                         "-fx-border-color: transparent transparent #dde3ed #1e3a5f; " +
                         "-fx-border-width: 0 0 1 3; -fx-padding: 12 16 12 13;");
        } else {
            row.setStyle("-fx-background-color: white; " +
                         "-fx-border-color: transparent transparent #dde3ed transparent; " +
                         "-fx-border-width: 0 0 1 0; -fx-padding: 12 16 12 16;");
            row.setOnMouseEntered(e -> row.setStyle("-fx-background-color: #f8fafc; " +
                         "-fx-border-color: transparent transparent #dde3ed transparent; " +
                         "-fx-border-width: 0 0 1 0; -fx-padding: 12 16 12 16;"));
            row.setOnMouseExited(e -> row.setStyle("-fx-background-color: white; " +
                         "-fx-border-color: transparent transparent #dde3ed transparent; " +
                         "-fx-border-width: 0 0 1 0; -fx-padding: 12 16 12 16;"));
        }

        row.setOnMouseClicked(e -> {
            selectedSupplier = s;
            buildSupplierList();
            updateDetailPanel();
        });
        return row;
    }

    // --- Detail panel --------------------------------------------------------

    private void updateDetailPanel() {
        if (selectedSupplier == null) {
            lblCompanyName.setText("");
            lblPhone.setText("");
            lblEmail.setText("");
            lblAddress.setText("");
            lblItemsActive.setText("");
            vboxItemsSupplied.getChildren().clear();
            return;
        }
        lblCompanyName.setText(selectedSupplier.getName());
        lblPhone.setText(selectedSupplier.getPhone());
        lblEmail.setText(selectedSupplier.getEmail());
        lblAddress.setText(selectedSupplier.getAddress());
        buildItemsSupplied();
    }

    private void buildItemsSupplied() {
        vboxItemsSupplied.getChildren().clear();

        List<InventoryItem> items = InventoryController.masterData.stream()
            .filter(i -> i.getSupplier().equals(selectedSupplier.getName()))
            .collect(Collectors.toList());

        int shown = Math.min(items.size(), 4);
        lblItemsActive.setText(items.size() + " Item" + (items.size() == 1 ? "" : "s") + " Active");

        for (int i = 0; i < shown; i++) {
            vboxItemsSupplied.getChildren().add(buildSuppliedRow(items.get(i)));
        }
        if (items.size() > shown) {
            Label more = new Label("+ " + (items.size() - shown) + " more items");
            more.setStyle("-fx-font-size: 12px; -fx-text-fill: #3a6ea5; " +
                          "-fx-padding: 8 14 8 14; -fx-border-color: transparent transparent transparent transparent;");
            vboxItemsSupplied.getChildren().add(more);
        }
        if (items.isEmpty()) {
            Label empty = new Label("No inventory items linked to this supplier.");
            empty.setStyle("-fx-font-size: 12px; -fx-text-fill: #8a9ab0; -fx-padding: 12 14 12 14;");
            vboxItemsSupplied.getChildren().add(empty);
        }
    }

    private HBox buildSuppliedRow(InventoryItem item) {
        StackPane iconBox = new StackPane();
        iconBox.setMinSize(38, 38);
        iconBox.setMaxSize(38, 38);
        iconBox.setStyle("-fx-background-color: #2d3f55; -fx-background-radius: 5;");
        Label icon = new Label(getCategoryIcon(item.getCategory()));
        icon.setStyle("-fx-font-size: 13px; -fx-text-fill: #aab4c4;");
        iconBox.getChildren().add(icon);

        Label lName = new Label(item.getItemName());
        lName.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1e2a3a;");
        Label lCat  = new Label(item.getCategory());
        lCat.setStyle("-fx-font-size: 11px; -fx-text-fill: #8a9ab0;");

        VBox info = new VBox(2, lName, lCat);
        HBox.setHgrow(info, Priority.ALWAYS);

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 10 14 10 14; -fx-border-color: transparent transparent #dde3ed transparent; " +
                     "-fx-border-width: 0 0 1 0;");
        row.getChildren().addAll(iconBox, info);
        return row;
    }

    private String getCategoryIcon(String cat) {
        if (cat == null) return "\u25C6";
        switch (cat) {
            case "ICT":         return "\u2328";
            case "Furniture":   return "\u2302";
            case "Stationery":  return "\u270E";
            case "Laboratory":  return "\u2697";
            case "Mathematics": return "\u2211";
            case "Sports":      return "\u25CE";
            case "Arts":        return "\u266A";
            case "Geography":   return "\u25CB";
            case "Library":     return "\u2261";
            case "Safety":      return "\u2295";
            default:            return "\u25C6";
        }
    }

    // --- Actions -------------------------------------------------------------

    @FXML
    private void addSupplier(ActionEvent event) {
        showSupplierDialog(null).ifPresent(s -> {
            // Insert into database
            try {
                DatabaseConnection dc = new DatabaseConnection();
                dc.ps = dc.con.prepareStatement(
                    "INSERT INTO tblsupplier (name, phone, email, address) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
                dc.ps.setString(1, s.getName());
                dc.ps.setString(2, s.getPhone());
                dc.ps.setString(3, s.getEmail());
                dc.ps.setString(4, s.getAddress());
                dc.ps.executeUpdate();
                ResultSet keys = dc.ps.getGeneratedKeys();
                if (keys.next()) {
                    s.setSupplierId(keys.getInt(1));
                }
            } catch (SQLException e) {
                logger.severe("Failed to add supplier: " + e.getMessage());
            }
            suppliers.add(s);
            selectedSupplier = s;
            buildSupplierList();
            updateDetailPanel();
        });
    }

    @FXML
    private void editSupplier(ActionEvent event) {
        if (selectedSupplier == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a supplier to edit.");
            return;
        }
        showSupplierDialog(selectedSupplier).ifPresent(updated -> {
            selectedSupplier.setName(updated.getName());
            selectedSupplier.setPhone(updated.getPhone());
            selectedSupplier.setEmail(updated.getEmail());
            selectedSupplier.setAddress(updated.getAddress());
            // Update in database
            if (selectedSupplier.getSupplierId() > 0) {
                try {
                    DatabaseConnection dc = new DatabaseConnection();
                    dc.ps = dc.con.prepareStatement(
                        "UPDATE tblsupplier SET name = ?, phone = ?, email = ?, address = ? WHERE supplierid = ?");
                    dc.ps.setString(1, selectedSupplier.getName());
                    dc.ps.setString(2, selectedSupplier.getPhone());
                    dc.ps.setString(3, selectedSupplier.getEmail());
                    dc.ps.setString(4, selectedSupplier.getAddress());
                    dc.ps.setInt(5, selectedSupplier.getSupplierId());
                    dc.ps.executeUpdate();
                } catch (SQLException e) {
                    logger.severe("Failed to update supplier: " + e.getMessage());
                }
            }
            buildSupplierList();
            updateDetailPanel();
        });
    }

    @FXML
    private void deleteSupplier(ActionEvent event) {
        if (selectedSupplier == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a supplier to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Supplier");
        confirm.setHeaderText("Delete \"" + selectedSupplier.getName() + "\"?");
        confirm.setContentText("This supplier's contact details will be permanently removed.");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                // Delete from database
                if (selectedSupplier.getSupplierId() > 0) {
                    try {
                        DatabaseConnection dc = new DatabaseConnection();
                        dc.ps = dc.con.prepareStatement("DELETE FROM tblsupplier WHERE supplierid = ?");
                        dc.ps.setInt(1, selectedSupplier.getSupplierId());
                        dc.ps.executeUpdate();
                    } catch (SQLException e) {
                        logger.severe("Failed to delete supplier: " + e.getMessage());
                    }
                }
                suppliers.remove(selectedSupplier);
                selectedSupplier = suppliers.isEmpty() ? null : suppliers.get(0);
                buildSupplierList();
                updateDetailPanel();
            }
        });
    }

    @FXML
    private void createPurchaseOrder(ActionEvent event) {
        String name = selectedSupplier != null ? selectedSupplier.getName() : "—";
        showAlert(Alert.AlertType.INFORMATION, "Purchase Order",
            "A purchase order for " + name + " will be available in the next release.");
    }

    // --- Dialog --------------------------------------------------------------

    private Optional<Supplier> showSupplierDialog(Supplier existing) {
        Dialog<Supplier> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Supplier" : "Edit Supplier");
        dialog.setHeaderText(existing == null ? "Enter supplier contact details." :
            "Edit details for \"" + existing.getName() + "\".");

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16, 20, 10, 10));

        TextField fName    = tf(existing != null ? existing.getName()    : "", "Company name");
        TextField fPhone   = tf(existing != null ? existing.getPhone()   : "", "+1 (555) 000-0000");
        TextField fEmail   = tf(existing != null ? existing.getEmail()   : "", "email@company.com");
        TextField fAddress = tf(existing != null ? existing.getAddress() : "", "Street, City, State ZIP");

        grid.addRow(0, new Label("Name:"),    fName);
        grid.addRow(1, new Label("Phone:"),   fPhone);
        grid.addRow(2, new Label("Email:"),   fEmail);
        grid.addRow(3, new Label("Address:"), fAddress);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(400);

        dialog.setResultConverter(btn -> {
            if (btn != saveBtn) return null;
            String name = fName.getText().trim();
            if (name.isEmpty()) return null;
            return new Supplier(name, fPhone.getText().trim(),
                                fEmail.getText().trim(), fAddress.getText().trim());
        });

        return dialog.showAndWait();
    }

    // --- Helpers -------------------------------------------------------------

    private Label fixed(String text, double width, String style) {
        Label l = new Label(text);
        l.setMinWidth(width);
        l.setMaxWidth(width);
        l.setStyle(style);
        return l;
    }

    private TextField tf(String value, String prompt) {
        TextField tf = new TextField(value);
        tf.setPromptText(prompt);
        tf.setPrefWidth(240);
        return tf;
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(content);
        a.showAndWait();
    }

    // --- Navigation ----------------------------------------------------------

    @FXML private void navSuppliers(ActionEvent event) { /* already here */ }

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
    @FXML private void navReports(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("reports-view.fxml", 1220, 850);
    }
    @FXML private void navSettings(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("settings-view.fxml", 1220, 850);
    }
    @FXML private void logout(ActionEvent event) throws IOException {
        new JavaSimsFxApp().changeScene("login-view.fxml", 1100, 750);
    }
}
