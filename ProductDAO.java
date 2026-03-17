package com.kisanmitra.dao;

import com.kisanmitra.model.Product;
import com.kisanmitra.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    /** Add a new product. Returns generated product_id or -1. */
    public int addProduct(Product product) {
        String sql = "INSERT INTO products (farmer_id, product_name, price, quantity, description) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, product.getFarmerId());
            ps.setString(2, product.getProductName());
            ps.setDouble(3, product.getPrice());
            ps.setInt(4, product.getQuantity());
            ps.setString(5, product.getDescription());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            System.err.println("[ProductDAO] addProduct error: " + e.getMessage());
        }
        return -1;
    }

    /** Update product details. */
    public boolean updateProduct(Product product) {
        String sql = "UPDATE products SET product_name=?, price=?, quantity=?, description=? WHERE product_id=? AND farmer_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, product.getProductName());
            ps.setDouble(2, product.getPrice());
            ps.setInt(3, product.getQuantity());
            ps.setString(4, product.getDescription());
            ps.setInt(5, product.getProductId());
            ps.setInt(6, product.getFarmerId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[ProductDAO] updateProduct error: " + e.getMessage());
        }
        return false;
    }

    /** Delete a product (only if owned by farmerId). */
    public boolean deleteProduct(int productId, int farmerId) {
        String sql = "DELETE FROM products WHERE product_id=? AND farmer_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setInt(2, farmerId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[ProductDAO] deleteProduct error: " + e.getMessage());
        }
        return false;
    }

    /** Get all products for a specific farmer. */
    public List<Product> getProductsByFarmer(int farmerId) {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, f.name AS farmer_name FROM products p JOIN farmers f ON p.farmer_id=f.farmer_id WHERE p.farmer_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, farmerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[ProductDAO] getProductsByFarmer error: " + e.getMessage());
        }
        return list;
    }

    /** Get all available products (quantity > 0), with farmer name. */
    public List<Product> getAllAvailableProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, f.name AS farmer_name FROM products p JOIN farmers f ON p.farmer_id=f.farmer_id WHERE p.quantity > 0 ORDER BY p.product_id";
        try (Connection conn = DBConnection.getConnection();
             Statement  st   = conn.createStatement();
             ResultSet  rs   = st.executeQuery(sql)) {

            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[ProductDAO] getAllAvailableProducts error: " + e.getMessage());
        }
        return list;
    }

    /** Search products by name keyword. */
    public List<Product> searchProducts(String keyword) {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, f.name AS farmer_name FROM products p JOIN farmers f ON p.farmer_id=f.farmer_id WHERE p.product_name LIKE ? AND p.quantity > 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[ProductDAO] searchProducts error: " + e.getMessage());
        }
        return list;
    }

    /** Find product by ID. */
    public Product findById(int productId) {
        String sql = "SELECT p.*, f.name AS farmer_name FROM products p JOIN farmers f ON p.farmer_id=f.farmer_id WHERE p.product_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);

        } catch (SQLException e) {
            System.err.println("[ProductDAO] findById error: " + e.getMessage());
        }
        return null;
    }

    /** Reduce stock after an order. */
    public boolean reduceStock(int productId, int qty) {
        String sql = "UPDATE products SET quantity = quantity - ? WHERE product_id = ? AND quantity >= ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, qty);
            ps.setInt(2, productId);
            ps.setInt(3, qty);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[ProductDAO] reduceStock error: " + e.getMessage());
        }
        return false;
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getInt("product_id"));
        p.setFarmerId(rs.getInt("farmer_id"));
        p.setProductName(rs.getString("product_name"));
        p.setPrice(rs.getDouble("price"));
        p.setQuantity(rs.getInt("quantity"));
        p.setDescription(rs.getString("description"));
        try { p.setFarmerName(rs.getString("farmer_name")); } catch (SQLException ignored) {}
        return p;
    }
}
