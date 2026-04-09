package com.cts.javasimsfx;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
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

    private static final String TAB_ACTIVE_STYLE =
            "-fx-background-color: transparent; -fx-text-fill: #1565C0; -fx-font-size: 14px; -fx-font-weight: bold; -fx-border-color: transparent transparent #1565C0 transparent; -fx-border-width: 0 0 2 0; -fx-cursor: hand; -fx-padding: 0 16 0 16;";
    private static final String TAB_INACTIVE_STYLE =
            "-fx-background-color: transparent; -fx-text-fill: #6B7280; -fx-font-size: 14px; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 0 16 0 16;";

    private String activeTab = "lowStock";
    private ItemDAO itemDAO = new ItemDAO();
    private SupplierDAO supplierDAO = new SupplierDAO();

    // Initializes the reports view and loads all report data
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        printPageInfo();
        updateRoleBadge();
        applyRoleRestrictions();
        loadAllData();
    }

    // Loads all report sections: low stock, damaged, category, stats
    private void loadAllData() {
        loadLowStockData();
        loadDamagedData();
        loadCategoryData();
        loadSummaryStats();
    }

    // Displays items below their stock threshold
    private void loadLowStockData() {
        colLsItemName.setCellValueFactory(new PropertyValueFactory<>("col1"));
        colLsCategory.setCellValueFactory(new PropertyValueFactory<>("col2"));
        colLsQuantity.setCellValueFactory(new PropertyValueFactory<>("col3"));
        colLsThreshold.setCellValueFactory(new PropertyValueFactory<>("col4"));
        colLsSupplier.setCellValueFactory(new PropertyValueFactory<>("col5"));

        ArrayList<ReportRow> data = itemDAO.getLowStockReport();
        lowStockTable.setItems(FXCollections.observableArrayList(data));
        lowStockBannerLabel.setText(data.size() + " items below threshold");
    }

    // Displays items with damaged condition
    private void loadDamagedData() {
        colDmItemName.setCellValueFactory(new PropertyValueFactory<>("col1"));
        colDmCategory.setCellValueFactory(new PropertyValueFactory<>("col2"));
        colDmLocation.setCellValueFactory(new PropertyValueFactory<>("col3"));
        colDmCondition.setCellValueFactory(new PropertyValueFactory<>("col4"));
        colDmSupplier.setCellValueFactory(new PropertyValueFactory<>("col5"));

        ArrayList<ReportRow> data = itemDAO.getDamagedReport();
        damagedTable.setItems(FXCollections.observableArrayList(data));
        damagedCountLabel.setText(String.valueOf(data.size()));
        damagedDescLabel.setText(data.size() == 1
                ? "item requires immediate assessment"
                : "items require immediate assessment");
    }

    // Displays inventory breakdown by category
    private void loadCategoryData() {
        categoryMiniContainer.getChildren().clear();
        categoryBarsContainer.getChildren().clear();

        ArrayList<String[]> categories = itemDAO.getCategoryCounts();

        int maxCount = 0;
        for (String[] cat : categories) {
            int count = Integer.parseInt(cat[1]);
            if (count > maxCount) maxCount = count;
        }

        {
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
        }
    }

    // Displays executive summary statistics using DAO methods
    private void loadSummaryStats() {
        totalAssetsLabel.setText(String.valueOf(itemDAO.getItemCount()));
        itemsAtRiskLabel.setText(String.valueOf(itemDAO.getItemsAtRiskCount()));
        totalSuppliersLabel.setText(String.valueOf(supplierDAO.getSupplierCount()));

        double val = itemDAO.getNetValuation();
        if (val >= 1000) {
            netValuationLabel.setText(String.format("$%.1fk", val / 1000));
        } else {
            netValuationLabel.setText("$" + String.format("%.0f", val));
        }
    }

    // Switches the visible section and styles the active tab button
    private void switchTab(VBox activeSection, Button activeTabBtn, String tabName) {
        lowStockSection.setVisible(false);
        lowStockSection.setManaged(false);
        damagedSection.setVisible(false);
        damagedSection.setManaged(false);
        categorySection.setVisible(false);
        categorySection.setManaged(false);

        activeSection.setVisible(true);
        activeSection.setManaged(true);

        tabLowStock.setStyle(TAB_INACTIVE_STYLE);
        tabDamagedItems.setStyle(TAB_INACTIVE_STYLE);
        tabInventoryByCategory.setStyle(TAB_INACTIVE_STYLE);
        activeTabBtn.setStyle(TAB_ACTIVE_STYLE);

        activeTab = tabName;
    }

    @FXML
    private void showLowStockTab() {
        switchTab(lowStockSection, tabLowStock, "lowStock");
    }

    @FXML
    private void showDamagedTab() {
        switchTab(damagedSection, tabDamagedItems, "damaged");
    }

    @FXML
    private void showCategoryTab() {
        switchTab(categorySection, tabInventoryByCategory, "category");
    }

    // Reloads all report data
    @FXML
    private void handleRefresh() {
        loadAllData();
    }

    // Generates and saves a PDF report to the user's home folder
    @FXML
    private void handleExportPdf() {
        String outputPath = System.getProperty("user.home") + File.separator + "OneDrive" + File.separator + "Desktop" + File.separator + "sims-report.pdf";
        try {
            ReportGenerator generator = new ReportGenerator(new File(outputPath));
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
                int updated = itemDAO.markItemDamaged(itemName);
                if (updated > 0) {
                    loadAllData();
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Item marked as damaged.");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Not Found", "Item not found: " + itemName);
                }
            }
            dialog.close();
        });
        cancelBtn.setOnAction(e -> dialog.close());
        dialog.showAndWait();
    }

}