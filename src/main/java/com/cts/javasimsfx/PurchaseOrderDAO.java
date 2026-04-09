package com.cts.javasimsfx;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PurchaseOrderDAO {

    private static final String BASE_QUERY =
            "SELECT po.order_id, po.supplier_id, s.supplier_name, " +
            "po.created_by, u.full_name AS created_by_name, " +
            "po.order_date, po.status, po.notes, " +
            "COUNT(poi.order_item_id) AS item_count, " +
            "COALESCE(SUM(poi.quantity_ordered * poi.unit_price), 0) AS total " +
            "FROM purchase_orders po " +
            "JOIN suppliers s ON po.supplier_id = s.supplier_id " +
            "JOIN users u ON po.created_by = u.user_id " +
            "LEFT JOIN purchase_order_items poi ON po.order_id = poi.order_id " +
            "GROUP BY po.order_id ";

    public ArrayList<PurchaseOrder> getAllOrders() {
        ArrayList<PurchaseOrder> orders = new ArrayList<>();
        String sql = BASE_QUERY + "ORDER BY po.order_date DESC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                orders.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return orders;
    }

    public ArrayList<PurchaseOrder> filterByStatus(String status) {
        ArrayList<PurchaseOrder> orders = new ArrayList<>();
        String sql = "SELECT po.order_id, po.supplier_id, s.supplier_name, " +
                "po.created_by, u.full_name AS created_by_name, " +
                "po.order_date, po.status, po.notes, " +
                "COUNT(poi.order_item_id) AS item_count, " +
                "COALESCE(SUM(poi.quantity_ordered * poi.unit_price), 0) AS total " +
                "FROM purchase_orders po " +
                "JOIN suppliers s ON po.supplier_id = s.supplier_id " +
                "JOIN users u ON po.created_by = u.user_id " +
                "LEFT JOIN purchase_order_items poi ON po.order_id = poi.order_id " +
                "WHERE po.status = ? " +
                "GROUP BY po.order_id " +
                "ORDER BY po.order_date DESC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            rs = ps.executeQuery();
            while (rs.next()) {
                orders.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return orders;
    }

    public ArrayList<String[]> getLineItems(int orderId) {
        ArrayList<String[]> items = new ArrayList<>();
        String sql = "SELECT poi.item_description, poi.quantity_ordered, poi.unit_price " +
                "FROM purchase_order_items poi WHERE poi.order_id = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, orderId);
            rs = ps.executeQuery();
            while (rs.next()) {
                items.add(new String[]{
                        rs.getString("item_description"),
                        String.valueOf(rs.getInt("quantity_ordered")),
                        String.valueOf(rs.getDouble("unit_price"))
                });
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

    public boolean updateStatus(int orderId, String status) {
        String sql = "UPDATE purchase_orders SET status = ? WHERE order_id = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return false;
    }

    public boolean createOrder(int supplierId, int createdBy, String status, String notes) {
        String sql = "INSERT INTO purchase_orders (supplier_id, created_by, status, notes) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, supplierId);
            ps.setInt(2, createdBy);
            ps.setString(3, status);
            ps.setString(4, notes);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return false;
    }

    // Returns the count of orders with Pending status
    public int getPendingOrderCount() {
        String sql = "SELECT COUNT(*) FROM purchase_orders WHERE status = 'Pending'";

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

    // Returns the most recent orders as DashboardRow objects
    public ArrayList<DashboardRow> getRecentOrders(int limit) {
        ArrayList<DashboardRow> orders = new ArrayList<>();
        String sql = "SELECT po.order_id, s.supplier_name, po.order_date, po.status " +
                "FROM purchase_orders po " +
                "JOIN suppliers s ON po.supplier_id = s.supplier_id " +
                "ORDER BY po.order_date DESC LIMIT ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, limit);
            rs = ps.executeQuery();
            while (rs.next()) {
                orders.add(new DashboardRow(
                        "#PO-" + rs.getInt("order_id"),
                        rs.getString("supplier_name"),
                        rs.getString("order_date"),
                        rs.getString("status"),
                        ""));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (rs != null) { try { rs.close(); } catch (SQLException ignored) {} }
            if (ps != null) { try { ps.close(); } catch (SQLException ignored) {} }
            if (conn != null) { try { conn.close(); } catch (SQLException ignored) {} }
        }

        return orders;
    }

    private PurchaseOrder mapResultSet(ResultSet rs) throws SQLException {
        PurchaseOrder order = new PurchaseOrder();
        order.setOrderId(rs.getInt("order_id"));
        order.setSupplierId(rs.getInt("supplier_id"));
        order.setSupplierName(rs.getString("supplier_name"));
        order.setCreatedBy(rs.getInt("created_by"));
        order.setCreatedByName(rs.getString("created_by_name"));
        order.setOrderDate(rs.getString("order_date"));
        order.setStatus(rs.getString("status"));
        order.setNotes(rs.getString("notes"));
        order.setItemCount(rs.getInt("item_count"));
        order.setTotal(rs.getDouble("total"));
        return order;
    }
}
