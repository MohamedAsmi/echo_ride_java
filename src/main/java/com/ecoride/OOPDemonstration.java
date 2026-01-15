package com.ecoride;

import com.ecoride.models.*;
import com.ecoride.utils.DatabaseConnection;
import java.sql.SQLException;
import java.time.LocalDate;


public class OOPDemonstration {
    
    public static void main(String[] args) {
        System.out.println("=== ECORIDE OOP DEMONSTRATION ===\n");
        
        if (!DatabaseConnection.testConnection()) {
            System.err.println("Database connection failed. Please check configuration.");
            return;
        }
        
        try {
            demonstrateCustomerOOP();
            demonstrateCarOOP();
            demonstrateReservationOOP();
            demonstrateInvoiceOOP();
            demonstrateValidation();
            demonstrateObjectRelationships();
            
            System.out.println("\n=== ALL OOP DEMONSTRATIONS COMPLETED ===");
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    

    private static void demonstrateCustomerOOP() throws SQLException {
        System.out.println("TEST 1: Customer Object - Encapsulation");
        System.out.println("----------------------------------------");
        
        K2534814_Customer customer = new K2534814_Customer();
        customer.setNicPassport("199512345678");
        customer.setName("John Doe");
        customer.setPhone("+94771234567");
        customer.setEmail("john.doe@example.com");
        
        System.out.println("Customer created successfully!");
        System.out.println("Name: " + customer.getName());
        System.out.println("Email: " + customer.getEmail());
        System.out.println("NIC: " + customer.getNicPassport());
     
        try {
            customer.setEmail("invalid-email");
        } catch (IllegalArgumentException e) {
            System.out.println("Validation works! Error: " + e.getMessage());
        }
        
        System.out.println();
    }
    

    private static void demonstrateCarOOP() throws SQLException {
        System.out.println("TEST 2: Car Object - Business Logic Methods");
        System.out.println("--------------------------------------------");
        
        K2534814_Car car = new K2534814_Car();
        car.setModel("Toyota Prius");
        car.setCategory("Hybrid");
        car.setDailyPrice(7500.00);
        car.setFreeKm(150);
        car.setExtraKmCharge(60.00);
        car.setTaxRate(12.0);
        car.setStatus(K2534814_Car.STATUS_AVAILABLE);
        
        System.out.println("Car instantiated: " + car.getModel());
        System.out.println("Status: " + car.getStatus());
        System.out.println("Is Available? " + (car.isAvailable() ? "Yes" : "No"));

        int rentalDays = 5;
        double baseCost = car.calculateBaseCost(rentalDays);
        System.out.println(String.format("Base cost for %d days: LKR %.2f", rentalDays, baseCost));
        
        int totalKm = 800;
        double extraCharge = car.calculateExtraKmCharge(totalKm, rentalDays);
        System.out.println(String.format("Extra km charge for %d km: LKR %.2f", totalKm, extraCharge));
        
        System.out.println("Testing status change...");
        car.setStatus(K2534814_Car.STATUS_RESERVED);
        System.out.println("New status: " + car.getStatus());
        
        System.out.println();
    }
    

    private static void demonstrateReservationOOP() throws SQLException {
        System.out.println("TEST 3: Reservation Object - Date Validation");
        System.out.println("---------------------------------------------");
        
        K2534814_Reservation reservation = new K2534814_Reservation();
        reservation.setCustomerId(1);
        reservation.setCategory("Hybrid");
        reservation.setTotalKm(450);
        
        LocalDate startDate = LocalDate.now().plusDays(4);
        LocalDate endDate = LocalDate.now().plusDays(9);
        reservation.setDates(startDate, endDate);
        
        System.out.println("Reservation created!");
        System.out.println("Start: " + reservation.getStartDate());
        System.out.println("End: " + reservation.getEndDate());
        System.out.println("Days: " + reservation.getDays());
        System.out.println(String.format("Deposit: LKR %.2f", reservation.getDeposit()));
      
        try {
            reservation.setDates(LocalDate.of(2020, 1, 1), LocalDate.of(2020, 1, 5));
        } catch (IllegalArgumentException e) {
            System.out.println("Date validation works! Error: " + e.getMessage());
        }
        
        System.out.println();
    }
    

    private static void demonstrateInvoiceOOP() throws SQLException {
        System.out.println("TEST 4: Invoice Object - Calculation Methods");
        System.out.println("---------------------------------------------");
        
        K2534814_Invoice invoice = new K2534814_Invoice();
        
        double basePrice = 52500.00;
        int days = 7;
        double discount = invoice.calculateDiscount(basePrice, days);
        System.out.println(String.format("Base price for %d days: LKR %.2f", days, basePrice));
        System.out.println(String.format("Long rental discount: LKR %.2f", discount));
        
        int totalKm = 1100;
        int freeKmPerDay = 150;
        double extraKmRate = 60.00;
        double extraCharge = invoice.calculateExtraKmCharge(totalKm, freeKmPerDay, days, extraKmRate);
        System.out.println(String.format("Extra km charge: LKR %.2f", extraCharge));
        
        double taxableAmount = (basePrice - discount) + extraCharge;
        double taxRate = 12.0;
        double tax = invoice.calculateTax(taxableAmount, taxRate);
        System.out.println(String.format("Taxable amount: LKR %.2f", taxableAmount));
        System.out.println(String.format("Tax (12%%): LKR %.2f", tax));
        
        System.out.println();
    }
    

    private static void demonstrateValidation() {
        System.out.println("TEST 5: Validation Examples");
        System.out.println("============================");
  
        System.out.println("Test 1: Invalid Email");
        try {
            K2534814_Customer customer = new K2534814_Customer();
            customer.setEmail("not-an-email");
            System.out.println("X Validation failed - email accepted!");
        } catch (IllegalArgumentException e) {
            System.out.println("Validation working: " + e.getMessage());
        }
      
        System.out.println("\nTest 2: Negative Price");
        try {
            K2534814_Car car = new K2534814_Car();
            car.setDailyPrice(-1000);
            System.out.println("X Validation failed - negative price accepted!");
        } catch (IllegalArgumentException e) {
            System.out.println("Validation working: " + e.getMessage());
        }
     
        System.out.println("\nTest 3: Invalid Status");
        try {
            K2534814_Car car = new K2534814_Car();
            car.setStatus("InvalidStatus");
            System.out.println("X Validation failed - invalid status accepted!");
        } catch (IllegalArgumentException e) {
            System.out.println("Validation working: " + e.getMessage());
        }

        System.out.println("\nTest 4: Past Date");
        try {
            K2534814_Reservation reservation = new K2534814_Reservation();
            reservation.setDates(LocalDate.of(2020, 1, 1), LocalDate.of(2020, 1, 5));
            System.out.println("X Validation failed - past date accepted!");
        } catch (IllegalArgumentException e) {
            System.out.println("Validation working: " + e.getMessage());
        }
        
        System.out.println();
    }

    private static void demonstrateObjectRelationships() {
        System.out.println("TEST 6: Object Relationships");
        System.out.println("=============================");
        System.out.println("Demonstrating associations between objects:");
        System.out.println("- Customer HAS-MANY Reservations");
        System.out.println("- Reservation BELONGS-TO Customer");
        System.out.println("- Reservation BELONGS-TO Car");
        System.out.println("- Car HAS-MANY Reservations");
        System.out.println("- Invoice BELONGS-TO Reservation");

        K2534814_Customer customer = new K2534814_Customer("987654321V", "Jane Smith", "+94777654321", "jane.smith@example.com");
        K2534814_Car car = new K2534814_Car("Honda Civic", "Compact Petrol Car", 5000.00, 100, 50.00, 10.0, K2534814_Car.STATUS_AVAILABLE);
        
        System.out.println("\nObjects created:");
        System.out.println("- Customer: " + customer.getName());
        System.out.println("- Car: " + car.getModel() + " (" + car.getCategory() + ")");
        System.out.println("\nThis demonstrates object composition and relationships!");
        
        System.out.println();
    }
}

