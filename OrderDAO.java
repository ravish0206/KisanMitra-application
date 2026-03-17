package com.kisanmitra.dao;

import com.kisanmitra.model.Order;
import com.kisanmitra.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    /** Place a new order. Returns generated order_id or -1. */
    public int placeOrder(Order order) {
        String sql = "INSERT INTO orders (customer_id, product_id, quantity, total_price) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, order.getCustomerId());
            ps.setInt(2, order.getProductId());
            ps.setInt(3, order.getQuantity());
            ps.setDouble(4, order.getTotalPrice());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            System.err.println("[OrderDAO] placeOrder error: " + e.getMessage());
        }
        return -1;
    }

    /** Update order status (farmer/admin use). */
    public boolean updateStatus(int orderId, String status) {
        String sql = "UPDATE orders SET status=? WHERE order_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[OrderDAO] updateStatus error: " + e.getMessage());
        }
        return false;
    }

    /** Get orders for a customer. */
    public List<Order> getOrdersByCustomer(int customerId) {
        List<Order> list = new ArrayList<>();
        String sql = """
            SELECT o.*, p.product_name, f.name AS farmer_name, c.name AS customer_name
            FROM orders o
            JOIN products p  ON o.product_id  = p.product_id
            JOIN farmers  f  ON p.farmer_id   = f.farmer_id
            JOIN customers c ON o.customer_id = c.customer_id
            WHERE o.customer_id = ?
            ORDER BY o.order_date DESC
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[OrderDAO] getOrdersByCustomer error: " + e.getMessage());
        }
        return list;
    }

    /** Get orders for products belonging to a farmer. */
    public List<Order> getOrdersForFarmer(int farmerId) {
        List<Order> list = new ArrayList<>();
        String sql = """
            SELECT o.*, p.product_name, f.name AS farmer_name, c.name AS customer_name
            FROM orders o
            JOIN products  p ON o.product_id  = p.product_id
            JOIN farmers   f ON p.farmer_id   = f.farmer_id
            JOIN customers c ON o.customer_id = c.customer_id
            WHERE p.farmer_id = ?
            ORDER BY o.order_date DESC
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, farmerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[OrderDAO] getOrdersForFarmer error: " + e.getMessage());
        }
        return list;
    }

    /** Get ALL orders (admin use). */
    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = """
            SELECT o.*, p.product_name, f.name AS farmer_name, c.name AS customer_name
            FROM orders o
            JOIN products  p ON o.product_id  = p.product_id
            JOIN farmers   f ON p.farmer_id   = f.farmer_id
            JOIN customers c ON o.customer_id = c.customer_id
            ORDER BY o.order_date DESC
            """;
        try (Connection conn = DBConnection.getConnection();
             Statement  st   = conn.createStatement();
             ResultSet  rs   = st.executeQuery(sql)) {

            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[OrderDAO] getAllOrders error: " + e.getMessage());
        }
        return list;
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("order_id"));
        o.setCustomerId(rs.getInt("customer_id"));
        o.setProductId(rs.getInt("product_id"));
        o.setQuantity(rs.getInt("quantity"));
        o.setTotalPrice(rs.getDouble("total_price"));
        o.setStatus(rs.getString("status"));
        o.setOrderDate(rs.getTimestamp("order_date"));
        try { o.setProductName(rs.getString("product_name")); }   catch (SQLException ignored) {}
        try { o.setFarmerName(rs.getString("farmer_name")); }     catch (SQLException ignored) {}
        try { o.setCustomerName(rs.getString("customer_name")); } catch (SQLException ignored) {}
        return o;
    }
}
