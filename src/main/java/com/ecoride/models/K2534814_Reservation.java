package com.ecoride.models;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import com.ecoride.utils.DatabaseConnection;

public class K2534814_Reservation {
    
    public static final double DEPOSIT = 5000.0;
    public static final String STATUS_CONFIRMED = "Confirmed";
    public static final String STATUS_COMPLETED = "Completed";
    public static final String STATUS_CANCELLED = "Cancelled";
    
    private Integer id;
    private String bookingId;
    private Integer customerId;
    private Integer carId;
    private String category;
    private LocalDate startDate;
    private LocalDate endDate;
    private int days;
    private int totalKm;
    private double deposit;
    private String status;
    private Timestamp createdAt;
    
    public K2534814_Reservation() {
        this.deposit = DEPOSIT;
        this.status = STATUS_CONFIRMED;
        this.createdAt = new Timestamp(System.currentTimeMillis());
}

    public K2534814_Reservation(Integer customerId, String category, LocalDate startDate, 
                      LocalDate endDate, int totalKm) {
        this();
        this.customerId = customerId;
        this.category = category;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalKm = totalKm;
        this.days = calculateDays();
}

    public Integer getId() { return id;}

    public String getBookingId() { return bookingId;}

    public Integer getCustomerId() { return customerId;}

    public Integer getCarId() { return carId;}

    public String getCategory() { return category;}

    public LocalDate getStartDate() { return startDate;}

    public LocalDate getEndDate() { return endDate;}

    public int getDays() { return days;}

    public int getTotalKm() { return totalKm;}

    public double getDeposit() { return deposit;}

    public String getStatus() { return status;}

    public Timestamp getCreatedAt() { return createdAt;}

    public void setId(Integer id) { this.id = id;}

    public void setBookingId(String bookingId) { this.bookingId = bookingId;}

    public void setCustomerId(Integer customerId) { this.customerId = customerId;}

    public void setCarId(Integer carId) { this.carId = carId;}

    public void setCategory(String category) { this.category = category;}

    public void setTotalKm(int totalKm) { this.totalKm = totalKm;}

