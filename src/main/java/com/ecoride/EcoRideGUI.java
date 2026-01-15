package com.ecoride;

import com.ecoride.models.*;
import com.ecoride.utils.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;


public class EcoRideGUI extends JFrame {
    
    private JTabbedPane tabbedPane;
    private JTextArea statusArea;
    
 
    private JTable customerTable;
    private DefaultTableModel customerTableModel;
  
    private JTable carTable;
    private DefaultTableModel carTableModel;
    
    private JTable reservationTable;
    private DefaultTableModel reservationTableModel;
    
    public EcoRideGUI() {
        initializeUI();
        testDatabaseConnection();
        loadAllData();
    }
    
    private void initializeUI() {
        setTitle("EcoRide Car Rental System - GUI");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
       
        setLayout(new BorderLayout(10, 10));
        
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Customers", createCustomerPanel());
        tabbedPane.addTab("Cars", createCarPanel());
        tabbedPane.addTab("Reservations", createReservationPanel());
        add(tabbedPane, BorderLayout.CENTER);
        
        statusArea = new JTextArea(3, 50);
        statusArea.setEditable(false);
        statusArea.setBackground(new Color(240, 240, 240));
        statusArea.setBorder(BorderFactory.createTitledBorder("Status"));
        JScrollPane statusScroll = new JScrollPane(statusArea);
        add(statusScroll, BorderLayout.SOUTH);
        
        logStatus("Application initialized. Ready to connect to database...");
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(52, 152, 219));
        panel.setPreferredSize(new Dimension(1200, 80));
        panel.setLayout(new BorderLayout());
        
        JLabel titleLabel = new JLabel("EcoRide Car Rental System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("Object-Oriented Java Application", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.WHITE);
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(new Color(52, 152, 219));
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);
        
        panel.add(textPanel, BorderLayout.CENTER);
        
