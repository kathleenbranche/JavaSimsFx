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
            "i.item_condition, " +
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

    public ArrayList<Item> getAllItems() {
        ArrayList<Item> items = new ArrayList<>();
        String sql = BASE_QUERY + " ORDER BY i.item_name ASC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                items.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return items;
    }

    public ArrayList<Item> searchItems(String keyword) {
        ArrayList<Item> items = new ArrayList<>();
        String sql = BASE_QUERY + " WHERE i.item_name LIKE ? ORDER BY i.item_name ASC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            rs = ps.executeQuery();
            while (rs.next()) {
                items.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return items;
    }

    public ArrayList<Item> filterByCategory(int categoryId) {
        ArrayList<Item> items = new ArrayList<>();
        String sql = BASE_QUERY + " WHERE i.category_id = ? ORDER BY i.item_name ASC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, categoryId);
            rs = ps.executeQuery();
            while (rs.next()) {
                items.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return items;
    }

    public ArrayList<Item> filterByCondition(String condition) {
        ArrayList<Item> items = new ArrayList<>();
        String sql = BASE_QUERY + " WHERE i.item_condition = ? ORDER BY i.item_name ASC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, condition);
            rs = ps.executeQuery();
            while (rs.next()) {
                items.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return items;
    }

    public boolean addItem(Item item) {
        String sql = "INSERT INTO items (item_name, description, quantity, low_stock_threshold, " +
                "item_condition, category_id, location_id, supplier_id, added_by) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, item.getItemName());
            ps.setString(2, item.getDescription());
            ps.setInt(3, item.getQuantity());
            ps.setInt(4, item.getLowStockThreshold());
            ps.setString(5, item.getItemCondition());
            ps.setInt(6, item.getCategoryId());
            ps.setInt(7, item.getLocationId());
            ps.setInt(8, item.getSupplierId());
            ps.setInt(9, item.getAddedBy());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return false;
    }

    public boolean updateItem(Item item) {
        String sql = "UPDATE items SET item_name=?, description=?, quantity=?, " +
                "low_stock_threshold=?, item_condition=?, " +
                "category_id=?, location_id=?, supplier_id=? WHERE item_id=?";

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, item.getItemName());
            ps.setString(2, item.getDescription());
            ps.setInt(3, item.getQuantity());
            ps.setInt(4, item.getLowStockThreshold());
            ps.setString(5, item.getItemCondition());
            ps.setInt(6, item.getCategoryId());
            ps.setInt(7, item.getLocationId());
            ps.setInt(8, item.getSupplierId());
            ps.setInt(9, item.getItemId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return false;
    }

    public boolean deleteItem(int itemId) {
        String sql = "DELETE FROM items WHERE item_id = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, itemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return false;
    }

    public ArrayList<String> getAllCategories() {
        ArrayList<String> categories = new ArrayList<>();
        String sql = "SELECT category_name FROM categories ORDER BY category_name ASC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                categories.add(rs.getString("category_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return categories;
    }

    // Returns the total number of items in the database
    public int getItemCount() {
        String sql = "SELECT COUNT(*) FROM items";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return 0;
    }

    // Returns the count of items below their low stock threshold
    public int getLowStockCount() {
        String sql = "SELECT COUNT(*) FROM items WHERE quantity < low_stock_threshold";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return 0;
    }

    // Returns low stock items with name, id, quantity, and threshold
    public ArrayList<String[]> getLowStockAlerts(int limit) {
        ArrayList<String[]> alerts = new ArrayList<>();
        String sql = "SELECT item_name, item_id, quantity, low_stock_threshold FROM items " +
                "WHERE quantity < low_stock_threshold ORDER BY quantity ASC LIMIT ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, limit);
            rs = ps.executeQuery();
            while (rs.next()) {
                alerts.add(new String[]{
                        rs.getString("item_name"),
                        String.valueOf(rs.getInt("item_id")),
                        String.valueOf(rs.getInt("quantity")),
                        String.valueOf(rs.getInt("low_stock_threshold"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return alerts;
    }

    // Returns all categories as [id, name] pairs
    public ArrayList<String[]> getAllCategoryPairs() {
        ArrayList<String[]> categories = new ArrayList<>();
        String sql = "SELECT category_id, category_name FROM categories ORDER BY category_name ASC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                categories.add(new String[]{
                        String.valueOf(rs.getInt("category_id")),
                        rs.getString("category_name")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return categories;
    }

    // Adds a new category to the database
    public boolean addCategory(String categoryName) {
        String sql = "INSERT INTO categories (category_name) VALUES (?)";

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, categoryName);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return false;
    }

    // Deletes a category by its ID
    public boolean deleteCategory(int categoryId) {
        String sql = "DELETE FROM categories WHERE category_id = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, categoryId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return false;
    }

    // Returns all locations as [id, name] pairs
    public ArrayList<String[]> getAllLocationPairs() {
        ArrayList<String[]> locations = new ArrayList<>();
        String sql = "SELECT location_id, location_name FROM locations ORDER BY location_name ASC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                locations.add(new String[]{
                        String.valueOf(rs.getInt("location_id")),
                        rs.getString("location_name")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return locations;
    }

    // Adds a new location to the database
    public boolean addLocation(String locationName) {
        String sql = "INSERT INTO locations (location_name) VALUES (?)";

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, locationName);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return false;
    }

    // Deletes a location by its ID
    public boolean deleteLocation(int locationId) {
        String sql = "DELETE FROM locations WHERE location_id = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, locationId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return false;
    }

    // Returns low stock items as ReportRow objects for the reports screen
    public ArrayList<ReportRow> getLowStockReport() {
        ArrayList<ReportRow> data = new ArrayList<>();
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

        return data;
    }

    // Returns damaged items as ReportRow objects for the reports screen
    public ArrayList<ReportRow> getDamagedReport() {
        ArrayList<ReportRow> data = new ArrayList<>();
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

        return data;
    }

    // Returns category name and item count pairs for the reports screen
    public ArrayList<String[]> getCategoryCounts() {
        ArrayList<String[]> categories = new ArrayList<>();
        String sql = "SELECT c.category_name, COUNT(i.item_id) AS item_count " +
                "FROM categories c " +
                "LEFT JOIN items i ON c.category_id = i.category_id " +
                "GROUP BY c.category_id " +
                "ORDER BY item_count DESC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                categories.add(new String[]{
                        rs.getString("category_name"),
                        String.valueOf(rs.getInt("item_count"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return categories;
    }

    // Returns the count of items that are damaged or below low stock threshold
    public int getItemsAtRiskCount() {
        String sql = "SELECT COUNT(*) FROM items WHERE item_condition = 'DAMAGED' OR quantity < low_stock_threshold";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return 0;
    }

    // Returns the net valuation calculated from quantity * low_stock_threshold
    public double getNetValuation() {
        String sql = "SELECT COALESCE(SUM(quantity * low_stock_threshold), 0) FROM items";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return 0;
    }

    // Marks an item as damaged by name, returns the number of rows updated
    public int markItemDamaged(String itemName) {
        String sql = "UPDATE items SET item_condition = 'DAMAGED' WHERE item_name = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, itemName);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return 0;
    }

    public List<String> getAllConditions() {
        return Arrays.asList("NEW", "GOOD", "FAIR", "IN USE", "LOW STOCK", "OUT OF STOCK", "DAMAGED");
    }
}
