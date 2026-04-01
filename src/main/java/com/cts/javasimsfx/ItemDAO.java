package com.cts.javasimsfx;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ItemDAO {

    private static final String BASE_QUERY =
            "SELECT i.item_id, i.item_name, i.description, " +
            "i.quantity, i.low_stock_threshold, " +
            "i.item_condition, i.barcode, " +
            "i.category_id, c.category_name, " +
            "i.location_id, l.location_name, " +
            "i.supplier_id, s.supplier_name, " +
            "i.added_by, i.created_at, i.updated_at " +
            "FROM items i " +
            "LEFT JOIN categories c ON i.category_id = c.category_id " +
            "LEFT JOIN locations l ON i.location_id = l.location_id " +
            "LEFT JOIN suppliers s ON i.supplier_id = s.supplier_id";

    private Item mapResultSet(ResultSet rs) throws SQLException {
        Item item = new Item();
        item.setItemId(rs.getInt("item_id"));
        item.setItemName(rs.getString("item_name"));
        item.setDescription(rs.getString("description"));
        item.setQuantity(rs.getInt("quantity"));
        item.setLowStockThreshold(rs.getInt("low_stock_threshold"));
        item.setItemCondition(rs.getString("item_condition"));
        item.setBarcode(rs.getString("barcode"));
        item.setCategoryId(rs.getInt("category_id"));
        item.setCategoryName(rs.getString("category_name"));
        item.setLocationId(rs.getInt("location_id"));
        item.setLocationName(rs.getString("location_name"));
        item.setSupplierId(rs.getInt("supplier_id"));
        item.setSupplierName(rs.getString("supplier_name"));
        item.setAddedBy(rs.getInt("added_by"));
        item.setCreatedAt(rs.getString("created_at"));
        item.setUpdatedAt(rs.getString("updated_at"));
        return item;
    }

    public List<Item> getAllItems() {
        List<Item> items = new ArrayList<>();
        String sql = BASE_QUERY + " ORDER BY i.item_name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                items.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }

    public List<Item> searchItems(String keyword) {
        List<Item> items = new ArrayList<>();
        String sql = BASE_QUERY + " WHERE i.item_name LIKE ? OR i.barcode LIKE ? ORDER BY i.item_name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }

    public List<Item> filterByCategory(int categoryId) {
        List<Item> items = new ArrayList<>();
        String sql = BASE_QUERY + " WHERE i.category_id = ? ORDER BY i.item_name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, categoryId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }

    public List<Item> filterByCondition(String condition) {
        List<Item> items = new ArrayList<>();
        String sql = BASE_QUERY + " WHERE i.item_condition = ? ORDER BY i.item_name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, condition);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }

    public boolean addItem(Item item) {
        String sql = "INSERT INTO items (item_name, description, quantity, low_stock_threshold, " +
                "item_condition, barcode, category_id, location_id, supplier_id, added_by) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, item.getItemName());
            ps.setString(2, item.getDescription());
            ps.setInt(3, item.getQuantity());
            ps.setInt(4, item.getLowStockThreshold());
            ps.setString(5, item.getItemCondition());
            ps.setString(6, item.getBarcode());
            ps.setInt(7, item.getCategoryId());
            ps.setInt(8, item.getLocationId());
            ps.setInt(9, item.getSupplierId());
            ps.setInt(10, item.getAddedBy());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateItem(Item item) {
        String sql = "UPDATE items SET item_name=?, description=?, quantity=?, " +
                "low_stock_threshold=?, item_condition=?, barcode=?, " +
                "category_id=?, location_id=?, supplier_id=? WHERE item_id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, item.getItemName());
            ps.setString(2, item.getDescription());
            ps.setInt(3, item.getQuantity());
            ps.setInt(4, item.getLowStockThreshold());
            ps.setString(5, item.getItemCondition());
            ps.setString(6, item.getBarcode());
            ps.setInt(7, item.getCategoryId());
            ps.setInt(8, item.getLocationId());
            ps.setInt(9, item.getSupplierId());
            ps.setInt(10, item.getItemId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteItem(int itemId) {
        String sql = "DELETE FROM items WHERE item_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, itemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT category_name FROM categories ORDER BY category_name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(rs.getString("category_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return categories;
    }

    public List<String> getAllConditions() {
        return Arrays.asList("NEW", "GOOD", "FAIR", "IN USE", "LOW STOCK", "OUT OF STOCK", "DAMAGED");
    }
}