        return panel;
    }
    

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 20, 20));

        JPanel customerCard = createStatCard("Total Customers", "0", new Color(46, 204, 113));
        JPanel carCard = createStatCard("Total Cars", "0", new Color(52, 152, 219));
        JPanel reservationCard = createStatCard("Reservations", "0", new Color(241, 196, 15));
        JPanel statusCard = createStatCard("Available Cars", "0", new Color(231, 76, 60));
        
        statsPanel.add(customerCard);
        statsPanel.add(carCard);
        statsPanel.add(reservationCard);
        statsPanel.add(statusCard);
        
        panel.add(statsPanel, BorderLayout.NORTH);

        JTextArea welcomeArea = new JTextArea();
        welcomeArea.setText("\n\n" +
            "                    Welcome to EcoRide Car Rental System!\n\n" +
            "    Features:\n" +
            "    * Customer Management - Add, view, and manage customer information\n" +
            "    * Car Management - Track available cars and their details\n" +
            "    * Reservation Management - Create and manage car reservations\n\n" +
            "    Use the tabs above to navigate between different modules.\n" +
            "    All changes are automatically saved to the database.\n\n");
        welcomeArea.setEditable(false);
        welcomeArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        welcomeArea.setBackground(new Color(250, 250, 250));
        
        JScrollPane scrollPane = new JScrollPane(welcomeArea);
        panel.add(scrollPane, BorderLayout.CENTER);
    
        JButton refreshBtn = new JButton("Refresh Dashboard");
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 14));
        refreshBtn.addActionListener(e -> updateDashboardStats());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createLineBorder(color.darker(), 2));
        
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        
        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 36));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 10));
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }

    private JPanel createCustomerPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
      
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        JTextField searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> searchCustomers(searchField.getText()));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        panel.add(searchPanel, BorderLayout.NORTH);
      
        String[] columns = {"ID", "NIC/Passport", "Name", "Phone", "Email"};
        customerTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        customerTable = new JTable(customerTableModel);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerTable.setRowHeight(25);
        customerTable.setFont(new Font("Arial", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(customerTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("+ Add Customer");
        JButton refreshBtn = new JButton("Refresh");
        JButton viewBtn = new JButton("View Details");
        
        addBtn.setFont(new Font("Arial", Font.BOLD, 12));
        refreshBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        viewBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        
        addBtn.addActionListener(e -> showAddCustomerDialog());
        refreshBtn.addActionListener(e -> loadCustomers());
        viewBtn.addActionListener(e -> viewCustomerDetails());
        
        buttonPanel.add(addBtn);
        buttonPanel.add(refreshBtn);
        buttonPanel.add(viewBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createCarPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        String[] columns = {"ID", "Model", "Category", "Daily Price", "Free KM", "Status"};
        carTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        carTable = new JTable(carTableModel);
        carTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        carTable.setRowHeight(25);
        carTable.setFont(new Font("Arial", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(carTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("+ Add Car");
        JButton updateBtn = new JButton("Update Car");
        JButton deleteBtn = new JButton("Delete Car");
        JButton statusBtn = new JButton("Change Status");
        JButton refreshBtn = new JButton("Refresh");
        JButton viewBtn = new JButton("View Details");
        
        addBtn.setFont(new Font("Arial", Font.BOLD, 12));
        updateBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        deleteBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        statusBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        refreshBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        viewBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        
        addBtn.addActionListener(e -> showAddCarDialog());
        updateBtn.addActionListener(e -> showUpdateCarDialog());
        deleteBtn.addActionListener(e -> deleteSelectedCar());
        statusBtn.addActionListener(e -> changeCarStatus());
        refreshBtn.addActionListener(e -> loadCars());
        viewBtn.addActionListener(e -> viewCarDetails());
        
        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(statusBtn);
        buttonPanel.add(refreshBtn);
        buttonPanel.add(viewBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    
    private JPanel createReservationPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
       
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search by Name/Booking ID:"));
        JTextField searchField = new JTextField(15);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> searchReservations(searchField.getText()));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        
        searchPanel.add(new JLabel("  |  Filter by Date:"));
        JTextField dateField = new JTextField(10);
        dateField.setToolTipText("yyyy-MM-dd");
        JButton filterBtn = new JButton("Filter");
        filterBtn.addActionListener(e -> filterByDate(dateField.getText()));
        searchPanel.add(dateField);
        searchPanel.add(filterBtn);
        
        JButton clearBtn = new JButton("Clear Filter");
        clearBtn.addActionListener(e -> loadReservations());
        searchPanel.add(clearBtn);
        
        panel.add(searchPanel, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Booking ID", "Customer ID", "Category", "Start Date", "End Date", "Days", "Status"};
        reservationTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        reservationTable = new JTable(reservationTableModel);
        reservationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reservationTable.setRowHeight(25);
        reservationTable.setFont(new Font("Arial", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(reservationTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("+ Add Reservation");
        JButton updateBtn = new JButton("Update KM");
        JButton cancelBtn = new JButton("Cancel Reservation");
        JButton invoiceBtn = new JButton("Generate Invoice");
        JButton refreshBtn = new JButton("Refresh");
        JButton viewBtn = new JButton("View Details");
        
        addBtn.setFont(new Font("Arial", Font.BOLD, 12));
        updateBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        cancelBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        invoiceBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        refreshBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        viewBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        
        addBtn.addActionListener(e -> showAddReservationDialog());
        updateBtn.addActionListener(e -> updateReservationKm());
        cancelBtn.addActionListener(e -> cancelSelectedReservation());
        invoiceBtn.addActionListener(e -> generateInvoiceForReservation());
        refreshBtn.addActionListener(e -> loadReservations());
        viewBtn.addActionListener(e -> viewReservationDetails());
        
        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(cancelBtn);
        buttonPanel.add(invoiceBtn);
        buttonPanel.add(refreshBtn);
        buttonPanel.add(viewBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    
    private void testDatabaseConnection() {
        if (DatabaseConnection.testConnection()) {
            logStatus("[OK] Database connected successfully!");
        } else {
            logStatus("[ERROR] Database connection failed! Check database.properties");
            JOptionPane.showMessageDialog(this, 
                "Database connection failed!\nPlease check database.properties configuration.",
                "Connection Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadAllData() {
        loadCustomers();
        loadCars();
        loadReservations();
        updateDashboardStats();
    }
    
    private void loadCustomers() {
        try {
            List<K2534814_Customer> customers = K2534814_Customer.findAll();
            customerTableModel.setRowCount(0);
            
            for (K2534814_Customer customer : customers) {
                Object[] row = {
                    customer.getId(),
                    customer.getNicPassport(),
                    customer.getName(),
                    customer.getPhone(),
                    customer.getEmail()
                };
                customerTableModel.addRow(row);
            }
            
            logStatus("Loaded " + customers.size() + " customers");
        } catch (SQLException e) {
            logStatus("Error loading customers: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading customers: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadCars() {
        try {
            List<K2534814_Car> cars = K2534814_Car.findAll();
            carTableModel.setRowCount(0);
            
            for (K2534814_Car car : cars) {
                Object[] row = {
                    car.getId(),
                    car.getModel(),
                    car.getCategory(),
                    String.format("$%.2f", car.getDailyPrice()),
                    car.getFreeKm() + " km",
                    car.getStatus()
                };
                carTableModel.addRow(row);
            }
            
            logStatus("Loaded " + cars.size() + " cars");
        } catch (SQLException e) {
            logStatus("Error loading cars: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading cars: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadReservations() {
        try {
            List<K2534814_Reservation> reservations = K2534814_Reservation.findAll();
            reservationTableModel.setRowCount(0);
            
            for (K2534814_Reservation reservation : reservations) {
                Object[] row = {
                    reservation.getId(),
                    reservation.getBookingId(),
                    reservation.getCustomerId(),
                    reservation.getCategory(),
                    reservation.getStartDate(),
                    reservation.getEndDate(),
                    reservation.getDays(),
                    reservation.getStatus()
                };
                reservationTableModel.addRow(row);
            }
            
            logStatus("Loaded " + reservations.size() + " reservations");
        } catch (SQLException e) {
            logStatus("Error loading reservations: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading reservations: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateDashboardStats() {
        try {
            int customerCount = K2534814_Customer.findAll().size();
            int carCount = K2534814_Car.findAll().size();
            int reservationCount = K2534814_Reservation.findAll().size();
        
            int availableCars = 0;
            for (K2534814_Car car : K2534814_Car.findAll()) {
                if (K2534814_Car.STATUS_AVAILABLE.equals(car.getStatus())) {
                    availableCars++;
                }
            }
            
            Component dashboardPanel = tabbedPane.getComponentAt(0);
            if (dashboardPanel instanceof JPanel) {
                JPanel panel = (JPanel) dashboardPanel;
                Component statsPanel = panel.getComponent(0);
                if (statsPanel instanceof JPanel) {
                    JPanel stats = (JPanel) statsPanel;
                    updateStatCard(stats, 0, String.valueOf(customerCount));
                    updateStatCard(stats, 1, String.valueOf(carCount));
                    updateStatCard(stats, 2, String.valueOf(reservationCount));
                    updateStatCard(stats, 3, String.valueOf(availableCars));
                }
            }
            
            logStatus("Dashboard updated");
        } catch (SQLException e) {
            logStatus("Error updating dashboard: " + e.getMessage());
        }
    }
    
    private void updateStatCard(JPanel statsPanel, int index, String value) {
        Component card = statsPanel.getComponent(index);
        if (card instanceof JPanel) {
            JPanel cardPanel = (JPanel) card;
            Component valueLabel = cardPanel.getComponent(1);
            if (valueLabel instanceof JLabel) {
                ((JLabel) valueLabel).setText(value);
            }
        }
    }
    
    
    private void showAddCustomerDialog() {
        JDialog dialog = new JDialog(this, "Add New Customer", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(6, 2, 10, 10));
        ((JPanel) dialog.getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextField nicField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();
        
        dialog.add(new JLabel("NIC/Passport:"));
        dialog.add(nicField);
        dialog.add(new JLabel("Name:"));
        dialog.add(nameField);
        dialog.add(new JLabel("Phone:"));
        dialog.add(phoneField);
        dialog.add(new JLabel("Email:"));
        dialog.add(emailField);
        
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            try {
                K2534814_Customer customer = new K2534814_Customer(
                    nicField.getText(),
                    nameField.getText(),
                    phoneField.getText(),
                    emailField.getText()
                );
                customer.save();
                loadCustomers();
                updateDashboardStats();
                dialog.dispose();
                logStatus("Customer added successfully!");
                JOptionPane.showMessageDialog(this, "Customer added successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.add(saveBtn);
        dialog.add(cancelBtn);
        
        dialog.setVisible(true);
    }
    
    private void showAddCarDialog() {
        JDialog dialog = new JDialog(this, "Add New Car", true);
        dialog.setSize(450, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(9, 2, 10, 10));
        ((JPanel) dialog.getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextField modelField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField freeKmField = new JTextField();
        JTextField extraKmField = new JTextField();
        JTextField taxField = new JTextField("10.0");
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{
            K2534814_Car.STATUS_AVAILABLE, 
            K2534814_Car.STATUS_RESERVED, 
            K2534814_Car.STATUS_MAINTENANCE
        });
        
        dialog.add(new JLabel("Model:"));
        dialog.add(modelField);
        dialog.add(new JLabel("Category:"));
        dialog.add(categoryField);
        dialog.add(new JLabel("Daily Price ($):"));
        dialog.add(priceField);
        dialog.add(new JLabel("Free KM:"));
        dialog.add(freeKmField);
        dialog.add(new JLabel("Extra KM Charge ($):"));
        dialog.add(extraKmField);
        dialog.add(new JLabel("Tax Rate (%):"));
        dialog.add(taxField);
        dialog.add(new JLabel("Status:"));
        dialog.add(statusCombo);
        
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            try {
                K2534814_Car car = new K2534814_Car(
                    modelField.getText(),
                    categoryField.getText(),
                    Double.parseDouble(priceField.getText()),
                    Integer.parseInt(freeKmField.getText()),
                    Double.parseDouble(extraKmField.getText()),
                    Double.parseDouble(taxField.getText()),
                    statusCombo.getSelectedItem().toString()
                );
                car.save();
                loadCars();
                updateDashboardStats();
                dialog.dispose();
                logStatus("Car added successfully!");
                JOptionPane.showMessageDialog(this, "Car added successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.add(saveBtn);
        dialog.add(cancelBtn);
        
        dialog.setVisible(true);
    }
    
    private void showAddReservationDialog() {
        try {
            List<K2534814_Customer> customers = K2534814_Customer.findAll();
            
            if (customers.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No customers available. Add customers first!");
                return;
            }
            
            JDialog dialog = new JDialog(this, "Add New Reservation", true);
            dialog.setSize(450, 350);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new GridLayout(6, 2, 10, 10));
            ((JPanel) dialog.getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            JComboBox<String> customerCombo = new JComboBox<>();
            for (K2534814_Customer c : customers) {
                customerCombo.addItem(c.getId() + " - " + c.getName());
            }
            
            // Get unique categories from available cars
            List<K2534814_Car> cars = K2534814_Car.findAll();
            java.util.Set<String> categoriesSet = new java.util.HashSet<>();
            for (K2534814_Car car : cars) {
                categoriesSet.add(car.getCategory());
            }
            java.util.List<String> categories = new java.util.ArrayList<>(categoriesSet);
            java.util.Collections.sort(categories);
            
            JComboBox<String> categoryCombo = new JComboBox<>();
            for (String category : categories) {
                categoryCombo.addItem(category);
            }
            
            JTextField startDateField = new JTextField(LocalDate.now().toString());
            JTextField endDateField = new JTextField(LocalDate.now().plusDays(1).toString());
            JTextField totalKmField = new JTextField("0");
            
            dialog.add(new JLabel("Customer:"));
            dialog.add(customerCombo);
            dialog.add(new JLabel("Category:"));
            dialog.add(categoryCombo);
            dialog.add(new JLabel("Start Date (yyyy-MM-dd):"));
            dialog.add(startDateField);
            dialog.add(new JLabel("End Date (yyyy-MM-dd):"));
            dialog.add(endDateField);
            dialog.add(new JLabel("Total KM:"));
            dialog.add(totalKmField);
            
            JButton saveBtn = new JButton("Save");
            JButton cancelBtn = new JButton("Cancel");
            
            saveBtn.addActionListener(e -> {
                try {
                    int customerId = Integer.parseInt(customerCombo.getSelectedItem().toString().split(" - ")[0]);
                    String category = (String) categoryCombo.getSelectedItem();
                    LocalDate startDate = LocalDate.parse(startDateField.getText());
                    LocalDate endDate = LocalDate.parse(endDateField.getText());
                    int totalKm = Integer.parseInt(totalKmField.getText());
                    
                    K2534814_Reservation reservation = new K2534814_Reservation(customerId, category, startDate, endDate, totalKm);
                    reservation.save();
                    loadReservations();
                    updateDashboardStats();
                    dialog.dispose();
                    logStatus("Reservation created successfully!");
                    JOptionPane.showMessageDialog(this, "Reservation created successfully!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            
            cancelBtn.addActionListener(e -> dialog.dispose());
            
            dialog.add(saveBtn);
            dialog.add(cancelBtn);
            
            dialog.setVisible(true);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    private void viewCustomerDetails() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer first!");
            return;
        }
        
        try {
            int id = (int) customerTableModel.getValueAt(selectedRow, 0);
            K2534814_Customer customer = K2534814_Customer.findById(id);
            
            if (customer != null) {
                String details = String.format(
                    "Customer Details:\n\n" +
                    "ID: %d\n" +
                    "NIC/Passport: %s\n" +
                    "Name: %s\n" +
                    "Phone: %s\n" +
                    "Email: %s\n",
                    customer.getId(),
                    customer.getNicPassport(),
                    customer.getName(),
                    customer.getPhone(),
                    customer.getEmail()
                );
                JOptionPane.showMessageDialog(this, details, "Customer Details", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void viewCarDetails() {
        int selectedRow = carTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a car first!");
            return;
        }
        
        try {
            int id = (int) carTableModel.getValueAt(selectedRow, 0);
            K2534814_Car car = K2534814_Car.findById(id);
            
            if (car != null) {
                String details = String.format(
                    "Car Details:\n\n" +
                    "ID: %d\n" +
                    "Model: %s\n" +
                    "Category: %s\n" +
                    "Daily Price: $%.2f\n" +
                    "Free KM: %d\n" +
                    "Extra KM Charge: $%.2f\n" +
                    "Tax Rate: %.2f%%\n" +
                    "Status: %s\n",
                    car.getId(),
                    car.getModel(),
                    car.getCategory(),
                    car.getDailyPrice(),
                    car.getFreeKm(),
                    car.getExtraKmCharge(),
                    car.getTaxRate(),
                    car.getStatus()
                );
                JOptionPane.showMessageDialog(this, details, "Car Details", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void viewReservationDetails() {
        int selectedRow = reservationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation first!");
            return;
        }
        
        try {
            int id = (int) reservationTableModel.getValueAt(selectedRow, 0);
            K2534814_Reservation reservation = K2534814_Reservation.findById(id);
            
            if (reservation != null) {
                K2534814_Customer customer = K2534814_Customer.findById(reservation.getCustomerId());
                
                String details = String.format(
                    "Reservation Details:\n\n" +
                    "ID: %d\n" +
                    "Booking ID: %s\n" +
                    "Customer: %s\n" +
                    "Category: %s\n" +
                    "Start Date: %s\n" +
                    "End Date: %s\n" +
                    "Days: %d\n" +
                    "Total KM: %d\n" +
                    "Deposit: $%.2f\n" +
                    "Status: %s\n",
                    reservation.getId(),
                    reservation.getBookingId(),
                    customer != null ? customer.getName() : "Unknown",
                    reservation.getCategory(),
                    reservation.getStartDate(),
                    reservation.getEndDate(),
                    reservation.getDays(),
                    reservation.getTotalKm(),
                    reservation.getDeposit(),
                    reservation.getStatus()
                );
                JOptionPane.showMessageDialog(this, details, "Reservation Details", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    
    private void logStatus(String message) {
        statusArea.append(message + "\n");
        statusArea.setCaretPosition(statusArea.getDocument().getLength());
    }

    
    private void searchCustomers(String searchText) {
        try {
            List<K2534814_Customer> customers = K2534814_Customer.findAll();
            customerTableModel.setRowCount(0);
            
            for (K2534814_Customer customer : customers) {
                if (searchText.isEmpty() || 
                    customer.getName().toLowerCase().contains(searchText.toLowerCase()) ||
                    customer.getNicPassport().toLowerCase().contains(searchText.toLowerCase()) ||
                    customer.getEmail().toLowerCase().contains(searchText.toLowerCase())) {
                    
                    Object[] row = {
                        customer.getId(),
                        customer.getNicPassport(),
                        customer.getName(),
                        customer.getPhone(),
                        customer.getEmail()
                    };
                    customerTableModel.addRow(row);
                }
            }
            
            logStatus("Search completed. Found " + customerTableModel.getRowCount() + " customers");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching customers: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void searchReservations(String searchText) {
        try {
            List<K2534814_Reservation> reservations = K2534814_Reservation.findAll();
            reservationTableModel.setRowCount(0);
            
            for (K2534814_Reservation reservation : reservations) {
                K2534814_Customer customer = K2534814_Customer.findById(reservation.getCustomerId());
                String customerName = customer != null ? customer.getName() : "";
                
                if (searchText.isEmpty() || 
                    reservation.getBookingId().toLowerCase().contains(searchText.toLowerCase()) ||
                    customerName.toLowerCase().contains(searchText.toLowerCase())) {
                    
                    Object[] row = {
                        reservation.getId(),
                        reservation.getBookingId(),
                        reservation.getCustomerId(),
                        reservation.getCategory(),
                        reservation.getStartDate(),
                        reservation.getEndDate(),
                        reservation.getDays(),
                        reservation.getStatus()
                    };
                    reservationTableModel.addRow(row);
                }
            }
            
            logStatus("Search completed. Found " + reservationTableModel.getRowCount() + " reservations");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching reservations: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void filterByDate(String dateText) {
        try {
            LocalDate filterDate = LocalDate.parse(dateText);
            List<K2534814_Reservation> reservations = K2534814_Reservation.findAll();
            reservationTableModel.setRowCount(0);
            
            for (K2534814_Reservation reservation : reservations) {
                if ((reservation.getStartDate().equals(filterDate) || reservation.getStartDate().isBefore(filterDate)) &&
                    (reservation.getEndDate().equals(filterDate) || reservation.getEndDate().isAfter(filterDate))) {
                    
                    Object[] row = {
                        reservation.getId(),
                        reservation.getBookingId(),
                        reservation.getCustomerId(),
                        reservation.getCategory(),
                        reservation.getStartDate(),
                        reservation.getEndDate(),
                        reservation.getDays(),
                        reservation.getStatus()
                    };
                    reservationTableModel.addRow(row);
                }
            }
            
            logStatus("Filtered by date: " + dateText + ". Found " + reservationTableModel.getRowCount() + " reservations");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error filtering: " + e.getMessage() + "\nUse format: yyyy-MM-dd", 
                "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ==================== CAR MANAGEMENT METHODS ====================
    
    private void showUpdateCarDialog() {
        int selectedRow = carTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a car first!");
            return;
        }
        
        try {
            int id = (int) carTableModel.getValueAt(selectedRow, 0);
            K2534814_Car car = K2534814_Car.findById(id);
            
            if (car == null) {
                JOptionPane.showMessageDialog(this, "Car not found!");
                return;
            }
            
            JDialog dialog = new JDialog(this, "Update Car", true);
            dialog.setSize(450, 450);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new GridLayout(9, 2, 10, 10));
            ((JPanel) dialog.getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            JTextField modelField = new JTextField(car.getModel());
            JTextField categoryField = new JTextField(car.getCategory());
            JTextField priceField = new JTextField(String.valueOf(car.getDailyPrice()));
            JTextField freeKmField = new JTextField(String.valueOf(car.getFreeKm()));
            JTextField extraKmField = new JTextField(String.valueOf(car.getExtraKmCharge()));
            JTextField taxField = new JTextField(String.valueOf(car.getTaxRate()));
            JComboBox<String> statusCombo = new JComboBox<>(new String[]{
                K2534814_Car.STATUS_AVAILABLE, 
                K2534814_Car.STATUS_RESERVED, 
                K2534814_Car.STATUS_MAINTENANCE
            });
            statusCombo.setSelectedItem(car.getStatus());
            
            dialog.add(new JLabel("Model:"));
            dialog.add(modelField);
            dialog.add(new JLabel("Category:"));
            dialog.add(categoryField);
            dialog.add(new JLabel("Daily Price ($):"));
            dialog.add(priceField);
            dialog.add(new JLabel("Free KM:"));
            dialog.add(freeKmField);
            dialog.add(new JLabel("Extra KM Charge ($):"));
            dialog.add(extraKmField);
            dialog.add(new JLabel("Tax Rate (%):"));
            dialog.add(taxField);
            dialog.add(new JLabel("Status:"));
            dialog.add(statusCombo);
            
            JButton saveBtn = new JButton("Update");
            JButton cancelBtn = new JButton("Cancel");
            
            saveBtn.addActionListener(e -> {
                try {
                    car.setModel(modelField.getText());
                    car.setCategory(categoryField.getText());
                    car.setDailyPrice(Double.parseDouble(priceField.getText()));
                    car.setFreeKm(Integer.parseInt(freeKmField.getText()));
                    car.setExtraKmCharge(Double.parseDouble(extraKmField.getText()));
                    car.setTaxRate(Double.parseDouble(taxField.getText()));
                    car.setStatus(statusCombo.getSelectedItem().toString());
                    car.save();
                    loadCars();
                    updateDashboardStats();
                    dialog.dispose();
                    logStatus("Car updated successfully!");
                    JOptionPane.showMessageDialog(this, "Car updated successfully!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            
            cancelBtn.addActionListener(e -> dialog.dispose());
            
            dialog.add(saveBtn);
            dialog.add(cancelBtn);
            
            dialog.setVisible(true);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteSelectedCar() {
        int selectedRow = carTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a car first!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this car?\\nThis action cannot be undone.", 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int id = (int) carTableModel.getValueAt(selectedRow, 0);
                K2534814_Car car = K2534814_Car.findById(id);
                if (car != null) {
                    // Check if car is reserved
                    if (K2534814_Car.STATUS_RESERVED.equals(car.getStatus())) {
                        JOptionPane.showMessageDialog(this, 
                            "Cannot delete a reserved car! Please complete or cancel the reservation first.",
                            "Delete Error", 
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    car.delete();
                    loadCars();
                    updateDashboardStats();
                    logStatus("Car deleted successfully!");
                    JOptionPane.showMessageDialog(this, "Car deleted successfully!");
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error deleting car: " + e.getMessage(), 
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void changeCarStatus() {
        int selectedRow = carTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a car first!");
            return;
        }
        
        try {
            int id = (int) carTableModel.getValueAt(selectedRow, 0);
            K2534814_Car car = K2534814_Car.findById(id);
            
            if (car == null) {
                JOptionPane.showMessageDialog(this, "Car not found!");
                return;
            }
            
            String[] statuses = {K2534814_Car.STATUS_AVAILABLE, K2534814_Car.STATUS_RESERVED, K2534814_Car.STATUS_MAINTENANCE};
            String newStatus = (String) JOptionPane.showInputDialog(
                this,
                "Select new status for: " + car.getModel(),
                "Change Car Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                statuses,
                car.getStatus()
            );
            
            if (newStatus != null && !newStatus.equals(car.getStatus())) {
                car.setStatus(newStatus);
                car.save();
                loadCars();
                updateDashboardStats();
                logStatus("Car status changed to: " + newStatus);
                JOptionPane.showMessageDialog(this, "Status updated successfully!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ==================== RESERVATION MANAGEMENT METHODS ====================
    
    private void updateReservationKm() {
        int selectedRow = reservationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation first!");
            return;
        }
        
        try {
            int id = (int) reservationTableModel.getValueAt(selectedRow, 0);
            K2534814_Reservation reservation = K2534814_Reservation.findById(id);
            
            if (reservation == null) {
                JOptionPane.showMessageDialog(this, "Reservation not found!");
                return;
            }
            
            if (K2534814_Reservation.STATUS_CANCELLED.equals(reservation.getStatus())) {
                JOptionPane.showMessageDialog(this, "Cannot update cancelled reservation!");
                return;
            }
            
            String kmInput = JOptionPane.showInputDialog(this, 
                "Enter total kilometers driven:", 
                reservation.getTotalKm());
            
            if (kmInput != null) {
                try {
                    int totalKm = Integer.parseInt(kmInput);
                    if (totalKm < 0) {
                        JOptionPane.showMessageDialog(this, "Kilometers cannot be negative!");
                        return;
                    }
                    
                    reservation.setTotalKm(totalKm);
                    reservation.save();
                    loadReservations();
                    logStatus("Reservation KM updated to: " + totalKm);
                    JOptionPane.showMessageDialog(this, "Kilometers updated successfully!");
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid number!");
                } catch (IllegalStateException ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage() + 
                        "\\nReservations can only be updated within 2 days of booking.", 
                        "Update Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void cancelSelectedReservation() {
        int selectedRow = reservationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation first!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to cancel this reservation?\\n\" +\n            \"Note: Reservations can only be cancelled within 2 days of booking.", 
            "Confirm Cancellation", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int id = (int) reservationTableModel.getValueAt(selectedRow, 0);
                K2534814_Reservation reservation = K2534814_Reservation.findById(id);
                
                if (reservation != null) {
                    if (K2534814_Reservation.STATUS_CANCELLED.equals(reservation.getStatus())) {
                        JOptionPane.showMessageDialog(this, "Reservation is already cancelled!");
                        return;
                    }
                    
                    try {
                        reservation.cancel();
                        loadReservations();
                        loadCars(); // Refresh car availability
                        updateDashboardStats();
                        logStatus("Reservation cancelled successfully!");
                        JOptionPane.showMessageDialog(this, 
                            "Reservation cancelled successfully!\\nDeposit will be refunded.");
                    } catch (IllegalStateException ex) {
                        JOptionPane.showMessageDialog(this, 
                            "Error: " + ex.getMessage() + "\\nReservations can only be cancelled within 2 days of booking.",
                            "Cancellation Error", 
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void generateInvoiceForReservation() {
        int selectedRow = reservationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation first!");
            return;
        }
        
        try {
            int id = (int) reservationTableModel.getValueAt(selectedRow, 0);
            K2534814_Reservation reservation = K2534814_Reservation.findById(id);
            
            if (reservation == null) {
                JOptionPane.showMessageDialog(this, "Reservation not found!");
                return;
            }
            
            if (K2534814_Reservation.STATUS_CANCELLED.equals(reservation.getStatus())) {
                JOptionPane.showMessageDialog(this, "Cannot generate invoice for cancelled reservation!");
                return;
            }
            
            // Generate invoice
            K2534814_Invoice invoice = new K2534814_Invoice();
            invoice.setReservationId(reservation.getId());
            invoice.setCustomerId(reservation.getCustomerId());
            invoice.setCarId(reservation.getCarId());
            
            // Get car details
            K2534814_Car car = K2534814_Car.findById(reservation.getCarId());
            if (car == null) {
                JOptionPane.showMessageDialog(this, "Car not found!");
                return;
            }
            
            // Calculate charges
            double basePrice = car.getDailyPrice() * reservation.getDays();
            double extraKmCharge = invoice.calculateExtraKmCharge(
                reservation.getTotalKm(), 
                car.getFreeKm(), 
                reservation.getDays(), 
                car.getExtraKmCharge()
            );
            double discount = invoice.calculateDiscount(basePrice, reservation.getDays());
            double subtotal = basePrice + extraKmCharge - discount;
            double tax = subtotal * (car.getTaxRate() / 100);
            double total = subtotal + tax - reservation.getDeposit();
            
            invoice.setBasePrice(basePrice);
            invoice.setExtraKmCharge(extraKmCharge);
            invoice.setDiscount(discount);
            invoice.setTax(tax);
            invoice.setDeposit(reservation.getDeposit());
            invoice.setTotal(total);
            invoice.save();
            
            // Display invoice
            K2534814_Customer customer = K2534814_Customer.findById(reservation.getCustomerId());
            
            StringBuilder sb = new StringBuilder();
            sb.append("========================================\n");
            sb.append("           ECORIDE CAR RENTAL\n");
            sb.append("             INVOICE\n");
            sb.append("========================================\n\n");
            sb.append(String.format("Invoice ID: %d\n", invoice.getId()));
            sb.append(String.format("Booking ID: %s\n", reservation.getBookingId()));
            sb.append(String.format("Date: %s\n\n", java.time.LocalDate.now()));
            sb.append(String.format("Customer: %s\n", customer != null ? customer.getName() : "Unknown"));
            sb.append(String.format("NIC/Passport: %s\n\n", customer != null ? customer.getNicPassport() : ""));
            sb.append(String.format("Car: %s\n", car.getModel()));
            sb.append(String.format("Category: %s\n", car.getCategory()));
            sb.append(String.format("Daily Rate: LKR %.2f\n\n", car.getDailyPrice()));
            sb.append(String.format("Rental Period: %s to %s\n", reservation.getStartDate(), reservation.getEndDate()));
            sb.append(String.format("Total Days: %d\n", reservation.getDays()));
            sb.append(String.format("Total KM: %d (Free: %d)\n\n", reservation.getTotalKm(), car.getFreeKm() * reservation.getDays()));
            sb.append("========================================\n");
            sb.append(String.format("Base Price:          LKR %10.2f\n", basePrice));
            sb.append(String.format("Extra KM Charge:     LKR %10.2f\n", extraKmCharge));
            double discountPercent = (basePrice > 0) ? (discount / basePrice) * 100 : 0;
            sb.append(String.format("Discount (%.0f%%):      LKR %10.2f\n", discountPercent, -discount));
            sb.append(String.format("Subtotal:            LKR %10.2f\n", subtotal));
            sb.append(String.format("Tax (%.0f%%):            LKR %10.2f\n", car.getTaxRate(), tax));
            sb.append(String.format("Deposit (Refund):    LKR %10.2f\n", -reservation.getDeposit()));
            sb.append("========================================\n");
            sb.append(String.format("TOTAL PAYABLE:       LKR %10.2f\n", total));
            sb.append("========================================\n");
            
            String invoiceText = sb.toString();
            
            JTextArea textArea = new JTextArea(invoiceText);
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(600, 500));
            
            JOptionPane.showMessageDialog(this, scrollPane, "Invoice Generated", JOptionPane.INFORMATION_MESSAGE);
            logStatus("Invoice generated for Booking ID: " + reservation.getBookingId());
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error generating invoice: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ==================== MAIN METHOD ====================
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            EcoRideGUI gui = new EcoRideGUI();
            gui.setVisible(true);
        });
    }
}

