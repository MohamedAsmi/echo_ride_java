package com.ecoride.models;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.ecoride.utils.DatabaseConnection;

public class K2534814_Car {

    public static final String STATUS_AVAILABLE = "Available";
    public static final String STATUS_RESERVED = "Reserved";
    public static final String STATUS_MAINTENANCE = "Under Maintenance";

    private Integer id;
    private String model;
    private String category;
    private double dailyPrice;
    private int freeKm;
    private double extraKmCharge;
    private double taxRate;
    private String status;

    public K2534814_Car() {
        this.status = STATUS_AVAILABLE;
    }

    public K2534814_Car(String model, String category, double dailyPrice, int freeKm, 
               double extraKmCharge, double taxRate, String status) {
        this.model = model;
        this.category = category;
        this.dailyPrice = dailyPrice;
        this.freeKm = freeKm;
        this.extraKmCharge = extraKmCharge;
        this.taxRate = taxRate;
        this.status = status;
    }

    public Integer getId() { return id;}

    public String getModel() { return model;}

    public String getCategory() { return category;}

    public double getDailyPrice() { return dailyPrice;}

    public int getFreeKm() { return freeKm;}

    public double getExtraKmCharge() { return extraKmCharge;}

    public double getTaxRate() { return taxRate;}

    public String getStatus() { return status;}

    public void setId(Integer id) { this.id = id;}

    public void setModel(String model) {
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Model cannot be empty");
}
        this.model = model;
}

    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty");
}
        this.category = category;
}

    public void setDailyPrice(double dailyPrice) {
        if (dailyPrice < 0) {
            throw new IllegalArgumentException("Daily price cannot be negative");
}
        this.dailyPrice = dailyPrice;
}

    public void setFreeKm(int freeKm) {
        if (freeKm < 0) {
            throw new IllegalArgumentException("Free km cannot be negative");
}
        this.freeKm = freeKm;
}

    public void setExtraKmCharge(double extraKmCharge) {
        if (extraKmCharge < 0) {
            throw new IllegalArgumentException("Extra km charge cannot be negative");
}
        this.extraKmCharge = extraKmCharge;
}

    public void setTaxRate(double taxRate) {
        if (taxRate < 0 || taxRate > 100) {
            throw new IllegalArgumentException("Tax rate must be between 0 and 100");
}
        this.taxRate = taxRate;
}

    public void setStatus(String status) {
        if (!status.equals(STATUS_AVAILABLE) && 
            !status.equals(STATUS_RESERVED) && 
            !status.equals(STATUS_MAINTENANCE)) {
            throw new IllegalArgumentException("Invalid status: " + status);
}
        this.status = status;
}

    public boolean isAvailable() {
        return STATUS_AVAILABLE.equals(this.status);
}

    public double calculateBaseCost(int days) {
        if (days <= 0) {
            throw new IllegalArgumentException("Days must be positive");
}
        return this.dailyPrice * days;
}

    public double calculateExtraKmCharge(int totalKm, int days) {
        int freeTotal = this.freeKm * days;
        int extraKm = Math.max(0, totalKm - freeTotal);
        return extraKm * this.extraKmCharge;
}

    public Integer save() throws SQLException {
        if (this.id == null) {
            return insert();
} else {
            return update();
}
}

    private Integer insert() throws SQLException {
        String sql = "INSERT INTO cars (model, category, daily_price, free_km, extra_km_charge, tax_rate, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, this.model);
            pstmt.setString(2, this.category);
            pstmt.setDouble(3, this.dailyPrice);
            pstmt.setInt(4, this.freeKm);
            pstmt.setDouble(5, this.extraKmCharge);
            pstmt.setDouble(6, this.taxRate);
            pstmt.setString(7, this.status);
            
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.id = rs.getInt(1);
}
}
}
        return this.id;
}

    private Integer update() throws SQLException {
        String sql = "UPDATE cars SET model=?, category=?, daily_price=?, free_km=?, " +
                     "extra_km_charge=?, tax_rate=?, status=? WHERE id=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, this.model);
            pstmt.setString(2, this.category);
            pstmt.setDouble(3, this.dailyPrice);
            pstmt.setInt(4, this.freeKm);
            pstmt.setDouble(5, this.extraKmCharge);
            pstmt.setDouble(6, this.taxRate);
            pstmt.setString(7, this.status);
            pstmt.setInt(8, this.id);
            
            pstmt.executeUpdate();
}
        return this.id;
}

    public static List<K2534814_Car> findAll() throws SQLException {
        List<K2534814_Car> cars = new ArrayList<>();
        String sql = "SELECT * FROM cars ORDER BY id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                cars.add(createFromResultSet(rs));
}
}
        return cars;
}

    public static K2534814_Car findById(int id) throws SQLException {
        String sql = "SELECT * FROM cars WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return createFromResultSet(rs);
}
}
}
        return null;
}

    public static List<K2534814_Car> findAvailableByCategory(String category) throws SQLException {
        List<K2534814_Car> cars = new ArrayList<>();
        String sql = "SELECT * FROM cars WHERE category = ? AND status = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, category);
            pstmt.setString(2, STATUS_AVAILABLE);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    cars.add(createFromResultSet(rs));
}
}
}
        return cars;
}

    public static void updateStatus(int id, String status) throws SQLException {
        String sql = "UPDATE cars SET status = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
}
}

    public void delete() throws SQLException {
        if (this.id == null) {
            throw new IllegalStateException("Cannot delete car without ID");
}
        
        String sql = "DELETE FROM cars WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, this.id);
            pstmt.executeUpdate();
}
}

    private static K2534814_Car createFromResultSet(ResultSet rs) throws SQLException {
        K2534814_Car car = new K2534814_Car();
        car.setId(rs.getInt("id"));
        car.setModel(rs.getString("model"));
        car.setCategory(rs.getString("category"));
        car.setDailyPrice(rs.getDouble("daily_price"));
        car.setFreeKm(rs.getInt("free_km"));
        car.setExtraKmCharge(rs.getDouble("extra_km_charge"));
        car.setTaxRate(rs.getDouble("tax_rate"));
        car.setStatus(rs.getString("status"));
        return car;
}
    
    @Override
    public String toString() {
        return String.format("Car[id=%d, model=%s, category=%s, dailyPrice=%.2f, status=%s]",
                id, model, category, dailyPrice, status);
}
}