    public void setStatus(String status) { this.status = status;}

    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt;}

    public void setDates(LocalDate startDate, LocalDate endDate) {
        LocalDate now = LocalDate.now();
        
        if (startDate.isBefore(now)) {
            throw new IllegalArgumentException("Start date cannot be in the past");
}
        if (endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
            throw new IllegalArgumentException("End date must be after start date");
}
        
        long daysUntilStart = ChronoUnit.DAYS.between(now, startDate);
        if (daysUntilStart < 3) {
            throw new IllegalArgumentException("Booking must be made at least 3 days in advance");
}
        
        this.startDate = startDate;
        this.endDate = endDate;
        this.days = calculateDays();
}

    public void setDays(int days) {
        this.days = days;
}

    public int calculateDays() {
        if (startDate == null || endDate == null) {
            return 0;
}
        return (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
}

    private String generateBookingId() {
        return "B" + System.currentTimeMillis() + (int)(Math.random() * 900 + 100);
}

    private K2534814_Car findAvailableCar() throws SQLException {
        List<K2534814_Car> cars = K2534814_Car.findAvailableByCategory(this.category);
        if (cars.isEmpty()) {
            throw new RuntimeException("No available car found for category " + this.category);
}
        return cars.get(0);
}

    public Integer save() throws SQLException {
        if (this.id == null) {
            return insert();
} else {
            return update();
}
}

    private Integer insert() throws SQLException {
        if (this.days <= 0) {
            throw new IllegalArgumentException("Invalid rental period");
}
        
        if (this.carId == null) {
            K2534814_Car car = findAvailableCar();
            this.carId = car.getId();
}
        
        this.bookingId = generateBookingId();
        this.createdAt = new Timestamp(System.currentTimeMillis());
        this.deposit = DEPOSIT;
        this.status = STATUS_CONFIRMED;
        
        String sql = "INSERT INTO reservations (booking_id, customer_id, car_id, category, " +
                     "start_date, end_date, days, total_km, deposit, status, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, this.bookingId);
            pstmt.setInt(2, this.customerId);
            pstmt.setInt(3, this.carId);
            pstmt.setString(4, this.category);
            pstmt.setDate(5, Date.valueOf(this.startDate));
            pstmt.setDate(6, Date.valueOf(this.endDate));
            pstmt.setInt(7, this.days);
            pstmt.setInt(8, this.totalKm);
            pstmt.setDouble(9, this.deposit);
            pstmt.setString(10, this.status);
            pstmt.setTimestamp(11, this.createdAt);
            
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.id = rs.getInt(1);
}
}
}
        
        K2534814_Car.updateStatus(this.carId, K2534814_Car.STATUS_RESERVED);
        
        return this.id;
}

    private Integer update() throws SQLException {
        String sql = "UPDATE reservations SET total_km=?, status=? WHERE id=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, this.totalKm);
            pstmt.setString(2, this.status);
            pstmt.setInt(3, this.id);
            
            pstmt.executeUpdate();
}
        return this.id;
}

    public boolean complete() throws SQLException {
        this.status = STATUS_COMPLETED;
        save();
        K2534814_Car.updateStatus(this.carId, K2534814_Car.STATUS_AVAILABLE);
        return true;
}

    public boolean cancel() throws SQLException {
        long daysSinceBooking = ChronoUnit.DAYS.between(this.createdAt.toLocalDateTime().toLocalDate(), LocalDate.now());
        if (daysSinceBooking > 2) {
            throw new IllegalStateException("Cannot cancel reservation after 2 days from booking date");
}
        
        this.status = STATUS_CANCELLED;
        save();
        K2534814_Car.updateStatus(this.carId, K2534814_Car.STATUS_AVAILABLE);
        return true;
}

    public void updateReservation(int totalKm) throws SQLException {
        long daysSinceBooking = ChronoUnit.DAYS.between(this.createdAt.toLocalDateTime().toLocalDate(), LocalDate.now());
        if (daysSinceBooking > 2) {
            throw new IllegalStateException("Cannot update reservation after 2 days from booking date");
}
        
        this.totalKm = totalKm;
        save();
}

    public boolean canModify() {
        long daysSinceBooking = ChronoUnit.DAYS.between(this.createdAt.toLocalDateTime().toLocalDate(), LocalDate.now());
        return daysSinceBooking <= 2;
}

    public static K2534814_Reservation findById(int id) throws SQLException {
        String sql = "SELECT * FROM reservations WHERE id = ?";
        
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

    public static K2534814_Reservation findByBookingId(String bookingId) throws SQLException {
        String sql = "SELECT * FROM reservations WHERE booking_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, bookingId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return createFromResultSet(rs);
}
}
}
        return null;
}

    public static List<K2534814_Reservation> findByDate(LocalDate date) throws SQLException {
        List<K2534814_Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE start_date = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDate(1, Date.valueOf(date));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    reservations.add(createFromResultSet(rs));
}
}
}
        return reservations;
}

    private static K2534814_Reservation createFromResultSet(ResultSet rs) throws SQLException {
        K2534814_Reservation reservation = new K2534814_Reservation();
        reservation.setId(rs.getInt("id"));
        reservation.setBookingId(rs.getString("booking_id"));
        reservation.setCustomerId(rs.getInt("customer_id"));
        reservation.setCarId(rs.getInt("car_id"));
        reservation.setCategory(rs.getString("category"));
        reservation.startDate = rs.getDate("start_date").toLocalDate();
        reservation.endDate = rs.getDate("end_date").toLocalDate();
        reservation.setDays(rs.getInt("days"));
        reservation.setTotalKm(rs.getInt("total_km"));
        reservation.deposit = rs.getDouble("deposit");
        reservation.setStatus(rs.getString("status"));
        reservation.setCreatedAt(rs.getTimestamp("created_at"));
        return reservation;
}

    public static List<K2534814_Reservation> findAll() throws SQLException {
        List<K2534814_Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                reservations.add(createFromResultSet(rs));
}
}
        return reservations;
}
    
    @Override
    public String toString() {
        return String.format("Reservation[id=%d, bookingId=%s, customerId=%d, carId=%d, days=%d, status=%s]",
                id, bookingId, customerId, carId, days, status);
}
}

