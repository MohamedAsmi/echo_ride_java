package com.ecoride;

import com.ecoride.models.*;
import com.ecoride.utils.DatabaseConnection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;


public class EcoRideApplication {
    
    private static Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   ECORIDE CAR RENTAL SYSTEM - JAVA   ");
        System.out.println("   Object-Oriented Programming Demo   ");
        System.out.println("========================================\n");
        if (!DatabaseConnection.testConnection()) {
            System.err.println("Database connection failed!");
            System.err.println("Please check database.properties configuration.");
            return;
        }

        System.out.println("Database connected successfully!\n");
        
        boolean running = true;
        while (running) {
            displayMainMenu();
            int choice = getIntInput("Enter your choice: ");
            
            try {
                switch (choice) {
                    case 1:
                        customerManagement();
                        break;
                    case 2:
                        carManagement();
                        break;
                    case 3:
                        reservationManagement();
                        break;
                    case 4:
                        invoiceManagement();
                        break;
                    case 5:
                        runOOPDemonstration();
                        break;
                    case 0:
                        running = false;
                        System.out.println("\nThank you for using EcoRide!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.\n");
                }
            } catch (Exception e) {
                System.err.println("\nError: " + e.getMessage());
                System.out.println();
            }
        }
        
        scanner.close();
       
    }
    
    private static void displayMainMenu() {
        System.out.println("============================================");
        System.out.println("              MAIN MENU                     ");
        System.out.println("============================================");
        System.out.println(" 1. Customer Management                    ");
        System.out.println(" 2. Car Management                         ");
        System.out.println(" 3. Reservation Management                 ");
        System.out.println(" 4. Invoice Management                     ");
        System.out.println(" 5. Run OOP Demonstration                  ");
        System.out.println(" 0. Exit                                   ");
        System.out.println("============================================");
    }

    private static void customerManagement() throws SQLException {
        System.out.println("\n=== CUSTOMER MANAGEMENT ===");
        System.out.println("1. View All Customers");
        System.out.println("2. Add New Customer");
        System.out.println("3. Find Customer");
        System.out.println("0. Back");
        
        int choice = getIntInput("Enter choice: ");
        
        switch (choice) {
            case 1:
                viewAllCustomers();
                break;
            case 2:
                addNewCustomer();
                break;
            case 3:
                findCustomer();
                break;
        }
    }
    
    private static void viewAllCustomers() throws SQLException {
        List<K2534814_Customer> customers = K2534814_Customer.findAll();
        
        if (customers.isEmpty()) {
            System.out.println("\nNo customers found.\n");
            return;
        }
        
        System.out.println("\n=================== ALL CUSTOMERS ====================");
        System.out.printf("%-5s %-15s %-25s %-15s %-30s%n", "ID", "NIC/Passport", "Name", "Phone", "Email");
        System.out.println("------------------------------------------------------");
        
        for (K2534814_Customer customer : customers) {
            System.out.printf("%-5d %-15s %-25s %-15s %-30s%n",
                customer.getId(),
                customer.getNicPassport(),
                customer.getName(),
                customer.getPhone(),
                customer.getEmail()
            );
        }
        System.out.println();
    }
    
    private static void addNewCustomer() throws SQLException {
        System.out.println("\n=== ADD NEW CUSTOMER ===");
        
        String nic = getStringInput("NIC/Passport: ");
        String name = getStringInput("Name: ");
        String phone = getStringInput("Phone: ");
        String email = getStringInput("Email: ");
        
        K2534814_Customer customer = new K2534814_Customer(nic, name, phone, email);
   
        if (customer.validate()) {
            customer.save();
            System.out.println("Customer added successfully! ID: " + customer.getId() + "\n");
        } else {
            System.out.println("Customer validation failed.\n");
        }
    }
    
    private static void findCustomer() throws SQLException {
        String search = getStringInput("Enter NIC/Passport or Name: ");
        List<K2534814_Customer> customers = K2534814_Customer.findByNameOrId(search);
        
        if (customers.isEmpty()) {
            System.out.println("No customers found.\n");
            return;
        }
        
        System.out.println("\n=== SEARCH RESULTS ===");
        for (K2534814_Customer customer : customers) {
            System.out.println("ID: " + customer.getId());
            System.out.println("NIC/Passport: " + customer.getNicPassport());
            System.out.println("Name: " + customer.getName());
            System.out.println("Phone: " + customer.getPhone());
            System.out.println("Email: " + customer.getEmail());
            System.out.println("---------------");
        }
        System.out.println();
    }
    
    
    private static void carManagement() throws SQLException {
        System.out.println("\n=== CAR MANAGEMENT ===");
        System.out.println("1. View All Cars");
        System.out.println("2. View Available Cars");
        System.out.println("3. Add New Car");
        System.out.println("4. Update Car Status");
        System.out.println("0. Back");
        
        int choice = getIntInput("Enter choice: ");
        
        switch (choice) {
            case 1:
                viewAllCars();
                break;
            case 2:
                viewAvailableCars();
                break;
            case 3:
                addNewCar();
                break;
            case 4:
                updateCarStatus();
                break;
        }
    }
    
    private static void viewAllCars() throws SQLException {
        List<K2534814_Car> cars = K2534814_Car.findAll();
        
        if (cars.isEmpty()) {
            System.out.println("\nNo cars found.\n");
            return;
        }
        
        System.out.println("\n======================= ALL CARS ========================");
        System.out.printf("%-5s %-20s %-25s %-10s %-12s%n", "ID", "Model", "Category", "Price/Day", "Status");
        System.out.println("---------------------------------------------------------");
        
        for (K2534814_Car car : cars) {
            System.out.printf("%-5d %-20s %-25s LKR %-10.2f %-12s%n",
                car.getId(),
                car.getModel(),
                car.getCategory(),
                car.getDailyPrice(),
                car.getStatus()
            );
        }
        System.out.println();
    }
    
    private static void viewAvailableCars() throws SQLException {
        System.out.println("\n=== AVAILABLE CARS BY CATEGORY ===");
        System.out.println("1. Compact Petrol Car");
        System.out.println("2. Hybrid");
        System.out.println("3. Electric");
        System.out.println("4. Luxury SUV");
        
        int choice = getIntInput("Select category: ");
        String category = "";
        
        switch (choice) {
            case 1: category = "Compact Petrol Car"; break;
            case 2: category = "Hybrid"; break;
            case 3: category = "Electric"; break;
            case 4: category = "Luxury SUV"; break;
            default:
                System.out.println("Invalid category.\n");
                return;
        }
        
        List<K2534814_Car> cars = K2534814_Car.findAvailableByCategory(category);
        
        if (cars.isEmpty()) {
            System.out.println("\nNo available cars in this category.\n");
            return;
        }
        
        System.out.println("\n=== AVAILABLE " + category.toUpperCase() + " ===");
        for (K2534814_Car car : cars) {
            System.out.println("ID: " + car.getId());
            System.out.println("Model: " + car.getModel());
            System.out.printf("Price: LKR %.2f/day%n", car.getDailyPrice());
            System.out.printf("Free KM: %d km/day%n", car.getFreeKm());
            System.out.printf("Extra KM charge: LKR %.2f/km%n", car.getExtraKmCharge());
            System.out.println("---------------");
        }
        System.out.println();
    }
    
    private static void addNewCar() throws SQLException {
        System.out.println("\n=== ADD NEW CAR ===");
        
        String model = getStringInput("Model: ");
        System.out.println("Categories: Compact Petrol Car, Hybrid, Electric, Luxury SUV");
        String category = getStringInput("Category: ");
        double dailyPrice = getDoubleInput("Daily Price (LKR): ");
        int freeKm = getIntInput("Free KM per day: ");
        double extraKmCharge = getDoubleInput("Extra KM charge (LKR/km): ");
        double taxRate = getDoubleInput("Tax Rate (%): ");
        
        K2534814_Car car = new K2534814_Car(model, category, dailyPrice, freeKm, extraKmCharge, taxRate, K2534814_Car.STATUS_AVAILABLE);
        car.save();
        
        System.out.println("Car added successfully! ID: " + car.getId() + "\n");
    }
    
    private static void updateCarStatus() throws SQLException {
        int carId = getIntInput("Enter Car ID: ");
        K2534814_Car car = K2534814_Car.findById(carId);
        
        if (car == null) {
            System.out.println("Car not found.\n");
            return;
        }
        
        System.out.println("Current status: " + car.getStatus());
        System.out.println("1. " + K2534814_Car.STATUS_AVAILABLE);
        System.out.println("2. " + K2534814_Car.STATUS_RESERVED);
        System.out.println("3. " + K2534814_Car.STATUS_MAINTENANCE);
        
        int choice = getIntInput("Select new status: ");
        String newStatus = "";
        
        switch (choice) {
            case 1: newStatus = K2534814_Car.STATUS_AVAILABLE; break;
            case 2: newStatus = K2534814_Car.STATUS_RESERVED; break;
            case 3: newStatus = K2534814_Car.STATUS_MAINTENANCE; break;
            default:
                System.out.println("Invalid choice.\n");
                return;
        }
        
        car.setStatus(newStatus);
        car.save();
        System.out.println("Car status updated successfully!\n");
    }
    
    
    private static void reservationManagement() throws SQLException {
        System.out.println("\n=== RESERVATION MANAGEMENT ===");
        System.out.println("1. Create New Reservation");
        System.out.println("2. View All Reservations");
        System.out.println("3. Complete Reservation");
        System.out.println("4. Cancel Reservation");
        System.out.println("0. Back");
        
        int choice = getIntInput("Enter choice: ");
        
        switch (choice) {
            case 1:
                createReservation();
                break;
            case 2:
                viewAllReservations();
                break;
            case 3:
                completeReservation();
                break;
            case 4:
                cancelReservation();
                break;
        }
    }
    
    private static void createReservation() throws SQLException {
        System.out.println("\n=== CREATE NEW RESERVATION ===");
        
        int customerId = getIntInput("Customer ID: ");
        System.out.println("Categories: 1=Compact Petrol, 2=Hybrid, 3=Electric, 4=Luxury SUV");
        int catChoice = getIntInput("Select category: ");
        
        String category = "";
        switch (catChoice) {
            case 1: category = "Compact Petrol Car"; break;
            case 2: category = "Hybrid"; break;
            case 3: category = "Electric"; break;
            case 4: category = "Luxury SUV"; break;
            default:
                System.out.println("Invalid category.\n");
                return;
        }
        
        System.out.println("Start date (yyyy-mm-dd, must be at least 3 days from today): ");
        String startDateStr = scanner.nextLine();
        LocalDate startDate = LocalDate.parse(startDateStr, DATE_FORMAT);
        
        System.out.println("End date (yyyy-mm-dd): ");
        String endDateStr = scanner.nextLine();
        LocalDate endDate = LocalDate.parse(endDateStr, DATE_FORMAT);
        
        int totalKm = getIntInput("Expected total KM: ");
        
        K2534814_Reservation reservation = new K2534814_Reservation();
        reservation.setCustomerId(customerId);
        reservation.setCategory(category);
        reservation.setDates(startDate, endDate);
        reservation.setTotalKm(totalKm);
        
        Integer savedId = reservation.save();
        if (savedId != null && savedId > 0) {
            System.out.println("Reservation created successfully!");
            System.out.println("Booking ID: " + reservation.getBookingId());
            System.out.println("Assigned Car ID: " + reservation.getCarId());
            System.out.printf("Deposit required: LKR %.2f%n%n", reservation.getDeposit());
        } else {
            System.out.println("No available cars in this category.\n");
        }
    }
    
    private static void viewAllReservations() throws SQLException {
        List<K2534814_Reservation> reservations = K2534814_Reservation.findAll();
        
        if (reservations.isEmpty()) {
            System.out.println("\nNo reservations found.\n");
            return;
        }
        
        System.out.println("\n==================== ALL RESERVATIONS ====================");
        System.out.printf("%-5s %-15s %-12s %-12s %-8s %-15s%n", 
            "ID", "Booking ID", "Start Date", "End Date", "Days", "Status");
        System.out.println("----------------------------------------------------------");
        
        for (K2534814_Reservation reservation : reservations) {
            System.out.printf("%-5d %-15s %-12s %-12s %-8d %-15s%n",
                reservation.getId(),
                reservation.getBookingId(),
                reservation.getStartDate(),
                reservation.getEndDate(),
                reservation.getDays(),
                reservation.getStatus()
            );
        }
        System.out.println();
    }
    
    private static void completeReservation() throws SQLException {
        int reservationId = getIntInput("Enter Reservation ID: ");
        K2534814_Reservation reservation = K2534814_Reservation.findById(reservationId);
        
        if (reservation == null) {
            System.out.println("Reservation not found.\n");
            return;
        }
        
        reservation.complete();
        System.out.println("Reservation completed successfully!\n");
    }
    
    private static void cancelReservation() throws SQLException {
        int reservationId = getIntInput("Enter Reservation ID: ");
        K2534814_Reservation reservation = K2534814_Reservation.findById(reservationId);
        
        if (reservation == null) {
            System.out.println("Reservation not found.\n");
            return;
        }
        
        reservation.cancel();
        System.out.println("Reservation cancelled successfully!\n");
    }
    
    private static void invoiceManagement() throws SQLException {
        System.out.println("\n=== INVOICE MANAGEMENT ===");
        System.out.println("1. Generate Invoice");
        System.out.println("2. View Invoice");
        System.out.println("0. Back");
        
        int choice = getIntInput("Enter choice: ");
        
        switch (choice) {
            case 1:
                generateInvoice();
                break;
            case 2:
                viewInvoice();
                break;
        }
    }
    
    private static void generateInvoice() throws SQLException {
        int reservationId = getIntInput("Enter Reservation ID: ");
        
        K2534814_Invoice invoice = K2534814_Invoice.generateFromReservation(reservationId);
        
        if (invoice != null) {
            invoice.save();
            System.out.println("\nInvoice generated successfully!");
            invoice.printInvoice();
        } else {
            System.out.println("Could not generate invoice. Check reservation status.\n");
        }
    }
    
    private static void viewInvoice() throws SQLException {
        int invoiceId = getIntInput("Enter Invoice ID: ");
        K2534814_Invoice invoice = K2534814_Invoice.findById(invoiceId);
        
        if (invoice != null) {
            invoice.printInvoice();
        } else {
            System.out.println("Invoice not found.\n");
        }
    }
    
    
    private static void runOOPDemonstration() {
        System.out.println("\n=== RUNNING OOP DEMONSTRATION ===\n");
        OOPDemonstration.main(new String[]{});
        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    
    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            scanner.next();
            System.out.print("Invalid input. " + prompt);
        }
        int value = scanner.nextInt();
        scanner.nextLine(); 
        return value;
    }
    
    private static double getDoubleInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextDouble()) {
            scanner.next();
            System.out.print("Invalid input. " + prompt);
        }
        double value = scanner.nextDouble();
        scanner.nextLine(); 
        return value;
    }
    
    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}

