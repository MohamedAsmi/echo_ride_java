package com.ecoride.models;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import com.ecoride.utils.DatabaseConnection;

public class K2534814_Customer {
    
    // Private properties for encapsulation
    private Integer id;
    private String nicPassport;
    private String name;
    private String phone;
    private String email;
    private Timestamp createdAt;
    
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    
    public K2534814_Customer() {
        this.createdAt = new Timestamp(System.currentTimeMillis());
    }

        public K2534814_Customer(String nicPassport, String name, String phone, String email) {
            this();
            this.nicPassport = nicPassport;
            this.name = name;
            this.phone = phone;
            this.email = email;
    }

    public Integer getId() { return id;}

    public String getNicPassport() { return nicPassport;}

    public String getName() { return name;}

    public String getPhone() { return phone;}

    public String getEmail() { return email;}

    public Timestamp getCreatedAt() { return createdAt;}

    public void setId(Integer id) { this.id = id;}

    public void setNicPassport(String nicPassport) {
            if (nicPassport == null || nicPassport.trim().isEmpty()) {
                throw new IllegalArgumentException("NIC/Passport cannot be empty");
    }
            this.nicPassport = nicPassport;
    }

        public void setName(String name) {
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Name cannot be empty");
    }
            this.name = name;
    }

        public void setPhone(String phone) {
            this.phone = phone;
    }

    public void setEmail(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Invalid email format");
        }
        this.email = email;
    }

        public void setCreatedAt(Timestamp createdAt) {
            this.createdAt = createdAt;
    }

        public boolean validate() {
            if (nicPassport == null || nicPassport.trim().isEmpty()) {
                throw new IllegalArgumentException("NIC/Passport is required");
    }
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Name is required");
    }
            if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
                throw new IllegalArgumentException("Valid email is required");
    }
            return true;
    }

        public Integer save() throws SQLException {
            validate();
            if (this.id == null) {
                return insert();
    } else {
                return update();
    }
    }

        private Integer insert() throws SQLException {
            String sql = "INSERT INTO customers (nic_passport, name, phone, email, created_at) " +
                        "VALUES (?, ?, ?, ?, ?)";
            
            try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                
                this.createdAt = new Timestamp(System.currentTimeMillis());
                
                pstmt.setString(1, this.nicPassport);
                pstmt.setString(2, this.name);
                pstmt.setString(3, this.phone);
                pstmt.setString(4, this.email);
                pstmt.setTimestamp(5, this.createdAt);
                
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
            String sql = "UPDATE customers SET nic_passport=?, name=?, phone=?, email=? WHERE id=?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, this.nicPassport);
                pstmt.setString(2, this.name);
                pstmt.setString(3, this.phone);
                pstmt.setString(4, this.email);
                pstmt.setInt(5, this.id);
                
                pstmt.executeUpdate();
    }
            return this.id;
    }

        public static List<K2534814_Customer> findAll() throws SQLException {
            List<K2534814_Customer> customers = new ArrayList<>();
            String sql = "SELECT * FROM customers ORDER BY id";
            
            try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
                
                while (rs.next()) {
                    customers.add(createFromResultSet(rs));
    }
    }
            return customers;
    }

        public static K2534814_Customer findById(int id) throws SQLException {
            String sql = "SELECT * FROM customers WHERE id = ?";
            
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

        public static List<K2534814_Customer> findByNameOrId(String term) throws SQLException {
            List<K2534814_Customer> customers = new ArrayList<>();
            String sql = "SELECT * FROM customers WHERE name LIKE ? OR id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, "%" + term + "%");
                
                // Try to parse as integer for ID search
                try {
                    int id = Integer.parseInt(term);
                    pstmt.setInt(2, id);
    } catch (NumberFormatException e) {
                    pstmt.setInt(2, -1); // Set to -1 if not a number
    }
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        customers.add(createFromResultSet(rs));
    }
    }
    }
            return customers;
    }

        private static K2534814_Customer createFromResultSet(ResultSet rs) throws SQLException {
            K2534814_Customer customer = new K2534814_Customer();
            customer.setId(rs.getInt("id"));
            customer.setNicPassport(rs.getString("nic_passport"));
            customer.setName(rs.getString("name"));
            customer.setPhone(rs.getString("phone"));
            customer.setEmail(rs.getString("email"));
            customer.setCreatedAt(rs.getTimestamp("created_at"));
            return customer;
    }
        
        @Override
        public String toString() {
            return String.format("Customer[id=%d, name=%s, email=%s, nic=%s]",
                    id, name, email, nicPassport);
    }
    }

