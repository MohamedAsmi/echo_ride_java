package com.ecoride.models;

import java.sql.*;
import com.ecoride.utils.DatabaseConnection;


public class K2534814_Invoice {
    
    public static final int LONG_RENTAL_DAYS = 7;
    public static final double LONG_RENTAL_DISCOUNT = 0.10; 
    private Integer id;
    private Integer reservationId;
    private Integer customerId;
    private Integer carId;
    private double basePrice;
    private double extraKmCharge;
    private double discount;
    private double tax;
    private double deposit;
    private double total;
    private Timestamp createdAt;
    

    public K2534814_Invoice() {
        this.createdAt = new Timestamp(System.currentTimeMillis());
}

    public Integer getId() { return id;}

    public Integer getReservationId() { return reservationId;}

    public Integer getCustomerId() { return customerId;}

    public Integer getCarId() { return carId;}

    public double getBasePrice() { return basePrice;}

    public double getExtraKmCharge() { return extraKmCharge;}

    public double getDiscount() { return discount;}

    public double getTax() { return tax;}

    public double getDeposit() { return deposit;}

    public double getTotal() { return total;}

    public Timestamp getCreatedAt() { return createdAt;}

    public void setId(Integer id) { this.id = id;}

    public void setReservationId(Integer reservationId) { this.reservationId = reservationId;}

    public void setCustomerId(Integer customerId) { this.customerId = customerId;}

    public void setCarId(Integer carId) { this.carId = carId;}

    public void setBasePrice(double basePrice) { this.basePrice = basePrice;}

    public void setExtraKmCharge(double extraKmCharge) { this.extraKmCharge = extraKmCharge;}

    public void setDiscount(double discount) { this.discount = discount;}

    public void setTax(double tax) { this.tax = tax;}

    public void setDeposit(double deposit) { this.deposit = deposit;}

    public void setTotal(double total) { this.total = total;}

    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt;}

    public double calculateDiscount(double basePrice, int days) {
        if (days >= LONG_RENTAL_DAYS) {
            return basePrice * LONG_RENTAL_DISCOUNT;
}
        return 0.0;
}

    public double calculateExtraKmCharge(int totalKm, int freeKmPerDay, int days, double extraKmRate) {
        int freeTotal = freeKmPerDay * days;
        int extraKm = Math.max(0, totalKm - freeTotal);
        return extraKm * extraKmRate;
}

    public double calculateTax(double taxableAmount, double taxRate) {
        return taxableAmount * (taxRate / 100.0);
}

    public double getSubtotal() {
        return (this.basePrice - this.discount) + this.extraKmCharge;
}

    public double getGrandTotal() {
        return Math.max(0, getSubtotal() + this.tax);
}

    public Integer save() throws SQLException {
        if (this.id == null) {
            return insert();
} else {
            return update();
}
}

    private Integer insert() throws SQLException {
        String sql = "INSERT INTO invoices (reservation_id, customer_id, car_id, base_price, " +
                     "extra_km_charge, discount, tax, total_amount) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            this.createdAt = new Timestamp(System.currentTimeMillis());
            
            pstmt.setInt(1, this.reservationId);
            pstmt.setInt(2, this.customerId);
            pstmt.setInt(3, this.carId);
            pstmt.setDouble(4, this.basePrice);
            pstmt.setDouble(5, this.extraKmCharge);
            pstmt.setDouble(6, this.discount);
            pstmt.setDouble(7, this.tax);
            pstmt.setDouble(8, this.total);
            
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
        String sql = "UPDATE invoices SET customer_id=?, car_id=?, base_price=?, " +
                     "extra_km_charge=?, discount=?, tax=?, total_amount=? WHERE id=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, this.customerId);
            pstmt.setInt(2, this.carId);
            pstmt.setDouble(3, this.basePrice);
            pstmt.setDouble(4, this.extraKmCharge);
            pstmt.setDouble(5, this.discount);
            pstmt.setDouble(6, this.tax);
            pstmt.setDouble(7, this.total);
            pstmt.setInt(8, this.id);
            
            pstmt.executeUpdate();
}
        return this.id;
}

    public static K2534814_Invoice generateFromReservation(int reservationId) throws SQLException {
        K2534814_Reservation reservation = K2534814_Reservation.findById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("Reservation not found");
}
        
        K2534814_Car car = K2534814_Car.findById(reservation.getCarId());
        if (car == null) {
            throw new RuntimeException("Car not found");
}
        
        K2534814_Invoice invoice = new K2534814_Invoice();
        invoice.reservationId = reservationId;
        invoice.customerId = reservation.getCustomerId();
        invoice.carId = reservation.getCarId();
        
        int days = reservation.getDays();
        invoice.basePrice = car.calculateBaseCost(days);
        
        invoice.discount = invoice.calculateDiscount(invoice.basePrice, days);
        
        invoice.extraKmCharge = invoice.calculateExtraKmCharge(
            reservation.getTotalKm(),
            car.getFreeKm(),
            days,
            car.getExtraKmCharge()
        );
        
        double taxable = (invoice.basePrice - invoice.discount) + invoice.extraKmCharge;
        invoice.tax = invoice.calculateTax(taxable, car.getTaxRate());
        
        invoice.total = Math.max(0, taxable + invoice.tax);
        
        invoice.save();
        
        return invoice;
}

    public static K2534814_Invoice findById(int id) throws SQLException {
        String sql = "SELECT * FROM invoices WHERE id = ?";
        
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

    public static K2534814_Invoice findByReservationId(int reservationId) throws SQLException {
        String sql = "SELECT * FROM invoices WHERE reservation_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, reservationId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return createFromResultSet(rs);
}
}
}
        return null;
}

    private static K2534814_Invoice createFromResultSet(ResultSet rs) throws SQLException {
        K2534814_Invoice invoice = new K2534814_Invoice();
        invoice.setId(rs.getInt("id"));
        invoice.setReservationId(rs.getInt("reservation_id"));
        invoice.setCustomerId(rs.getInt("customer_id"));
        invoice.setCarId(rs.getInt("car_id"));
        invoice.setBasePrice(rs.getDouble("base_price"));
        invoice.setExtraKmCharge(rs.getDouble("extra_km_charge"));
        invoice.setDiscount(rs.getDouble("discount"));
        invoice.setTax(rs.getDouble("tax"));
        invoice.setTotal(rs.getDouble("total_amount"));
        return invoice;
}

    public void printInvoice() {
        System.out.println("\n========== INVOICE ==========");
        System.out.println("Invoice ID: " + id);
        System.out.println("Reservation ID: " + reservationId);
        System.out.println("-----------------------------");
        System.out.println(String.format("Base Price:      LKR %.2f", basePrice));
        System.out.println(String.format("Discount:       -LKR %.2f", discount));
        System.out.println(String.format("Extra KM Charge: LKR %.2f", extraKmCharge));
        System.out.println("-----------------------------");
        System.out.println(String.format("Subtotal:        LKR %.2f", getSubtotal()));
        System.out.println(String.format("Tax:             LKR %.2f", tax));
        System.out.println(String.format("Deposit:        -LKR %.2f", deposit));
        System.out.println("=============================");
        System.out.println(String.format("TOTAL:           LKR %.2f", total));
        System.out.println("=============================\n");
}
    
    @Override
    public String toString() {
        return String.format("Invoice[id=%d, reservationId=%d, total=%.2f]",
                id, reservationId, total);
}
}

