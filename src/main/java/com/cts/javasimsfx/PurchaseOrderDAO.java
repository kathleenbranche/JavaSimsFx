package com.cts.javasimsfx;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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

    public List<PurchaseOrder> getAllOrders() {
        List<PurchaseOrder> orders = new ArrayList<>();
        String sql = BASE_QUERY + "ORDER BY po.order_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                orders.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orders;
    }

    public List<PurchaseOrder> filterByStatus(String status) {
        List<PurchaseOrder> orders = new ArrayList<>();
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

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orders;
    }

    public List<String[]> getLineItems(int orderId) {
        List<String[]> items = new ArrayList<>();
        String sql = "SELECT poi.item_description, poi.quantity_ordered, poi.unit_price " +
                "FROM purchase_order_items poi WHERE poi.order_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new String[]{
                            rs.getString("item_description"),
                            String.valueOf(rs.getInt("quantity_ordered")),
                            String.valueOf(rs.getDouble("unit_price"))
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }

    public boolean updateStatus(int orderId, String status) {
        String sql = "UPDATE purchase_orders SET status = ? WHERE order_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, orderId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean createOrder(int supplierId, int createdBy, String status, String notes) {
        String sql = "INSERT INTO purchase_orders (supplier_id, created_by, status, notes) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, supplierId);
            ps.setInt(2, createdBy);
            ps.setString(3, status);
            ps.setString(4, notes);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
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
