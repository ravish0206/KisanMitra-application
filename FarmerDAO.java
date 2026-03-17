package com.kisanmitra.dao;

import com.kisanmitra.model.Farmer;
import com.kisanmitra.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FarmerDAO {

    /** Register a new farmer. Returns generated ID or -1 on failure. */
    public int register(Farmer farmer) {
        String sql = "INSERT INTO farmers (name, phone, address, password) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, farmer.getName());
            ps.setString(2, farmer.getPhone());
            ps.setString(3, farmer.getAddress());
            ps.setString(4, farmer.getPassword());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            System.err.println("[FarmerDAO] register error: " + e.getMessage());
        }
        return -1;
    }

    /** Authenticate farmer by phone + password. Returns Farmer or null. */
    public Farmer login(String phone, String password) {
        String sql = "SELECT * FROM farmers WHERE phone = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, phone);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);

        } catch (SQLException e) {
            System.err.println("[FarmerDAO] login error: " + e.getMessage());
        }
        return null;
    }

    /** Find farmer by ID. */
    public Farmer findById(int farmerId) {
        String sql = "SELECT * FROM farmers WHERE farmer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, farmerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);

        } catch (SQLException e) {
            System.err.println("[FarmerDAO] findById error: " + e.getMessage());
        }
        return null;
    }

    /** List all farmers (admin use). */
    public List<Farmer> findAll() {
        List<Farmer> list = new ArrayList<>();
        String sql = "SELECT * FROM farmers ORDER BY farmer_id";
        try (Connection conn = DBConnection.getConnection();
             Statement  st   = conn.createStatement();
             ResultSet  rs   = st.executeQuery(sql)) {

            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[FarmerDAO] findAll error: " + e.getMessage());
        }
        return list;
    }

    private Farmer mapRow(ResultSet rs) throws SQLException {
        Farmer f = new Farmer();
        f.setFarmerId(rs.getInt("farmer_id"));
        f.setName(rs.getString("name"));
        f.setPhone(rs.getString("phone"));
        f.setAddress(rs.getString("address"));
        f.setPassword(rs.getString("password"));
        return f;
    }
}
