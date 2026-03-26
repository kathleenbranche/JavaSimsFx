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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Logger;

public class CategoriesController implements Initializable {

    private static final Logger logger = Logger.getLogger(CategoriesController.class.getName());

    @FXML private TextField txtNewCategory;
    @FXML private VBox      vboxCategories;
    @FXML private Label     lblTotalCategories;
    @FXML private Label     lblMostPopulated;

    static final ObservableList<Category> categories = FXCollections.observableArrayList();

    /** Loads all categories from the database. */
    static void loadFromDatabase() {
        categories.clear();
        try {
            DatabaseConnection dc = new DatabaseConnection();
            String query = "SELECT categoryid, name, description, icontext FROM tblcategory WHERE active = 1";
            dc.rst = dc.stat.executeQuery(query);
            while (dc.rst.next()) {
                categories.add(new Category(
                    dc.rst.getInt("categoryid"),
                    dc.rst.getString("name"),
                    dc.rst.getString("description") != null ? dc.rst.getString("description") : "",
                    dc.rst.getString("icontext") != null ? dc.rst.getString("icontext") : "\u25C6"
                ));
            }
        } catch (SQLException e) {
            logger.severe("Failed to load categories: " + e.getMessage());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        if (categories.isEmpty()) {
            loadFromDatabase();
        }
        refreshList();
        updateStats();
    }

    // --- List rendering ------------------------------------------------------

    private void refreshList() {
        vboxCategories.getChildren().clear();
        for (Category cat : categories) {
            vboxCategories.getChildren().add(buildRow(cat));
        }
    }

    private HBox buildRow(Category cat) {
        // Icon square
        StackPane iconBox = new StackPane();
        iconBox.setMinSize(42, 42);
        iconBox.setMaxSize(42, 42);
        iconBox.setStyle("-fx-background-color: #e8ecf4; -fx-background-radius: 6;");
        Label iconLabel = new Label(cat.getIconText());
        iconLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #3a5075;");
        iconBox.getChildren().add(iconLabel);

        // Name + count + description
        int count = countItemsInCategory(cat.getName());
        Label lblName = new Label(cat.getName() + " (" + count + ")");
        lblName.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1e2a3a;");
        Label lblDesc = new Label(cat.getDescription());
        lblDesc.setStyle("-fx-font-size: 12px; -fx-text-fill: #6b7a8d;");
        VBox info = new VBox(3, lblName, lblDesc);
        HBox.setHgrow(info, Priority.ALWAYS);

        // Edit button
        Button btnEdit = new Button("\u270F");
        btnEdit.setStyle("-fx-background-color: transparent; -fx-text-fill: #5a6a7a; -fx-font-size: 15px; -fx-cursor: hand; -fx-border-color: transparent; -fx-padding: 4 10 4 10;");
        btnEdit.setOnAction(e -> editCategory(cat));

        // Delete button
        Button btnDelete = new Button("\uD83D\uDDD1");
        btnDelete.setStyle("-fx-background-color: transparent; -fx-text-fill: #e74c3c; -fx-font-size: 14px; -fx-cursor: hand; -fx-border-color: transparent; -fx-padding: 4 10 4 10;");
        btnDelete.setOnAction(e -> deleteCategory(cat));

        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 14 16 14 16; -fx-background-color: white; -fx-border-color: transparent transparent #dde3ed transparent; -fx-border-width: 0 0 1 0;");
        row.getChildren().addAll(iconBox, info, btnEdit, btnDelete);
        return row;
    }

    private int countItemsInCategory(String catName) {
        return (int) InventoryController.masterData.stream()
            .filter(item -> item.getCategory().equalsIgnoreCase(catName))
            .count();
    }

    private void updateStats() {
        lblTotalCategories.setText(String.format("%02d", categories.size()));

        String mostPopulated = categories.stream()
            .max((a, b) -> countItemsInCategory(a.getName()) - countItemsInCategory(b.getName()))
            .map(Category::getName)
            .orElse("N/A");
        lblMostPopulated.setText(mostPopulated);
    }

    // --- Actions -------------------------------------------------------------

    @FXML
    private void addCategory(ActionEvent event) {
        String name = txtNewCategory.getText().trim();
        if (name.isEmpty()) {
            txtNewCategory.setStyle(
                "-fx-background-color: white; -fx-border-color: #e74c3c; -fx-border-width: 1; " +
                "-fx-background-radius: 6; -fx-border-radius: 6; -fx-font-size: 13px; -fx-padding: 0 12 0 12;");
            return;
        }
        boolean exists = categories.stream()
            .anyMatch(c -> c.getName().equalsIgnoreCase(name));
        if (exists) {
            showAlert(Alert.AlertType.WARNING, "Duplicate Category",
                "A category named \"" + name + "\" already exists.");
            return;
        }
        // Insert into database
        Category newCat = new Category(name, "No description provided.", "\u25C6");
        try {
            DatabaseConnection dc = new DatabaseConnection();
            dc.ps = dc.con.prepareStatement(
                "INSERT INTO tblcategory (name, description, icontext) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS);
            dc.ps.setString(1, name);
            dc.ps.setString(2, "No description provided.");
            dc.ps.setString(3, "\u25C6");
            dc.ps.executeUpdate();
            java.sql.ResultSet keys = dc.ps.getGeneratedKeys();
            if (keys.next()) {
                newCat.setCategoryId(keys.getInt(1));
            }
        } catch (SQLException e) {
            logger.severe("Failed to add category: " + e.getMessage());
        }
        categories.add(newCat);
        txtNewCategory.clear();
        txtNewCategory.setStyle(
            "-fx-background-color: white; -fx-border-color: #dde3ed; -fx-border-width: 1; " +
            "-fx-background-radius: 6; -fx-border-radius: 6; -fx-font-size: 13px; -fx-padding: 0 12 0 12;");
        refreshList();
        updateStats();
    }

    private void editCategory(Category cat) {
        TextInputDialog dialog = new TextInputDialog(cat.getName());
        dialog.setTitle("Edit Category");
        dialog.setHeaderText("Rename \"" + cat.getName() + "\"");
        dialog.setContentText("New name:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newName -> {
            String trimmed = newName.trim();
            if (!trimmed.isEmpty()) {
                // Update in database
                if (cat.getCategoryId() > 0) {
                    try {
                        DatabaseConnection dc = new DatabaseConnection();
                        dc.ps = dc.con.prepareStatement("UPDATE tblcategory SET name = ? WHERE categoryid = ?");
                        dc.ps.setString(1, trimmed);
                        dc.ps.setInt(2, cat.getCategoryId());
                        dc.ps.executeUpdate();
                    } catch (SQLException e) {
                        logger.severe("Failed to update category: " + e.getMessage());
                    }
                }
                cat.setName(trimmed);
                refreshList();
                updateStats();
            }
        });
    }

    private void deleteCategory(Category cat) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Category");
        confirm.setHeaderText("Delete \"" + cat.getName() + "\"?");
        confirm.setContentText(
            "Existing inventory items in this category will remain but will no longer match an active category.");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                // Delete from database
                if (cat.getCategoryId() > 0) {
                    try {
                        DatabaseConnection dc = new DatabaseConnection();
                        dc.ps = dc.con.prepareStatement("DELETE FROM tblcategory WHERE categoryid = ?");
                        dc.ps.setInt(1, cat.getCategoryId());
                        dc.ps.executeUpdate();
                    } catch (SQLException e) {
                        logger.severe("Failed to delete category: " + e.getMessage());
                    }
                }
                categories.remove(cat);
                refreshList();
                updateStats();
            }
        });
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

    @FXML private void navCategories(ActionEvent event) { /* already here */ }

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
}
