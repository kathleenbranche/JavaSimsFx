package com.cts.javasimsfx;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;

public class ReportGenerator {

    private static final String SCHOOL_NAME = "Ontario High School";

    private final File outputFile;
    private final String dateStr;

    public ReportGenerator(File outputFile) {
        this.outputFile = outputFile;
        Date now = new Date();
        this.dateStr = now.toString();
    }

    public void generate() throws IOException, SQLException {
        // ── Fetch all data from database ──
        int totalAssets = 0;
        String netValuation = "";
        int itemsAtRisk = 0;
        int totalSuppliers = 0;
        ArrayList<String[]> lowStockRows = new ArrayList<>();
        ArrayList<String[]> damagedRows = new ArrayList<>();
        ArrayList<String[]> categoryRows = new ArrayList<>();
        int totalItemCount = 0;

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();

            // Total assets
            ps = conn.prepareStatement("SELECT COUNT(*) FROM items");
            rs = ps.executeQuery();
            if (rs.next()) totalAssets = rs.getInt(1);
            rs.close(); rs = null;
            ps.close(); ps = null;

            // Net valuation
            ps = conn.prepareStatement("SELECT COALESCE(SUM(quantity * low_stock_threshold), 0) FROM items");
            rs = ps.executeQuery();
            if (rs.next()) {
                double val = rs.getDouble(1);
                netValuation = "$" + String.format("%,.0f", val);
            }
            rs.close(); rs = null;
            ps.close(); ps = null;

            // Items at risk
            ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM items WHERE item_condition = 'DAMAGED' OR quantity < low_stock_threshold");
            rs = ps.executeQuery();
            if (rs.next()) itemsAtRisk = rs.getInt(1);
            rs.close(); rs = null;
            ps.close(); ps = null;

            // Total suppliers
            ps = conn.prepareStatement("SELECT COUNT(*) FROM suppliers");
            rs = ps.executeQuery();
            if (rs.next()) totalSuppliers = rs.getInt(1);
            rs.close(); rs = null;
            ps.close(); ps = null;

            // Low stock data
            String lsSql = "SELECT i.item_name, c.category_name, i.quantity, i.low_stock_threshold, " +
                    "COALESCE(s.supplier_name, '-') FROM items i " +
                    "LEFT JOIN categories c ON i.category_id = c.category_id " +
                    "LEFT JOIN suppliers s ON i.supplier_id = s.supplier_id " +
                    "WHERE i.quantity < i.low_stock_threshold ORDER BY i.quantity ASC";
            ps = conn.prepareStatement(lsSql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lowStockRows.add(new String[]{
                        rs.getString(1), rs.getString(2),
                        String.valueOf(rs.getInt(3)), String.valueOf(rs.getInt(4)),
                        rs.getString(5)
                });
            }
            rs.close(); rs = null;
            ps.close(); ps = null;

            // Damaged data
            String dmSql = "SELECT i.item_name, c.category_name, COALESCE(l.location_name, '-'), " +
                    "i.item_condition, COALESCE(s.supplier_name, '-') FROM items i " +
                    "LEFT JOIN categories c ON i.category_id = c.category_id " +
                    "LEFT JOIN locations l ON i.location_id = l.location_id " +
                    "LEFT JOIN suppliers s ON i.supplier_id = s.supplier_id " +
                    "WHERE i.item_condition = 'DAMAGED' ORDER BY i.item_name ASC";
            ps = conn.prepareStatement(dmSql);
            rs = ps.executeQuery();
            while (rs.next()) {
                damagedRows.add(new String[]{
                        rs.getString(1), rs.getString(2),
                        rs.getString(3), rs.getString(4), rs.getString(5)
                });
            }
            rs.close(); rs = null;
            ps.close(); ps = null;

            // Category data
            String catSql = "SELECT c.category_name, COUNT(i.item_id) AS item_count " +
                    "FROM categories c LEFT JOIN items i ON c.category_id = i.category_id " +
                    "GROUP BY c.category_id ORDER BY item_count DESC";
            ps = conn.prepareStatement(catSql);
            rs = ps.executeQuery();
            while (rs.next()) {
                categoryRows.add(new String[]{rs.getString(1), String.valueOf(rs.getInt(2))});
                totalItemCount += rs.getInt(2);
            }
            rs.close(); rs = null;
            ps.close(); ps = null;

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        // ── Generate PDF report using iText ──
        PdfWriter writer = null;
        PdfDocument pdf = null;
        Document document = null;
        try {
            writer = new PdfWriter(outputFile);
            pdf = new PdfDocument(writer);
            document = new Document(pdf, PageSize.LEGAL.rotate());
            document.setMargins(20, 20, 20, 20);

            PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont regularFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);

            // ── Header with logos ──
            Table headerTable = new Table(3);
            headerTable.setWidth(UnitValue.createPercentValue(100));
            headerTable.setMarginBottom(10);

            // SIMS logo (top-left)
            Cell leftCell = new Cell().setBorder(com.itextpdf.layout.borders.Border.NO_BORDER);
            try {
                String simsLogoPath = getClass().getResource("/img/SIMS_logo.png").toExternalForm();
                Image simsLogo = new Image(ImageDataFactory.create(simsLogoPath));
                simsLogo.setHeight(50);
                leftCell.add(simsLogo);
            } catch (Exception ignored) {
                leftCell.add(new Paragraph("SIMS").setFont(boldFont));
            }
            headerTable.addCell(leftCell);

            // Title (centre)
            Cell centreCell = new Cell().setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setVerticalAlignment(VerticalAlignment.MIDDLE);
            centreCell.add(new Paragraph("SIMS Inventory Report")
                    .setFont(boldFont).setFontSize(18));
            centreCell.add(new Paragraph("Generated: " + dateStr + "  |  " + SCHOOL_NAME)
                    .setFont(regularFont).setFontSize(10));
            headerTable.addCell(centreCell);

            // DevForge logo (top-right)
            Cell rightCell = new Cell().setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                    .setTextAlignment(TextAlignment.RIGHT);
            try {
                String devforgePath = getClass().getResource("/img/devforge_logo.png").toExternalForm();
                Image devforgeLogo = new Image(ImageDataFactory.create(devforgePath));
                devforgeLogo.setHeight(50);
                rightCell.add(devforgeLogo);
            } catch (Exception ignored) {
                rightCell.add(new Paragraph("DevForge").setFont(boldFont));
            }
            headerTable.addCell(rightCell);

            document.add(headerTable);

            // ── Executive Summary Table (4 columns) ──
            Paragraph summaryHeading = new Paragraph("Executive Summary")
                    .setFont(boldFont)
                    .setFontSize(14)
                    .setMarginBottom(8);
            document.add(summaryHeading);

            Table summaryTable = new Table(4);
            summaryTable.setWidth(UnitValue.createPercentValue(100));

            String[] summaryHeaders = {"Total Assets", "Net Valuation", "Items at Risk", "Suppliers"};
            for (String header : summaryHeaders) {
                summaryTable.addHeaderCell(new Cell()
                        .add(new Paragraph(header).setFont(boldFont))
                        .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                        .setTextAlignment(TextAlignment.CENTER));
            }
            String[] summaryValues = {
                    String.valueOf(totalAssets), netValuation,
                    String.valueOf(itemsAtRisk), String.valueOf(totalSuppliers)
            };
            for (String value : summaryValues) {
                summaryTable.addCell(new Cell()
                        .add(new Paragraph(value).setFont(regularFont))
                        .setTextAlignment(TextAlignment.CENTER));
            }
            document.add(summaryTable);
            document.add(new Paragraph("\n"));

            // ── Low Stock Items Table (5 columns) ──
            Paragraph lowStockHeading = new Paragraph("Low Stock Items (" + lowStockRows.size() + " total)")
                    .setFont(boldFont)
                    .setFontSize(14)
                    .setMarginBottom(8);
            document.add(lowStockHeading);

            Table lowStockTable = new Table(5);
            lowStockTable.setWidth(UnitValue.createPercentValue(100));

            String[] lsHeaders = {"Item Name", "Category", "Quantity", "Threshold", "Supplier"};
            for (String header : lsHeaders) {
                lowStockTable.addHeaderCell(new Cell()
                        .add(new Paragraph(header).setFont(boldFont))
                        .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                        .setTextAlignment(TextAlignment.CENTER));
            }
            for (int i = 0; i < lowStockRows.size(); i++) {
                String[] row = lowStockRows.get(i);
                for (String cellValue : row) {
                    Cell cell = new Cell()
                            .add(new Paragraph(cellValue != null ? cellValue : "-").setFont(regularFont))
                            .setTextAlignment(TextAlignment.LEFT);
                    if (i % 2 == 0) {
                        cell.setBackgroundColor(ColorConstants.LIGHT_GRAY);
                    }
                    lowStockTable.addCell(cell);
                }
            }
            document.add(lowStockTable);
            document.add(new Paragraph("\n"));

            // ── Damaged Items Table (5 columns) ──
            Paragraph damagedHeading = new Paragraph("Damaged Items (" + damagedRows.size() + " total)")
                    .setFont(boldFont)
                    .setFontSize(14)
                    .setMarginBottom(8);
            document.add(damagedHeading);

            Table damagedTable = new Table(5);
            damagedTable.setWidth(UnitValue.createPercentValue(100));

            String[] dmHeaders = {"Item Name", "Category", "Location", "Condition", "Supplier"};
            for (String header : dmHeaders) {
                damagedTable.addHeaderCell(new Cell()
                        .add(new Paragraph(header).setFont(boldFont))
                        .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                        .setTextAlignment(TextAlignment.CENTER));
            }
            for (int i = 0; i < damagedRows.size(); i++) {
                String[] row = damagedRows.get(i);
                for (String cellValue : row) {
                    Cell cell = new Cell()
                            .add(new Paragraph(cellValue != null ? cellValue : "-").setFont(regularFont))
                            .setTextAlignment(TextAlignment.LEFT);
                    if (i % 2 == 0) {
                        cell.setBackgroundColor(ColorConstants.LIGHT_GRAY);
                    }
                    damagedTable.addCell(cell);
                }
            }
            document.add(damagedTable);
            document.add(new Paragraph("\n"));

            // ── Inventory by Category Table (3 columns) ──
            Paragraph catHeading = new Paragraph("Inventory by Category")
                    .setFont(boldFont)
                    .setFontSize(14)
                    .setMarginBottom(8);
            document.add(catHeading);

            Table catTable = new Table(3);
            catTable.setWidth(UnitValue.createPercentValue(100));

            String[] catHeaders = {"Category", "Item Count", "% of Total"};
            for (String header : catHeaders) {
                catTable.addHeaderCell(new Cell()
                        .add(new Paragraph(header).setFont(boldFont))
                        .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                        .setTextAlignment(TextAlignment.CENTER));
            }
            for (int i = 0; i < categoryRows.size(); i++) {
                String[] row = categoryRows.get(i);
                int count = Integer.parseInt(row[1]);
                double pct = totalItemCount > 0 ? (double) count / totalItemCount * 100 : 0;

                Cell nameCell = new Cell()
                        .add(new Paragraph(row[0] != null ? row[0] : "-").setFont(regularFont))
                        .setTextAlignment(TextAlignment.LEFT);
                Cell countCell = new Cell()
                        .add(new Paragraph(row[1]).setFont(regularFont))
                        .setTextAlignment(TextAlignment.CENTER);
                Cell pctCell = new Cell()
                        .add(new Paragraph(String.format("%.1f%%", pct)).setFont(regularFont))
                        .setTextAlignment(TextAlignment.CENTER);
                if (i % 2 == 0) {
                    nameCell.setBackgroundColor(ColorConstants.LIGHT_GRAY);
                    countCell.setBackgroundColor(ColorConstants.LIGHT_GRAY);
                    pctCell.setBackgroundColor(ColorConstants.LIGHT_GRAY);
                }
                catTable.addCell(nameCell);
                catTable.addCell(countCell);
                catTable.addCell(pctCell);
            }
            document.add(catTable);

            // ── Footer on every page ──
            float pageWidth = pdf.getDefaultPageSize().getWidth();
            int totalPages = pdf.getNumberOfPages();

            for (int i = 1; i <= totalPages; i++) {
                // Footer centre — university name
                document.showTextAligned(
                        new Paragraph("University of Bedfordshire - CIS096-1 Principles of Programming")
                                .setFontSize(10),
                        pageWidth / 2, 20, i, TextAlignment.CENTER, VerticalAlignment.BOTTOM, 0);
                // Footer right — page numbers
                document.showTextAligned(
                        new Paragraph(String.format("Page %d of %d", i, totalPages))
                                .setFontSize(10),
                        pageWidth - 20, 20, i, TextAlignment.RIGHT, VerticalAlignment.BOTTOM, 0);
            }

        } finally {
            if (document != null) { document.close(); }
        }
    }
}
