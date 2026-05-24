package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class EventManagementSystem {
    public static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    public static final Color SECONDARY_COLOR = new Color(52, 73, 94);
    public static final Color SUCCESS_COLOR = new Color(39, 174, 96);
    public static final Color DANGER_COLOR = new Color(231, 76, 60);
    public static final Color WARNING_COLOR = new Color(243, 156, 18);
    public static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    public static final Color WHITE = Color.WHITE;
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font NORMAL_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            System.out.println("========================================");
            System.out.println("Event Management System Starting...");
            System.out.println("========================================");

            DatabaseManager.initializeDatabase();
            new DatabaseManager.LoginFrame();
        });
    }

    public static JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(NORMAL_FONT);
        button.setBackground(bgColor);
        button.setForeground(WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 40));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }
}

class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:event_management.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        System.out.println("Initializing database...");
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            System.out.println("✓ Database connection successful!");


            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT UNIQUE NOT NULL," +
                    "password TEXT NOT NULL," +
                    "full_name TEXT NOT NULL," +
                    "email TEXT," +
                    "phone TEXT," +
                    "role TEXT NOT NULL," +
                    "created_date TEXT NOT NULL)");


            stmt.execute("CREATE TABLE IF NOT EXISTS clients (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER," +
                    "company_name TEXT," +
                    "contact_person TEXT NOT NULL," +
                    "email TEXT NOT NULL," +
                    "phone TEXT," +
                    "address TEXT," +
                    "preferences TEXT," +
                    "created_date TEXT NOT NULL," +
                    "FOREIGN KEY (user_id) REFERENCES users(id))");


            stmt.execute("CREATE TABLE IF NOT EXISTS vendors (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL," +
                    "type TEXT NOT NULL," +
                    "contact_person TEXT," +
                    "email TEXT," +
                    "phone TEXT," +
                    "services TEXT," +
                    "rating REAL DEFAULT 0," +
                    "created_date TEXT NOT NULL)");

            stmt.execute("CREATE TABLE IF NOT EXISTS venues (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL," +
                    "location TEXT NOT NULL," +
                    "capacity INTEGER NOT NULL," +
                    "price_per_day REAL DEFAULT 0)");


            stmt.execute("CREATE TABLE IF NOT EXISTS events (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL," +
                    "description TEXT," +
                    "type TEXT NOT NULL," +
                    "client_id INTEGER," +
                    "venue_id INTEGER," +
                    "date_time TEXT NOT NULL," +
                    "capacity INTEGER NOT NULL," +
                    "budget REAL DEFAULT 0," +
                    "status TEXT DEFAULT 'Pending'," +
                    "created_by INTEGER," +
                    "created_date TEXT NOT NULL," +
                    "FOREIGN KEY (client_id) REFERENCES clients(id)," +
                    "FOREIGN KEY (venue_id) REFERENCES venues(id)," +
                    "FOREIGN KEY (created_by) REFERENCES users(id))");


            stmt.execute("CREATE TABLE IF NOT EXISTS event_vendors (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "event_id INTEGER," +
                    "vendor_id INTEGER," +
                    "service_cost REAL DEFAULT 0," +
                    "status TEXT DEFAULT 'Assigned'," +
                    "FOREIGN KEY (event_id) REFERENCES events(id)," +
                    "FOREIGN KEY (vendor_id) REFERENCES vendors(id))");

            stmt.execute("CREATE TABLE IF NOT EXISTS expenses (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "event_id INTEGER," +
                    "category TEXT NOT NULL," +
                    "description TEXT," +
                    "amount REAL NOT NULL," +
                    "paid INTEGER DEFAULT 0," +
                    "date TEXT NOT NULL," +
                    "FOREIGN KEY (event_id) REFERENCES events(id))");


            stmt.execute("CREATE TABLE IF NOT EXISTS tasks (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "event_id INTEGER," +
                    "title TEXT NOT NULL," +
                    "description TEXT," +
                    "assigned_to TEXT," +
                    "due_date TEXT," +
                    "status TEXT DEFAULT 'Pending'," +
                    "priority TEXT DEFAULT 'Medium'," +
                    "FOREIGN KEY (event_id) REFERENCES events(id))");

            stmt.execute("CREATE TABLE IF NOT EXISTS participants (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL," +
                    "email TEXT UNIQUE NOT NULL," +
                    "phone TEXT)");

            stmt.execute("CREATE TABLE IF NOT EXISTS registrations (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "event_id INTEGER," +
                    "participant_id INTEGER," +
                    "registration_date TEXT NOT NULL," +
                    "attended INTEGER DEFAULT 0," +
                    "FOREIGN KEY (event_id) REFERENCES events(id)," +
                    "FOREIGN KEY (participant_id) REFERENCES participants(id)," +
                    "UNIQUE(event_id, participant_id))");


            stmt.execute("CREATE TABLE IF NOT EXISTS feedback (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "event_id INTEGER," +
                    "participant_email TEXT NOT NULL," +
                    "rating INTEGER," +
                    "comments TEXT," +
                    "submitted_date TEXT NOT NULL," +
                    "FOREIGN KEY (event_id) REFERENCES events(id))");

            stmt.execute("CREATE TABLE IF NOT EXISTS complaints (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "event_id INTEGER," +
                    "participant_name TEXT NOT NULL," +
                    "email TEXT NOT NULL," +
                    "message TEXT NOT NULL," +
                    "submitted_date TEXT NOT NULL," +
                    "status TEXT DEFAULT 'Pending'," +
                    "FOREIGN KEY (event_id) REFERENCES events(id))");

            System.out.println("✓ All tables created successfully!");

            insertSampleData(conn);

            System.out.println("✓ Database initialization complete!");
            System.out.println("========================================\n");

        } catch (SQLException e) {
            System.err.println("✗ DATABASE ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void insertSampleData(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
        rs.next();
        if (rs.getInt(1) == 0) {
            System.out.println("Creating default users...");
            String sql = "INSERT INTO users (username, password, full_name, email, phone, role, created_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);


            pstmt.setString(1, "planner");
            pstmt.setString(2, "planner123");
            pstmt.setString(3, "John Planner");
            pstmt.setString(4, "planner@eventmanagement.com");
            pstmt.setString(5, "555-0101");
            pstmt.setString(6, "PLANNER");
            pstmt.setString(7, LocalDateTime.now().toString());
            pstmt.executeUpdate();
            System.out.println("  ✓ Planner user created (planner/planner123)");


            pstmt.setString(1, "client");
            pstmt.setString(2, "client123");
            pstmt.setString(3, "Jane Client");
            pstmt.setString(4, "client@company.com");
            pstmt.setString(5, "555-0102");
            pstmt.setString(6, "CLIENT");
            pstmt.setString(7, LocalDateTime.now().toString());
            pstmt.executeUpdate();
            System.out.println("  ✓ Client user created (client/client123)");


            pstmt.setString(1, "participant");
            pstmt.setString(2, "participant123");
            pstmt.setString(3, "Bob Participant");
            pstmt.setString(4, "participant@email.com");
            pstmt.setString(5, "555-0103");
            pstmt.setString(6, "PARTICIPANT");
            pstmt.setString(7, LocalDateTime.now().toString());
            pstmt.executeUpdate();
            System.out.println("  ✓ Participant user created (participant/participant123)");
        }


        rs = stmt.executeQuery("SELECT COUNT(*) FROM venues");
        rs.next();
        if (rs.getInt(1) == 0) {
            System.out.println("Creating sample venues...");
            String sql = "INSERT INTO venues (name, location, capacity, price_per_day) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, "Grand Ballroom");
            pstmt.setString(2, "Building A, Floor 1");
            pstmt.setInt(3, 200);
            pstmt.setDouble(4, 1500.00);
            pstmt.executeUpdate();

            pstmt.setString(1, "Conference Hall");
            pstmt.setString(2, "Building B, Floor 2");
            pstmt.setInt(3, 50);
            pstmt.setDouble(4, 500.00);
            pstmt.executeUpdate();

            pstmt.setString(1, "Outdoor Garden");
            pstmt.setString(2, "Campus Ground");
            pstmt.setInt(3, 500);
            pstmt.setDouble(4, 2000.00);
            pstmt.executeUpdate();
            System.out.println("  ✓ 3 sample venues created");
        }


        rs = stmt.executeQuery("SELECT COUNT(*) FROM vendors");
        rs.next();
        if (rs.getInt(1) == 0) {
            System.out.println("Creating sample vendors...");
            String sql = "INSERT INTO vendors (name, type, contact_person, email, phone, services, rating, created_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, "Delicious Catering");
            pstmt.setString(2, "Catering");
            pstmt.setString(3, "Chef Mike");
            pstmt.setString(4, "mike@delicious.com");
            pstmt.setString(5, "555-1001");
            pstmt.setString(6, "Full meal service, buffet, drinks");
            pstmt.setDouble(7, 4.5);
            pstmt.setString(8, LocalDateTime.now().toString());
            pstmt.executeUpdate();

            pstmt.setString(1, "Perfect Decorations");
            pstmt.setString(2, "Decorator");
            pstmt.setString(3, "Sarah Designer");
            pstmt.setString(4, "sarah@perfectdeco.com");
            pstmt.setString(5, "555-1002");
            pstmt.setString(6, "Flowers, lighting, stage setup");
            pstmt.setDouble(7, 4.8);
            pstmt.setString(8, LocalDateTime.now().toString());
            pstmt.executeUpdate();

            pstmt.setString(1, "Capture Moments");
            pstmt.setString(2, "Photography");
            pstmt.setString(3, "Tom Photographer");
            pstmt.setString(4, "tom@capturemoments.com");
            pstmt.setString(5, "555-1003");
            pstmt.setString(6, "Photo and video coverage");
            pstmt.setDouble(7, 4.7);
            pstmt.setString(8, LocalDateTime.now().toString());
            pstmt.executeUpdate();
            System.out.println("  ✓ 3 sample vendors created");
        }
    }



    public static User authenticateUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("role")
                );
            }
        } catch (SQLException e) {
            System.err.println("Authentication error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public static boolean registerUser(String username, String password, String fullName,
                                       String email, String phone, String role) throws SQLException {
        String sql = "INSERT INTO users (username, password, full_name, email, phone, role, created_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, fullName);
            pstmt.setString(4, email);
            pstmt.setString(5, phone);
            pstmt.setString(6, role);
            pstmt.setString(7, LocalDateTime.now().toString());
            pstmt.executeUpdate();
            return true;
        }
    }


    public static List<Venue> getAllVenues() {
        List<Venue> venues = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM venues")) {

            while (rs.next()) {
                venues.add(new Venue(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("location"),
                        rs.getInt("capacity"),
                        rs.getDouble("price_per_day")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return venues;
    }

    public static void addVenue(String name, String location, int capacity, double price) throws SQLException {
        String sql = "INSERT INTO venues (name, location, capacity, price_per_day) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, location);
            pstmt.setInt(3, capacity);
            pstmt.setDouble(4, price);
            pstmt.executeUpdate();
        }
    }


    public static List<Client> getAllClients() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                clients.add(new Client(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("company_name"),
                        rs.getString("contact_person"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("address"),
                        rs.getString("preferences")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return clients;
    }

    public static void addClient(int userId, String companyName, String contactPerson,
                                 String email, String phone, String address, String preferences) throws SQLException {
        String sql = "INSERT INTO clients (user_id, company_name, contact_person, email, phone, address, preferences, created_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, companyName);
            pstmt.setString(3, contactPerson);
            pstmt.setString(4, email);
            pstmt.setString(5, phone);
            pstmt.setString(6, address);
            pstmt.setString(7, preferences);
            pstmt.setString(8, LocalDateTime.now().toString());
            pstmt.executeUpdate();
        }
    }


    public static List<Vendor> getAllVendors() {
        List<Vendor> vendors = new ArrayList<>();
        String sql = "SELECT * FROM vendors";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                vendors.add(new Vendor(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("type"),
                        rs.getString("contact_person"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("services"),
                        rs.getDouble("rating")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vendors;
    }

    public static void addVendor(String name, String type, String contactPerson,
                                 String email, String phone, String services) throws SQLException {
        String sql = "INSERT INTO vendors (name, type, contact_person, email, phone, services, rating, created_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, type);
            pstmt.setString(3, contactPerson);
            pstmt.setString(4, email);
            pstmt.setString(5, phone);
            pstmt.setString(6, services);
            pstmt.setDouble(7, 0.0);
            pstmt.setString(8, LocalDateTime.now().toString());
            pstmt.executeUpdate();
        }
    }


    public static List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT e.*, v.name as venue_name, c.contact_person as client_name, " +
                "(SELECT COUNT(*) FROM registrations WHERE event_id = e.id) as registered " +
                "FROM events e " +
                "LEFT JOIN venues v ON e.venue_id = v.id " +
                "LEFT JOIN clients c ON e.client_id = c.id";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                events.add(new Event(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("type"),
                        rs.getInt("client_id"),
                        rs.getString("client_name"),
                        rs.getInt("venue_id"),
                        rs.getString("venue_name"),
                        LocalDateTime.parse(rs.getString("date_time")),
                        rs.getInt("capacity"),
                        rs.getDouble("budget"),
                        rs.getString("status"),
                        rs.getInt("registered")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return events;
    }

    public static void addEvent(String name, String desc, String type, Integer clientId,
                                int venueId, LocalDateTime dateTime, int capacity,
                                double budget, int createdBy) throws SQLException {
        String sql = "INSERT INTO events (name, description, type, client_id, venue_id, date_time, capacity, budget, status, created_by, created_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, desc);
            pstmt.setString(3, type);
            if (clientId != null) {
                pstmt.setInt(4, clientId);
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }
            pstmt.setInt(5, venueId);
            pstmt.setString(6, dateTime.toString());
            pstmt.setInt(7, capacity);
            pstmt.setDouble(8, budget);
            pstmt.setString(9, "Pending");
            pstmt.setInt(10, createdBy);
            pstmt.setString(11, LocalDateTime.now().toString());
            pstmt.executeUpdate();
            System.out.println("✓ Event created successfully!");
        }
    }

    public static void updateEventStatus(int eventId, String status) throws SQLException {
        String sql = "UPDATE events SET status = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, eventId);
            pstmt.executeUpdate();
        }
    }

    public static boolean isVenueAvailable(int venueId, LocalDateTime dateTime, int excludeEventId) {
        String sql = "SELECT COUNT(*) FROM events WHERE venue_id = ? AND date_time = ? AND id != ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, venueId);
            pstmt.setString(2, dateTime.toString());
            pstmt.setInt(3, excludeEventId);
            ResultSet rs = pstmt.executeQuery();
            rs.next();
            return rs.getInt(1) == 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public static List<Expense> getEventExpenses(int eventId) {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT * FROM expenses WHERE event_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                expenses.add(new Expense(
                        rs.getInt("id"),
                        rs.getInt("event_id"),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getDouble("amount"),
                        rs.getInt("paid") == 1,
                        LocalDateTime.parse(rs.getString("date"))
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return expenses;
    }

    public static void addExpense(int eventId, String category, String description,
                                  double amount, boolean paid) throws SQLException {
        String sql = "INSERT INTO expenses (event_id, category, description, amount, paid, date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            pstmt.setString(2, category);
            pstmt.setString(3, description);
            pstmt.setDouble(4, amount);
            pstmt.setInt(5, paid ? 1 : 0);
            pstmt.setString(6, LocalDateTime.now().toString());
            pstmt.executeUpdate();
        }
    }


    public static List<Task> getEventTasks(int eventId) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE event_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String dueDateStr = rs.getString("due_date");
                LocalDateTime dueDate = dueDateStr != null ? LocalDateTime.parse(dueDateStr) : null;
                tasks.add(new Task(
                        rs.getInt("id"),
                        rs.getInt("event_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("assigned_to"),
                        dueDate,
                        rs.getString("status"),
                        rs.getString("priority")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    public static void addTask(int eventId, String title, String description, String assignedTo,
                               LocalDateTime dueDate, String priority) throws SQLException {
        String sql = "INSERT INTO tasks (event_id, title, description, assigned_to, due_date, status, priority) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            pstmt.setString(2, title);
            pstmt.setString(3, description);
            pstmt.setString(4, assignedTo);
            pstmt.setString(5, dueDate != null ? dueDate.toString() : null);
            pstmt.setString(6, "Pending");
            pstmt.setString(7, priority);
            pstmt.executeUpdate();
        }
    }

    public static void updateTaskStatus(int taskId, String status) throws SQLException {
        String sql = "UPDATE tasks SET status = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, taskId);
            pstmt.executeUpdate();
        }
    }


    public static List<Participant> getAllParticipants() {
        List<Participant> participants = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM participants")) {

            while (rs.next()) {
                participants.add(new Participant(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return participants;
    }

    public static int addParticipant(String name, String email, String phone) throws SQLException {
        String checkSql = "SELECT id FROM participants WHERE email = ?";
        try (Connection conn = getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, email);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        }

        String sql = "INSERT INTO participants (name, email, phone) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, phone);
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return -1;
    }

    public static boolean registerForEvent(int eventId, int participantId) throws SQLException {
        String sql = "INSERT INTO registrations (event_id, participant_id, registration_date) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            pstmt.setInt(2, participantId);
            pstmt.setString(3, LocalDateTime.now().toString());
            return pstmt.executeUpdate() > 0;
        }
    }

    public static List<Registration> getEventRegistrations(int eventId) {
        List<Registration> registrations = new ArrayList<>();
        String sql = "SELECT r.*, e.name as event_name, p.name as participant_name " +
                "FROM registrations r " +
                "JOIN events e ON r.event_id = e.id " +
                "JOIN participants p ON r.participant_id = p.id " +
                "WHERE r.event_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                registrations.add(new Registration(
                        rs.getInt("id"),
                        rs.getInt("event_id"),
                        rs.getString("event_name"),
                        rs.getInt("participant_id"),
                        rs.getString("participant_name"),
                        LocalDateTime.parse(rs.getString("registration_date")),
                        rs.getInt("attended") == 1
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return registrations;
    }

    public static void updateAttendance(int registrationId, boolean attended) throws SQLException {
        String sql = "UPDATE registrations SET attended = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, attended ? 1 : 0);
            pstmt.setInt(2, registrationId);
            pstmt.executeUpdate();
        }
    }


    public static void addFeedback(int eventId, String email, int rating, String comments) throws SQLException {
        String sql = "INSERT INTO feedback (event_id, participant_email, rating, comments, submitted_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            pstmt.setString(2, email);
            pstmt.setInt(3, rating);
            pstmt.setString(4, comments);
            pstmt.setString(5, LocalDateTime.now().toString());
            pstmt.executeUpdate();
        }
    }

    public static List<Feedback> getEventFeedback(int eventId) {
        List<Feedback> feedbackList = new ArrayList<>();
        String sql = "SELECT * FROM feedback WHERE event_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                feedbackList.add(new Feedback(
                        rs.getInt("id"),
                        rs.getInt("event_id"),
                        rs.getString("participant_email"),
                        rs.getInt("rating"),
                        rs.getString("comments"),
                        LocalDateTime.parse(rs.getString("submitted_date"))
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return feedbackList;
    }


    public static void addComplaint(int eventId, String name, String email, String message) throws SQLException {
        String sql = "INSERT INTO complaints (event_id, participant_name, email, message, submitted_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            pstmt.setString(2, name);
            pstmt.setString(3, email);
            pstmt.setString(4, message);
            pstmt.setString(5, LocalDateTime.now().toString());
            pstmt.executeUpdate();
        }
    }

    public static List<Complaint> getAllComplaints() {
        List<Complaint> complaints = new ArrayList<>();
        String sql = "SELECT c.*, e.name as event_name FROM complaints c " +
                "LEFT JOIN events e ON c.event_id = e.id ORDER BY c.submitted_date DESC";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                complaints.add(new Complaint(
                        rs.getInt("id"),
                        rs.getInt("event_id"),
                        rs.getString("event_name"),
                        rs.getString("participant_name"),
                        rs.getString("email"),
                        rs.getString("message"),
                        LocalDateTime.parse(rs.getString("submitted_date")),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return complaints;
    }

    public static void updateComplaintStatus(int complaintId, String status) throws SQLException {
        String sql = "UPDATE complaints SET status = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, complaintId);
            pstmt.executeUpdate();
        }
    }



    static class User {
        private int id;
        private String username;
        private String fullName;
        private String email;
        private String phone;
        private String role;

        public User(int id, String username, String fullName, String email, String phone, String role) {
            this.id = id;
            this.username = username;
            this.fullName = fullName;
            this.email = email;
            this.phone = phone;
            this.role = role;
        }

        public int getId() { return id; }
        public String getUsername() { return username; }
        public String getFullName() { return fullName; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getRole() { return role; }
        public boolean isPlanner() { return "PLANNER".equals(role); }
        public boolean isClient() { return "CLIENT".equals(role); }
        public boolean isParticipant() { return "PARTICIPANT".equals(role); }
    }

    static class Client {
        private int id;
        private int userId;
        private String companyName;
        private String contactPerson;
        private String email;
        private String phone;
        private String address;
        private String preferences;

        public Client(int id, int userId, String companyName, String contactPerson,
                      String email, String phone, String address, String preferences) {
            this.id = id;
            this.userId = userId;
            this.companyName = companyName;
            this.contactPerson = contactPerson;
            this.email = email;
            this.phone = phone;
            this.address = address;
            this.preferences = preferences;
        }

        public int getId() { return id; }
        public int getUserId() { return userId; }
        public String getCompanyName() { return companyName; }
        public String getContactPerson() { return contactPerson; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getAddress() { return address; }
        public String getPreferences() { return preferences; }

        @Override
        public String toString() {
            return contactPerson + (companyName != null && !companyName.isEmpty() ? " - " + companyName : "");
        }
    }

    static class Vendor {
        private int id;
        private String name;
        private String type;
        private String contactPerson;
        private String email;
        private String phone;
        private String services;
        private double rating;

        public Vendor(int id, String name, String type, String contactPerson,
                      String email, String phone, String services, double rating) {
            this.id = id;
            this.name = name;
            this.type = type;
            this.contactPerson = contactPerson;
            this.email = email;
            this.phone = phone;
            this.services = services;
            this.rating = rating;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getType() { return type; }
        public String getContactPerson() { return contactPerson; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getServices() { return services; }
        public double getRating() { return rating; }

        @Override
        public String toString() {
            return name + " (" + type + ") - Rating: " + String.format("%.1f", rating);
        }
    }

    static class Event {
        private int id;
        private String name;
        private String description;
        private String type;
        private int clientId;
        private String clientName;
        private int venueId;
        private String venueName;
        private LocalDateTime dateTime;
        private int capacity;
        private double budget;
        private String status;
        private int registeredCount;

        public Event(int id, String name, String description, String type, int clientId,
                     String clientName, int venueId, String venueName, LocalDateTime dateTime,
                     int capacity, double budget, String status, int registeredCount) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.type = type;
            this.clientId = clientId;
            this.clientName = clientName;
            this.venueId = venueId;
            this.venueName = venueName;
            this.dateTime = dateTime;
            this.capacity = capacity;
            this.budget = budget;
            this.status = status;
            this.registeredCount = registeredCount;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getType() { return type; }
        public int getClientId() { return clientId; }
        public String getClientName() { return clientName; }
        public int getVenueId() { return venueId; }
        public String getVenueName() { return venueName; }
        public LocalDateTime getDateTime() { return dateTime; }
        public int getCapacity() { return capacity; }
        public double getBudget() { return budget; }
        public String getStatus() { return status; }
        public int getRegisteredCount() { return registeredCount; }

        public boolean isFull() {
            return registeredCount >= capacity;
        }

        public int getAvailableSlots() {
            return capacity - registeredCount;
        }

        public String getFormattedDateTime() {
            return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        }

        @Override
        public String toString() {
            return name + " (" + getFormattedDateTime() + ") - " + type;
        }
    }

    static class Venue {
        private int id;
        private String name;
        private String location;
        private int capacity;
        private double pricePerDay;

        public Venue(int id, String name, String location, int capacity, double pricePerDay) {
            this.id = id;
            this.name = name;
            this.location = location;
            this.capacity = capacity;
            this.pricePerDay = pricePerDay;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getLocation() { return location; }
        public int getCapacity() { return capacity; }
        public double getPricePerDay() { return pricePerDay; }

        @Override
        public String toString() {
            return name + " (" + location + ") - $" + String.format("%.2f", pricePerDay) + "/day";
        }
    }

    static class Expense {
        private int id;
        private int eventId;
        private String category;
        private String description;
        private double amount;
        private boolean paid;
        private LocalDateTime date;

        public Expense(int id, int eventId, String category, String description,
                       double amount, boolean paid, LocalDateTime date) {
            this.id = id;
            this.eventId = eventId;
            this.category = category;
            this.description = description;
            this.amount = amount;
            this.paid = paid;
            this.date = date;
        }

        public int getId() { return id; }
        public int getEventId() { return eventId; }
        public String getCategory() { return category; }
        public String getDescription() { return description; }
        public double getAmount() { return amount; }
        public boolean isPaid() { return paid; }
        public LocalDateTime getDate() { return date; }

        public String getFormattedDate() {
            return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        }
    }

    static class Task {
        private int id;
        private int eventId;
        private String title;
        private String description;
        private String assignedTo;
        private LocalDateTime dueDate;
        private String status;
        private String priority;

        public Task(int id, int eventId, String title, String description,
                    String assignedTo, LocalDateTime dueDate, String status, String priority) {
            this.id = id;
            this.eventId = eventId;
            this.title = title;
            this.description = description;
            this.assignedTo = assignedTo;
            this.dueDate = dueDate;
            this.status = status;
            this.priority = priority;
        }

        public int getId() { return id; }
        public int getEventId() { return eventId; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getAssignedTo() { return assignedTo; }
        public LocalDateTime getDueDate() { return dueDate; }
        public String getStatus() { return status; }
        public String getPriority() { return priority; }

        public String getFormattedDueDate() {
            return dueDate != null ? dueDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "N/A";
        }
    }

    static class Participant {
        private int id;
        private String name;
        private String email;
        private String phone;

        public Participant(int id, String name, String email, String phone) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.phone = phone;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }

        @Override
        public String toString() {
            return name + " (" + email + ")";
        }
    }

    static class Registration {
        private int id;
        private int eventId;
        private String eventName;
        private int participantId;
        private String participantName;
        private LocalDateTime registrationDate;
        private boolean attended;

        public Registration(int id, int eventId, String eventName, int participantId,
                            String participantName, LocalDateTime registrationDate, boolean attended) {
            this.id = id;
            this.eventId = eventId;
            this.eventName = eventName;
            this.participantId = participantId;
            this.participantName = participantName;
            this.registrationDate = registrationDate;
            this.attended = attended;
        }

        public int getId() { return id; }
        public int getEventId() { return eventId; }
        public String getEventName() { return eventName; }
        public int getParticipantId() { return participantId; }
        public String getParticipantName() { return participantName; }
        public LocalDateTime getRegistrationDate() { return registrationDate; }
        public boolean isAttended() { return attended; }

        public String getFormattedDate() {
            return registrationDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        }
    }

    static class Feedback {
        private int id;
        private int eventId;
        private String participantEmail;
        private int rating;
        private String comments;
        private LocalDateTime submittedDate;

        public Feedback(int id, int eventId, String participantEmail, int rating,
                        String comments, LocalDateTime submittedDate) {
            this.id = id;
            this.eventId = eventId;
            this.participantEmail = participantEmail;
            this.rating = rating;
            this.comments = comments;
            this.submittedDate = submittedDate;
        }

        public int getId() { return id; }
        public int getEventId() { return eventId; }
        public String getParticipantEmail() { return participantEmail; }
        public int getRating() { return rating; }
        public String getComments() { return comments; }
        public LocalDateTime getSubmittedDate() { return submittedDate; }

        public String getFormattedDate() {
            return submittedDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        }
    }

    static class Complaint {
        private int id;
        private int eventId;
        private String eventName;
        private String participantName;
        private String email;
        private String message;
        private LocalDateTime submittedDate;
        private String status;

        public Complaint(int id, int eventId, String eventName, String participantName,
                         String email, String message, LocalDateTime submittedDate, String status) {
            this.id = id;
            this.eventId = eventId;
            this.eventName = eventName;
            this.participantName = participantName;
            this.email = email;
            this.message = message;
            this.submittedDate = submittedDate;
            this.status = status;
        }

        public int getId() { return id; }
        public int getEventId() { return eventId; }
        public String getEventName() { return eventName; }
        public String getParticipantName() { return participantName; }
        public String getEmail() { return email; }
        public String getMessage() { return message; }
        public LocalDateTime getSubmittedDate() { return submittedDate; }
        public String getStatus() { return status; }

        public String getFormattedDate() {
            return submittedDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        }
    }



    static class LoginFrame extends JFrame {
        private JTextField usernameField;
        private JPasswordField passwordField;
        private JPanel mainPanel;
        private CardLayout cardLayout;

        public LoginFrame() {
            setTitle("Event Management System - Login");
            setSize(500, 650);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);
            setResizable(false);

            cardLayout = new CardLayout();
            mainPanel = new JPanel(cardLayout);

            mainPanel.add(createLoginPanel(), "login");
            mainPanel.add(createRegisterPanel(), "register");

            add(mainPanel);
            setVisible(true);
        }

        private JPanel createLoginPanel() {
            JPanel panel = new JPanel();
            panel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            panel.setLayout(new BorderLayout());


            JPanel headerPanel = new JPanel();
            headerPanel.setBackground(EventManagementSystem.PRIMARY_COLOR);
            headerPanel.setPreferredSize(new Dimension(500, 120));
            headerPanel.setLayout(new GridBagLayout());

            JLabel titleLabel = new JLabel("Event Management System");
            titleLabel.setFont(EventManagementSystem.TITLE_FONT);
            titleLabel.setForeground(Color.WHITE);
            headerPanel.add(titleLabel);


            JPanel formPanel = new JPanel();
            formPanel.setBackground(Color.WHITE);
            formPanel.setLayout(new GridBagLayout());
            formPanel.setBorder(new EmptyBorder(40, 40, 40, 40));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(10, 10, 10, 10);

            JLabel loginLabel = new JLabel("Login to Your Account");
            loginLabel.setFont(EventManagementSystem.HEADER_FONT);
            loginLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
            formPanel.add(loginLabel, gbc);

            gbc.gridwidth = 1;
            gbc.gridy = 1;
            JLabel userLabel = new JLabel("Username:");
            userLabel.setFont(EventManagementSystem.NORMAL_FONT);
            formPanel.add(userLabel, gbc);

            gbc.gridy = 2;
            usernameField = new JTextField(20);
            usernameField.setFont(EventManagementSystem.NORMAL_FONT);
            usernameField.setPreferredSize(new Dimension(300, 35));
            usernameField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
            formPanel.add(usernameField, gbc);

            gbc.gridy = 3;
            JLabel passLabel = new JLabel("Password:");
            passLabel.setFont(EventManagementSystem.NORMAL_FONT);
            formPanel.add(passLabel, gbc);

            gbc.gridy = 4;
            passwordField = new JPasswordField(20);
            passwordField.setFont(EventManagementSystem.NORMAL_FONT);
            passwordField.setPreferredSize(new Dimension(300, 35));
            passwordField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
            formPanel.add(passwordField, gbc);


            gbc.gridy = 5;
            gbc.insets = new Insets(30, 10, 5, 10);
            JLabel roleLabel = new JLabel("Select Your Role:");
            roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            roleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            formPanel.add(roleLabel, gbc);

            gbc.gridy = 6;
            gbc.insets = new Insets(10, 10, 5, 10);
            JButton plannerBtn = EventManagementSystem.createStyledButton("🎯 Event Planner", EventManagementSystem.PRIMARY_COLOR);
            plannerBtn.setPreferredSize(new Dimension(300, 45));
            plannerBtn.addActionListener(e -> login("PLANNER"));
            formPanel.add(plannerBtn, gbc);

            gbc.gridy = 7;
            gbc.insets = new Insets(5, 10, 5, 10);
            JButton clientBtn = EventManagementSystem.createStyledButton("🏢 Client", EventManagementSystem.WARNING_COLOR);
            clientBtn.setPreferredSize(new Dimension(300, 45));
            clientBtn.addActionListener(e -> login("CLIENT"));
            formPanel.add(clientBtn, gbc);

            gbc.gridy = 8;
            JButton participantBtn = EventManagementSystem.createStyledButton("🎫 Participant", EventManagementSystem.SUCCESS_COLOR);
            participantBtn.setPreferredSize(new Dimension(300, 45));
            participantBtn.addActionListener(e -> login("PARTICIPANT"));
            formPanel.add(participantBtn, gbc);

            gbc.gridy = 9;
            gbc.insets = new Insets(20, 10, 10, 10);
            JLabel registerLabel = new JLabel("<html><u>Don't have an account? Register here</u></html>");
            registerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            registerLabel.setForeground(EventManagementSystem.PRIMARY_COLOR);
            registerLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            registerLabel.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    cardLayout.show(mainPanel, "register");
                }
            });
            formPanel.add(registerLabel, gbc);

            panel.add(headerPanel, BorderLayout.NORTH);
            panel.add(formPanel, BorderLayout.CENTER);

            return panel;
        }

        private JPanel createRegisterPanel() {
            JPanel panel = new JPanel();
            panel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            panel.setLayout(new BorderLayout());

            // Header
            JPanel headerPanel = new JPanel();
            headerPanel.setBackground(EventManagementSystem.SUCCESS_COLOR);
            headerPanel.setPreferredSize(new Dimension(500, 100));
            headerPanel.setLayout(new GridBagLayout());

            JLabel titleLabel = new JLabel("Create New Account");
            titleLabel.setFont(EventManagementSystem.TITLE_FONT);
            titleLabel.setForeground(Color.WHITE);
            headerPanel.add(titleLabel);


            JPanel formPanel = new JPanel();
            formPanel.setBackground(Color.WHITE);
            formPanel.setLayout(new GridBagLayout());
            formPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(8, 10, 8, 10);
            gbc.gridx = 0;

            JTextField regFullName = createStyledTextField();
            JTextField regUsername = createStyledTextField();
            JTextField regEmail = createStyledTextField();
            JTextField regPhone = createStyledTextField();
            JPasswordField regPassword = createStyledPasswordField();
            JPasswordField regConfirmPass = createStyledPasswordField();

            String[] roles = {"Participant", "Client", "Event Planner"};
            JComboBox<String> roleCombo = new JComboBox<>(roles);
            roleCombo.setFont(EventManagementSystem.NORMAL_FONT);
            roleCombo.setPreferredSize(new Dimension(300, 35));

            gbc.gridy = 0;
            formPanel.add(new JLabel("Full Name:"), gbc);
            gbc.gridy = 1;
            formPanel.add(regFullName, gbc);

            gbc.gridy = 2;
            formPanel.add(new JLabel("Username:"), gbc);
            gbc.gridy = 3;
            formPanel.add(regUsername, gbc);

            gbc.gridy = 4;
            formPanel.add(new JLabel("Email:"), gbc);
            gbc.gridy = 5;
            formPanel.add(regEmail, gbc);

            gbc.gridy = 6;
            formPanel.add(new JLabel("Phone:"), gbc);
            gbc.gridy = 7;
            formPanel.add(regPhone, gbc);

            gbc.gridy = 8;
            formPanel.add(new JLabel("Password:"), gbc);
            gbc.gridy = 9;
            formPanel.add(regPassword, gbc);

            gbc.gridy = 10;
            formPanel.add(new JLabel("Confirm Password:"), gbc);
            gbc.gridy = 11;
            formPanel.add(regConfirmPass, gbc);

            gbc.gridy = 12;
            formPanel.add(new JLabel("Account Type:"), gbc);
            gbc.gridy = 13;
            formPanel.add(roleCombo, gbc);

            gbc.gridy = 14;
            gbc.insets = new Insets(20, 10, 10, 10);
            JButton registerBtn = EventManagementSystem.createStyledButton("Register", EventManagementSystem.SUCCESS_COLOR);
            registerBtn.setPreferredSize(new Dimension(300, 45));
            registerBtn.addActionListener(e -> {
                String fullName = regFullName.getText().trim();
                String username = regUsername.getText().trim();
                String email = regEmail.getText().trim();
                String phone = regPhone.getText().trim();
                String password = new String(regPassword.getPassword());
                String confirmPass = new String(regConfirmPass.getPassword());
                String selectedRole = roleCombo.getSelectedItem().toString();


                String role = selectedRole.equals("Event Planner") ? "PLANNER" :
                        selectedRole.equals("Client") ? "CLIENT" : "PARTICIPANT";

                if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "All fields except phone are required!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!password.equals(confirmPass)) {
                    JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (password.length() < 6) {
                    JOptionPane.showMessageDialog(this, "Password must be at least 6 characters!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    DatabaseManager.registerUser(username, password, fullName, email, phone, role);
                    JOptionPane.showMessageDialog(this,
                            "Registration successful!\n\nYou can now login as:\nUsername: " + username + "\nRole: " + selectedRole,
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);


                    regFullName.setText("");
                    regUsername.setText("");
                    regEmail.setText("");
                    regPhone.setText("");
                    regPassword.setText("");
                    regConfirmPass.setText("");

                    cardLayout.show(mainPanel, "login");
                } catch (SQLException ex) {
                    if (ex.getMessage().contains("UNIQUE")) {
                        JOptionPane.showMessageDialog(this, "Username already exists!", "Error", JOptionPane.ERROR_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            formPanel.add(registerBtn, gbc);

            gbc.gridy = 15;
            gbc.insets = new Insets(10, 10, 10, 10);
            JLabel loginLabel = new JLabel("<html><u>Already have an account? Login here</u></html>");
            loginLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            loginLabel.setForeground(EventManagementSystem.PRIMARY_COLOR);
            loginLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            loginLabel.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    cardLayout.show(mainPanel, "login");
                }
            });
            formPanel.add(loginLabel, gbc);

            panel.add(headerPanel, BorderLayout.NORTH);


            JScrollPane scrollPane = new JScrollPane(formPanel);
            scrollPane.setBorder(null);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            panel.add(scrollPane, BorderLayout.CENTER);

            return panel;
        }

        private JTextField createStyledTextField() {
            JTextField field = new JTextField(20);
            field.setFont(EventManagementSystem.NORMAL_FONT);
            field.setPreferredSize(new Dimension(300, 35));
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
            return field;
        }

        private JPasswordField createStyledPasswordField() {
            JPasswordField field = new JPasswordField(20);
            field.setFont(EventManagementSystem.NORMAL_FONT);
            field.setPreferredSize(new Dimension(300, 35));
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
            return field;
        }

        private void login(String requiredRole) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            System.out.println("\n=== LOGIN ATTEMPT ===");
            System.out.println("Username: " + username);
            System.out.println("Required role: " + requiredRole);

            if (username.isEmpty() || password.isEmpty()) {
                System.out.println("✗ Empty credentials");
                JOptionPane.showMessageDialog(this, "Please enter username and password", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            User user = DatabaseManager.authenticateUser(username, password);

            if (user != null) {
                System.out.println("✓ User found: " + user.getFullName() + " (" + user.getRole() + ")");


                if (!user.getRole().equals(requiredRole)) {
                    System.out.println("✗ Role mismatch - User is " + user.getRole() + " but tried to login as " + requiredRole);
                    String roleName = requiredRole.equals("PLANNER") ? "Event Planner" :
                            requiredRole.equals("CLIENT") ? "Client" : "Participant";
                    JOptionPane.showMessageDialog(this,
                            "Your account is not registered as " + roleName + "!\n\nYour role: " + getRoleDisplayName(user.getRole()),
                            "Access Denied",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                System.out.println("✓ Login successful!");
                System.out.println("===================\n");
                dispose();


                switch (user.getRole()) {
                    case "PLANNER":
                        new PlannerDashboard(user);
                        break;
                    case "CLIENT":
                        new ClientDashboard(user);
                        break;
                    case "PARTICIPANT":
                        new ParticipantDashboard(user);
                        break;
                    default:
                        JOptionPane.showMessageDialog(this, "Invalid user role!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                System.out.println("✗ Invalid credentials");
                System.out.println("===================\n");
                JOptionPane.showMessageDialog(this,
                        "Invalid credentials!\n\nDefault accounts:\n" +
                                "Planner: planner/planner123\n" +
                                "Client: client/client123\n" +
                                "Participant: participant/participant123",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        private String getRoleDisplayName(String role) {
            switch (role) {
                case "PLANNER": return "Event Planner";
                case "CLIENT": return "Client";
                case "PARTICIPANT": return "Participant";
                default: return role;
            }
        }
    }

    static class PlannerDashboard extends JFrame {
        private User user;

        public PlannerDashboard(User user) {
            this.user = user;
            setTitle("Event Planner Dashboard - " + user.getFullName());
            setSize(1200, 700);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);


            JPanel topPanel = new JPanel(new BorderLayout());
            topPanel.setBackground(EventManagementSystem.PRIMARY_COLOR);
            topPanel.setPreferredSize(new Dimension(1200, 60));
            topPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

            JLabel welcomeLabel = new JLabel("🎯 Welcome, " + user.getFullName() + " (Event Planner)");
            welcomeLabel.setFont(EventManagementSystem.HEADER_FONT);
            welcomeLabel.setForeground(Color.BLACK);

            JButton logoutBtn = EventManagementSystem.createStyledButton("Logout", EventManagementSystem.DANGER_COLOR);
            logoutBtn.setPreferredSize(new Dimension(100, 35));
            logoutBtn.addActionListener(e -> {
                dispose();
                new LoginFrame();
            });

            topPanel.add(welcomeLabel, BorderLayout.WEST);
            topPanel.add(logoutBtn, BorderLayout.EAST);


            JTabbedPane tabbedPane = new JTabbedPane();
            tabbedPane.setFont(EventManagementSystem.NORMAL_FONT);
            tabbedPane.addTab("📅 Event Management", new PlannerEventPanel(user));
            tabbedPane.addTab("🏢 Clients", new ClientManagementPanel(user));
            tabbedPane.addTab("🛠️ Vendors", new VendorManagementPanel());
            tabbedPane.addTab("🏛️ Venues", new VenueManagementPanel());
            tabbedPane.addTab("👥 Participants", new ParticipantManagementPanel());
            tabbedPane.addTab("📋 Complaints", new ComplaintManagementPanel());
            tabbedPane.addTab("📊 Reports", new ReportsPanel());

            add(topPanel, BorderLayout.NORTH);
            add(tabbedPane, BorderLayout.CENTER);
            setVisible(true);
        }
    }


    static class ClientDashboard extends JFrame {
        private User user;

        public ClientDashboard(User user) {
            this.user = user;
            setTitle("Client Dashboard - " + user.getFullName());
            setSize(1200, 700);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);


            JPanel topPanel = new JPanel(new BorderLayout());
            topPanel.setBackground(EventManagementSystem.WARNING_COLOR);
            topPanel.setPreferredSize(new Dimension(1200, 60));
            topPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

            JLabel welcomeLabel = new JLabel("🏢 Welcome, " + user.getFullName() + " (Client)");
            welcomeLabel.setFont(EventManagementSystem.HEADER_FONT);
            welcomeLabel.setForeground(Color.BLACK);

            JButton logoutBtn = EventManagementSystem.createStyledButton("Logout", EventManagementSystem.DANGER_COLOR);
            logoutBtn.setPreferredSize(new Dimension(100, 35));
            logoutBtn.addActionListener(e -> {
                dispose();
                new LoginFrame();
            });

            topPanel.add(welcomeLabel, BorderLayout.WEST);
            topPanel.add(logoutBtn, BorderLayout.EAST);


            JTabbedPane tabbedPane = new JTabbedPane();
            tabbedPane.setFont(EventManagementSystem.NORMAL_FONT);
            tabbedPane.addTab("📝 Request Event", new EventRequestPanel(user));
            tabbedPane.addTab("🎉 My Events", new MyEventsPanel(user));
            tabbedPane.addTab("💰 Budget & Payments", new ClientBudgetPanel(user));
            tabbedPane.addTab("⭐ Feedback", new ClientFeedbackPanel(user));
            tabbedPane.addTab("💬 Messages", new ClientMessagesPanel(user));

            add(topPanel, BorderLayout.NORTH);
            add(tabbedPane, BorderLayout.CENTER);
            setVisible(true);
        }
    }


    static class ParticipantDashboard extends JFrame {
        private User user;

        public ParticipantDashboard(User user) {
            this.user = user;
            setTitle("Participant Dashboard - " + user.getFullName());
            setSize(1200, 700);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);


            JPanel topPanel = new JPanel(new BorderLayout());
            topPanel.setBackground(EventManagementSystem.SUCCESS_COLOR);
            topPanel.setPreferredSize(new Dimension(1200, 60));
            topPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

            JLabel welcomeLabel = new JLabel("🎫 Welcome, " + user.getFullName() + " (Participant)");
            welcomeLabel.setFont(EventManagementSystem.HEADER_FONT);
            welcomeLabel.setForeground(Color.BLACK);

            JButton logoutBtn = EventManagementSystem.createStyledButton("Logout", EventManagementSystem.DANGER_COLOR);
            logoutBtn.setPreferredSize(new Dimension(100, 35));
            logoutBtn.addActionListener(e -> {
                dispose();
                new LoginFrame();
            });

            topPanel.add(welcomeLabel, BorderLayout.WEST);
            topPanel.add(logoutBtn, BorderLayout.EAST);


            JTabbedPane tabbedPane = new JTabbedPane();
            tabbedPane.setFont(EventManagementSystem.NORMAL_FONT);
            tabbedPane.addTab("🎉 Browse Events", new EventBrowsePanel());
            tabbedPane.addTab("📋 My Registrations", new MyRegistrationsPanel(user));
            tabbedPane.addTab("⭐ Give Feedback", new ParticipantFeedbackPanel(user));
            tabbedPane.addTab("💬 Submit Complaint", new ParticipantComplaintPanel(user));

            add(topPanel, BorderLayout.NORTH);
            add(tabbedPane, BorderLayout.CENTER);
            setVisible(true);
        }
    }

    static class PlannerEventPanel extends JPanel {
        private JTable eventTable;
        private DefaultTableModel tableModel;
        private User user;

        public PlannerEventPanel(User user) {
            this.user = user;
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));


            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            JLabel titleLabel = new JLabel("Event Management");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.add(titleLabel);


            String[] columns = {"ID", "Name", "Type", "Client", "Venue", "Date & Time", "Reg/Cap", "Budget", "Status"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            eventTable = new JTable(tableModel);
            eventTable.setFont(EventManagementSystem.NORMAL_FONT);
            eventTable.setRowHeight(30);
            eventTable.getTableHeader().setFont(EventManagementSystem.NORMAL_FONT);
            eventTable.getTableHeader().setBackground(EventManagementSystem.PRIMARY_COLOR);
            eventTable.getTableHeader().setForeground(Color.BLACK);

            JScrollPane scrollPane = new JScrollPane(eventTable);


            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            buttonPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);

            JButton addBtn = EventManagementSystem.createStyledButton("➕ Create Event", EventManagementSystem.SUCCESS_COLOR);
            JButton viewBtn = EventManagementSystem.createStyledButton("👥 View Registrations", EventManagementSystem.PRIMARY_COLOR);
            JButton budgetBtn = EventManagementSystem.createStyledButton("💰 Manage Budget", EventManagementSystem.WARNING_COLOR);
            JButton tasksBtn = EventManagementSystem.createStyledButton("📋 Manage Tasks", EventManagementSystem.SECONDARY_COLOR);
            JButton statusBtn = EventManagementSystem.createStyledButton("🔄 Change Status", EventManagementSystem.PRIMARY_COLOR);
            JButton refreshBtn = EventManagementSystem.createStyledButton("🔄 Refresh", EventManagementSystem.SECONDARY_COLOR);

            addBtn.addActionListener(e -> showCreateEventDialog());
            viewBtn.addActionListener(e -> viewRegistrations());
            budgetBtn.addActionListener(e -> manageBudget());
            tasksBtn.addActionListener(e -> manageTasks());
            statusBtn.addActionListener(e -> changeEventStatus());
            refreshBtn.addActionListener(e -> loadEvents());

            buttonPanel.add(addBtn);
            buttonPanel.add(viewBtn);
            buttonPanel.add(budgetBtn);
            buttonPanel.add(tasksBtn);
            buttonPanel.add(statusBtn);
            buttonPanel.add(refreshBtn);

            add(headerPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            loadEvents();
        }

        private void loadEvents() {
            tableModel.setRowCount(0);
            List<Event> events = DatabaseManager.getAllEvents();
            for (Event event : events) {
                tableModel.addRow(new Object[]{
                        event.getId(),
                        event.getName(),
                        event.getType(),
                        event.getClientName() != null ? event.getClientName() : "N/A",
                        event.getVenueName(),
                        event.getFormattedDateTime(),
                        event.getRegisteredCount() + "/" + event.getCapacity(),
                        "$" + String.format("%.2f", event.getBudget()),
                        event.getStatus()
                });
            }
        }

        private void showCreateEventDialog() {
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Create New Event", true);
            dialog.setSize(600, 700);
            dialog.setLocationRelativeTo(this);

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(new EmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.gridx = 0;

            JTextField nameField = new JTextField(25);
            JTextArea descArea = new JTextArea(3, 25);
            descArea.setLineWrap(true);
            JScrollPane descScroll = new JScrollPane(descArea);

            String[] eventTypes = {"Wedding", "Conference", "Seminar", "Party", "Concert", "Workshop", "Corporate Event", "Birthday", "Other"};
            JComboBox<String> typeCombo = new JComboBox<>(eventTypes);

            List<Client> clients = DatabaseManager.getAllClients();
            Client[] clientArray = new Client[clients.size() + 1];
            clientArray[0] = null;
            for (int i = 0; i < clients.size(); i++) {
                clientArray[i + 1] = clients.get(i);
            }
            JComboBox<Client> clientCombo = new JComboBox<>(clientArray);
            clientCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value == null) {
                        setText("-- No Client --");
                    }
                    return this;
                }
            });

            List<Venue> venues = DatabaseManager.getAllVenues();
            JComboBox<Venue> venueCombo = new JComboBox<>(venues.toArray(new Venue[0]));

            JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
            JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd HH:mm");
            dateSpinner.setEditor(dateEditor);

            JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(50, 1, 1000, 10));
            JSpinner budgetSpinner = new JSpinner(new SpinnerNumberModel(1000.0, 0.0, 1000000.0, 100.0));

            gbc.gridy = 0;
            panel.add(new JLabel("Event Name:*"), gbc);
            gbc.gridy = 1;
            panel.add(nameField, gbc);

            gbc.gridy = 2;
            panel.add(new JLabel("Description:"), gbc);
            gbc.gridy = 3;
            panel.add(descScroll, gbc);

            gbc.gridy = 4;
            panel.add(new JLabel("Event Type:*"), gbc);
            gbc.gridy = 5;
            panel.add(typeCombo, gbc);

            gbc.gridy = 6;
            panel.add(new JLabel("Client:"), gbc);
            gbc.gridy = 7;
            panel.add(clientCombo, gbc);

            gbc.gridy = 8;
            panel.add(new JLabel("Venue:*"), gbc);
            gbc.gridy = 9;
            panel.add(venueCombo, gbc);

            gbc.gridy = 10;
            panel.add(new JLabel("Date & Time:*"), gbc);
            gbc.gridy = 11;
            panel.add(dateSpinner, gbc);

            gbc.gridy = 12;
            panel.add(new JLabel("Capacity:*"), gbc);
            gbc.gridy = 13;
            panel.add(capacitySpinner, gbc);

            gbc.gridy = 14;
            panel.add(new JLabel("Budget:"), gbc);
            gbc.gridy = 15;
            panel.add(budgetSpinner, gbc);

            gbc.gridy = 16;
            gbc.insets = new Insets(20, 10, 10, 10);
            JButton saveBtn = EventManagementSystem.createStyledButton("Create Event", EventManagementSystem.SUCCESS_COLOR);
            saveBtn.addActionListener(e -> {
                String name = nameField.getText().trim();
                String desc = descArea.getText().trim();
                String type = typeCombo.getSelectedItem().toString();
                Client selectedClient = (Client) clientCombo.getSelectedItem();
                Venue venue = (Venue) venueCombo.getSelectedItem();
                java.util.Date date = (java.util.Date) dateSpinner.getValue();
                LocalDateTime dateTime = LocalDateTime.ofInstant(date.toInstant(), java.time.ZoneId.systemDefault());
                int capacity = (Integer) capacitySpinner.getValue();
                double budget = (Double) budgetSpinner.getValue();

                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Event name is required!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!DatabaseManager.isVenueAvailable(venue.getId(), dateTime, -1)) {
                    JOptionPane.showMessageDialog(dialog, "Venue is already booked for this date/time!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    Integer clientId = selectedClient != null ? selectedClient.getId() : null;
                    DatabaseManager.addEvent(name, desc, type, clientId, venue.getId(), dateTime, capacity, budget, user.getId());
                    JOptionPane.showMessageDialog(dialog, "Event created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadEvents();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            });
            panel.add(saveBtn, gbc);

            JScrollPane mainScroll = new JScrollPane(panel);
            mainScroll.getVerticalScrollBar().setUnitIncrement(16);
            dialog.add(mainScroll);
            dialog.setVisible(true);
        }

        private void viewRegistrations() {
            int selectedRow = eventTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an event first!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int eventId = (Integer) tableModel.getValueAt(selectedRow, 0);
            String eventName = (String) tableModel.getValueAt(selectedRow, 1);
            new EventRegistrationsDialog(eventId, eventName);
        }

        private void manageBudget() {
            int selectedRow = eventTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an event first!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int eventId = (Integer) tableModel.getValueAt(selectedRow, 0);
            String eventName = (String) tableModel.getValueAt(selectedRow, 1);
            new BudgetManagementDialog(eventId, eventName);
        }

        private void manageTasks() {
            int selectedRow = eventTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an event first!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int eventId = (Integer) tableModel.getValueAt(selectedRow, 0);
            String eventName = (String) tableModel.getValueAt(selectedRow, 1);
            new TaskManagementDialog(eventId, eventName);
        }

        private void changeEventStatus() {
            int selectedRow = eventTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an event first!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int eventId = (Integer) tableModel.getValueAt(selectedRow, 0);
            String[] statuses = {"Pending", "Confirmed", "In Progress", "Completed", "Cancelled"};
            String newStatus = (String) JOptionPane.showInputDialog(
                    this,
                    "Select new status:",
                    "Change Event Status",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    statuses,
                    statuses[0]
            );

            if (newStatus != null) {
                try {
                    DatabaseManager.updateEventStatus(eventId, newStatus);
                    JOptionPane.showMessageDialog(this, "Status updated to: " + newStatus, "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadEvents();
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }



    static class EventRegistrationsDialog extends JDialog {
        private JTable regTable;
        private DefaultTableModel tableModel;
        private int eventId;

        public EventRegistrationsDialog(int eventId, String eventName) {
            super((Frame) null, "Registrations: " + eventName, true);
            this.eventId = eventId;

            setSize(900, 550);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout(10, 10));

            JPanel headerPanel = new JPanel();
            headerPanel.setBackground(EventManagementSystem.PRIMARY_COLOR);
            headerPanel.setPreferredSize(new Dimension(900, 60));
            JLabel titleLabel = new JLabel("Event Registrations");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(Color.BLACK);
            headerPanel.add(titleLabel);

            String[] columns = {"ID", "Participant Name", "Registration Date", "Attended"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            regTable = new JTable(tableModel);
            regTable.setFont(EventManagementSystem.NORMAL_FONT);
            regTable.setRowHeight(30);
            regTable.getTableHeader().setFont(EventManagementSystem.NORMAL_FONT);
            regTable.getTableHeader().setBackground(EventManagementSystem.PRIMARY_COLOR);
            regTable.getTableHeader().setForeground(Color.BLACK);

            JScrollPane scrollPane = new JScrollPane(regTable);
            scrollPane.setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

            JButton markAttendedBtn = EventManagementSystem.createStyledButton("✓ Mark Attended", EventManagementSystem.SUCCESS_COLOR);
            JButton markNotAttendedBtn = EventManagementSystem.createStyledButton("✗ Not Attended", EventManagementSystem.DANGER_COLOR);
            JButton refreshBtn = EventManagementSystem.createStyledButton("🔄 Refresh", EventManagementSystem.SECONDARY_COLOR);
            JButton closeBtn = EventManagementSystem.createStyledButton("Close", EventManagementSystem.SECONDARY_COLOR);

            markAttendedBtn.addActionListener(e -> updateAttendance(true));
            markNotAttendedBtn.addActionListener(e -> updateAttendance(false));
            refreshBtn.addActionListener(e -> loadRegistrations());
            closeBtn.addActionListener(e -> dispose());

            buttonPanel.add(markAttendedBtn);
            buttonPanel.add(markNotAttendedBtn);
            buttonPanel.add(refreshBtn);
            buttonPanel.add(closeBtn);

            add(headerPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            loadRegistrations();
            setVisible(true);
        }

        private void loadRegistrations() {
            tableModel.setRowCount(0);
            List<Registration> registrations = DatabaseManager.getEventRegistrations(eventId);

            for (Registration reg : registrations) {
                tableModel.addRow(new Object[]{
                        reg.getId(),
                        reg.getParticipantName(),
                        reg.getFormattedDate(),
                        reg.isAttended() ? "✓ Yes" : "✗ No"
                });
            }
        }

        private void updateAttendance(boolean attended) {
            int selectedRow = regTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a registration!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int regId = (Integer) tableModel.getValueAt(selectedRow, 0);

            try {
                DatabaseManager.updateAttendance(regId, attended);
                JOptionPane.showMessageDialog(this, "Attendance updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadRegistrations();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }



    static class BudgetManagementDialog extends JDialog {
        private JTable expenseTable;
        private DefaultTableModel tableModel;
        private int eventId;
        private JLabel totalLabel;
        private JLabel paidLabel;
        private JLabel unpaidLabel;

        public BudgetManagementDialog(int eventId, String eventName) {
            super((Frame) null, "Budget Management: " + eventName, true);
            this.eventId = eventId;

            setSize(900, 600);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout(10, 10));


            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(EventManagementSystem.WARNING_COLOR);
            headerPanel.setPreferredSize(new Dimension(900, 100));
            headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

            JLabel titleLabel = new JLabel("💰 Budget & Expenses");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(Color.BLACK);

            JPanel summaryPanel = new JPanel(new GridLayout(3, 1, 5, 5));
            summaryPanel.setOpaque(false);
            totalLabel = new JLabel("Total Expenses: $0.00");
            paidLabel = new JLabel("Paid: $0.00");
            unpaidLabel = new JLabel("Unpaid: $0.00");
            totalLabel.setForeground(Color.BLACK);
            paidLabel.setForeground(Color.BLACK);
            unpaidLabel.setForeground(Color.BLACK);
            summaryPanel.add(totalLabel);
            summaryPanel.add(paidLabel);
            summaryPanel.add(unpaidLabel);

            headerPanel.add(titleLabel, BorderLayout.WEST);
            headerPanel.add(summaryPanel, BorderLayout.EAST);


            String[] columns = {"ID", "Category", "Description", "Amount", "Status", "Date"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            expenseTable = new JTable(tableModel);
            expenseTable.setFont(EventManagementSystem.NORMAL_FONT);
            expenseTable.setRowHeight(30);
            expenseTable.getTableHeader().setFont(EventManagementSystem.NORMAL_FONT);

            JScrollPane scrollPane = new JScrollPane(expenseTable);
            scrollPane.setBorder(new EmptyBorder(20, 20, 20, 20));


            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

            JButton addBtn = EventManagementSystem.createStyledButton("➕ Add Expense", EventManagementSystem.SUCCESS_COLOR);
            JButton markPaidBtn = EventManagementSystem.createStyledButton("✓ Mark Paid", EventManagementSystem.PRIMARY_COLOR);
            JButton refreshBtn = EventManagementSystem.createStyledButton("🔄 Refresh", EventManagementSystem.SECONDARY_COLOR);
            JButton closeBtn = EventManagementSystem.createStyledButton("Close", EventManagementSystem.SECONDARY_COLOR);

            addBtn.addActionListener(e -> showAddExpenseDialog());
            markPaidBtn.addActionListener(e -> markAsPaid());
            refreshBtn.addActionListener(e -> loadExpenses());
            closeBtn.addActionListener(e -> dispose());

            buttonPanel.add(addBtn);
            buttonPanel.add(markPaidBtn);
            buttonPanel.add(refreshBtn);
            buttonPanel.add(closeBtn);

            add(headerPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            loadExpenses();
            setVisible(true);
        }

        private void loadExpenses() {
            tableModel.setRowCount(0);
            List<Expense> expenses = DatabaseManager.getEventExpenses(eventId);

            double total = 0, paid = 0, unpaid = 0;

            for (Expense exp : expenses) {
                tableModel.addRow(new Object[]{
                        exp.getId(),
                        exp.getCategory(),
                        exp.getDescription(),
                        "$" + String.format("%.2f", exp.getAmount()),
                        exp.isPaid() ? "✓ Paid" : "✗ Unpaid",
                        exp.getFormattedDate()
                });

                total += exp.getAmount();
                if (exp.isPaid()) {
                    paid += exp.getAmount();
                } else {
                    unpaid += exp.getAmount();
                }
            }

            totalLabel.setText("Total Expenses: $" + String.format("%.2f", total));
            paidLabel.setText("Paid: $" + String.format("%.2f", paid));
            unpaidLabel.setText("Unpaid: $" + String.format("%.2f", unpaid));
        }

        private void showAddExpenseDialog() {
            JDialog dialog = new JDialog(this, "Add Expense", true);
            dialog.setSize(450, 400);
            dialog.setLocationRelativeTo(this);

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(new EmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.gridx = 0;

            String[] categories = {"Venue", "Catering", "Decoration", "Entertainment", "Photography", "Transportation", "Marketing", "Miscellaneous"};
            JComboBox<String> categoryCombo = new JComboBox<>(categories);
            JTextField descField = new JTextField(20);
            JSpinner amountSpinner = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100000.0, 10.0));
            JCheckBox paidCheck = new JCheckBox("Paid");

            gbc.gridy = 0;
            panel.add(new JLabel("Category:"), gbc);
            gbc.gridy = 1;
            panel.add(categoryCombo, gbc);

            gbc.gridy = 2;
            panel.add(new JLabel("Description:"), gbc);
            gbc.gridy = 3;
            panel.add(descField, gbc);

            gbc.gridy = 4;
            panel.add(new JLabel("Amount:"), gbc);
            gbc.gridy = 5;
            panel.add(amountSpinner, gbc);

            gbc.gridy = 6;
            panel.add(paidCheck, gbc);

            gbc.gridy = 7;
            gbc.insets = new Insets(20, 10, 10, 10);
            JButton saveBtn = EventManagementSystem.createStyledButton("Add Expense", EventManagementSystem.SUCCESS_COLOR);
            saveBtn.addActionListener(e -> {
                String category = categoryCombo.getSelectedItem().toString();
                String description = descField.getText().trim();
                double amount = (Double) amountSpinner.getValue();
                boolean paid = paidCheck.isSelected();

                if (description.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Description is required!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (amount <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Amount must be greater than 0!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    DatabaseManager.addExpense(eventId, category, description, amount, paid);
                    JOptionPane.showMessageDialog(dialog, "Expense added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadExpenses();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            panel.add(saveBtn, gbc);

            dialog.add(panel);
            dialog.setVisible(true);
        }

        private void markAsPaid() {
            int selectedRow = expenseTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an expense!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }


            JOptionPane.showMessageDialog(this, "Payment marking feature - Add to DatabaseManager", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }



    static class TaskManagementDialog extends JDialog {
        private JTable taskTable;
        private DefaultTableModel tableModel;
        private int eventId;

        public TaskManagementDialog(int eventId, String eventName) {
            super((Frame) null, "Task Management: " + eventName, true);
            this.eventId = eventId;

            setSize(1000, 600);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout(10, 10));

            JPanel headerPanel = new JPanel();
            headerPanel.setBackground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.setPreferredSize(new Dimension(1000, 60));
            JLabel titleLabel = new JLabel("📋 Event Tasks & Schedule");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(Color.BLACK);
            headerPanel.add(titleLabel);

            String[] columns = {"ID", "Title", "Assigned To", "Due Date", "Priority", "Status"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            taskTable = new JTable(tableModel);
            taskTable.setFont(EventManagementSystem.NORMAL_FONT);
            taskTable.setRowHeight(30);
            taskTable.getTableHeader().setFont(EventManagementSystem.NORMAL_FONT);

            JScrollPane scrollPane = new JScrollPane(taskTable);
            scrollPane.setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

            JButton addBtn = EventManagementSystem.createStyledButton("➕ Add Task", EventManagementSystem.SUCCESS_COLOR);
            JButton completeBtn = EventManagementSystem.createStyledButton("✓ Mark Complete", EventManagementSystem.PRIMARY_COLOR);
            JButton refreshBtn = EventManagementSystem.createStyledButton("🔄 Refresh", EventManagementSystem.SECONDARY_COLOR);
            JButton closeBtn = EventManagementSystem.createStyledButton("Close", EventManagementSystem.SECONDARY_COLOR);

            addBtn.addActionListener(e -> showAddTaskDialog());
            completeBtn.addActionListener(e -> markComplete());
            refreshBtn.addActionListener(e -> loadTasks());
            closeBtn.addActionListener(e -> dispose());

            buttonPanel.add(addBtn);
            buttonPanel.add(completeBtn);
            buttonPanel.add(refreshBtn);
            buttonPanel.add(closeBtn);

            add(headerPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            loadTasks();
            setVisible(true);
        }

        private void loadTasks() {
            tableModel.setRowCount(0);
            List<Task> tasks = DatabaseManager.getEventTasks(eventId);

            for (Task task : tasks) {
                tableModel.addRow(new Object[]{
                        task.getId(),
                        task.getTitle(),
                        task.getAssignedTo(),
                        task.getFormattedDueDate(),
                        task.getPriority(),
                        task.getStatus()
                });
            }
        }

        private void showAddTaskDialog() {
            JDialog dialog = new JDialog(this, "Add Task", true);
            dialog.setSize(500, 500);
            dialog.setLocationRelativeTo(this);

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(new EmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.gridx = 0;

            JTextField titleField = new JTextField(20);
            JTextArea descArea = new JTextArea(3, 20);
            descArea.setLineWrap(true);
            JScrollPane descScroll = new JScrollPane(descArea);
            JTextField assignedField = new JTextField(20);

            JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
            JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd HH:mm");
            dateSpinner.setEditor(dateEditor);

            String[] priorities = {"Low", "Medium", "High", "Urgent"};
            JComboBox<String> priorityCombo = new JComboBox<>(priorities);
            priorityCombo.setSelectedItem("Medium");

            gbc.gridy = 0;
            panel.add(new JLabel("Task Title:*"), gbc);
            gbc.gridy = 1;
            panel.add(titleField, gbc);

            gbc.gridy = 2;
            panel.add(new JLabel("Description:"), gbc);
            gbc.gridy = 3;
            panel.add(descScroll, gbc);

            gbc.gridy = 4;
            panel.add(new JLabel("Assigned To:*"), gbc);
            gbc.gridy = 5;
            panel.add(assignedField, gbc);

            gbc.gridy = 6;
            panel.add(new JLabel("Due Date:"), gbc);
            gbc.gridy = 7;
            panel.add(dateSpinner, gbc);

            gbc.gridy = 8;
            panel.add(new JLabel("Priority:"), gbc);
            gbc.gridy = 9;
            panel.add(priorityCombo, gbc);

            gbc.gridy = 10;
            gbc.insets = new Insets(20, 10, 10, 10);
            JButton saveBtn = EventManagementSystem.createStyledButton("Add Task", EventManagementSystem.SUCCESS_COLOR);
            saveBtn.addActionListener(e -> {
                String title = titleField.getText().trim();
                String description = descArea.getText().trim();
                String assignedTo = assignedField.getText().trim();
                java.util.Date date = (java.util.Date) dateSpinner.getValue();
                LocalDateTime dueDate = LocalDateTime.ofInstant(date.toInstant(), java.time.ZoneId.systemDefault());
                String priority = priorityCombo.getSelectedItem().toString();

                if (title.isEmpty() || assignedTo.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Title and Assigned To are required!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    DatabaseManager.addTask(eventId, title, description, assignedTo, dueDate, priority);
                    JOptionPane.showMessageDialog(dialog, "Task added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadTasks();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            panel.add(saveBtn, gbc);

            dialog.add(panel);
            dialog.setVisible(true);
        }

        private void markComplete() {
            int selectedRow = taskTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a task!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int taskId = (Integer) tableModel.getValueAt(selectedRow, 0);

            try {
                DatabaseManager.updateTaskStatus(taskId, "Completed");
                JOptionPane.showMessageDialog(this, "Task marked as completed!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadTasks();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }



    static class ClientManagementPanel extends JPanel {
        private JTable clientTable;
        private DefaultTableModel tableModel;
        private User user;

        public ClientManagementPanel(User user) {
            this.user = user;
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            JLabel titleLabel = new JLabel("Client Management");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.add(titleLabel);

            String[] columns = {"ID", "Contact Person", "Company", "Email", "Phone", "Address"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            clientTable = new JTable(tableModel);
            clientTable.setFont(EventManagementSystem.NORMAL_FONT);
            clientTable.setRowHeight(30);
            clientTable.getTableHeader().setFont(EventManagementSystem.NORMAL_FONT);
            clientTable.getTableHeader().setBackground(EventManagementSystem.PRIMARY_COLOR);
            clientTable.getTableHeader().setForeground(Color.BLACK);

            JScrollPane scrollPane = new JScrollPane(clientTable);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            buttonPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);

            JButton addBtn = EventManagementSystem.createStyledButton("➕ Add Client", EventManagementSystem.SUCCESS_COLOR);
            JButton refreshBtn = EventManagementSystem.createStyledButton("🔄 Refresh", EventManagementSystem.SECONDARY_COLOR);

            addBtn.addActionListener(e -> showAddClientDialog());
            refreshBtn.addActionListener(e -> loadClients());

            buttonPanel.add(addBtn);
            buttonPanel.add(refreshBtn);

            add(headerPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            loadClients();
        }

        private void loadClients() {
            tableModel.setRowCount(0);
            List<Client> clients = DatabaseManager.getAllClients();
            for (Client client : clients) {
                tableModel.addRow(new Object[]{
                        client.getId(),
                        client.getContactPerson(),
                        client.getCompanyName() != null ? client.getCompanyName() : "N/A",
                        client.getEmail(),
                        client.getPhone(),
                        client.getAddress()
                });
            }
        }

        private void showAddClientDialog() {
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Client", true);
            dialog.setSize(500, 550);
            dialog.setLocationRelativeTo(this);

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(new EmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.gridx = 0;

            JTextField companyField = new JTextField(20);
            JTextField contactField = new JTextField(20);
            JTextField emailField = new JTextField(20);
            JTextField phoneField = new JTextField(20);
            JTextArea addressArea = new JTextArea(3, 20);
            addressArea.setLineWrap(true);
            JScrollPane addressScroll = new JScrollPane(addressArea);
            JTextArea preferencesArea = new JTextArea(3, 20);
            preferencesArea.setLineWrap(true);
            JScrollPane preferencesScroll = new JScrollPane(preferencesArea);

            gbc.gridy = 0;
            panel.add(new JLabel("Company Name:"), gbc);
            gbc.gridy = 1;
            panel.add(companyField, gbc);

            gbc.gridy = 2;
            panel.add(new JLabel("Contact Person:*"), gbc);
            gbc.gridy = 3;
            panel.add(contactField, gbc);

            gbc.gridy = 4;
            panel.add(new JLabel("Email:*"), gbc);
            gbc.gridy = 5;
            panel.add(emailField, gbc);

            gbc.gridy = 6;
            panel.add(new JLabel("Phone:"), gbc);
            gbc.gridy = 7;
            panel.add(phoneField, gbc);

            gbc.gridy = 8;
            panel.add(new JLabel("Address:"), gbc);
            gbc.gridy = 9;
            panel.add(addressScroll, gbc);

            gbc.gridy = 10;
            panel.add(new JLabel("Preferences:"), gbc);
            gbc.gridy = 11;
            panel.add(preferencesScroll, gbc);

            gbc.gridy = 12;
            gbc.insets = new Insets(20, 10, 10, 10);
            JButton saveBtn = EventManagementSystem.createStyledButton("Add Client", EventManagementSystem.SUCCESS_COLOR);
            saveBtn.addActionListener(e -> {
                String company = companyField.getText().trim();
                String contact = contactField.getText().trim();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();
                String address = addressArea.getText().trim();
                String preferences = preferencesArea.getText().trim();

                if (contact.isEmpty() || email.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Contact person and email are required!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    DatabaseManager.addClient(0, company, contact, email, phone, address, preferences);
                    JOptionPane.showMessageDialog(dialog, "Client added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadClients();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            panel.add(saveBtn, gbc);

            JScrollPane mainScroll = new JScrollPane(panel);
            mainScroll.getVerticalScrollBar().setUnitIncrement(16);
            dialog.add(mainScroll);
            dialog.setVisible(true);
        }
    }



    static class VendorManagementPanel extends JPanel {
        private JTable vendorTable;
        private DefaultTableModel tableModel;

        public VendorManagementPanel() {
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            JLabel titleLabel = new JLabel("Vendor Management");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.add(titleLabel);

            String[] columns = {"ID", "Name", "Type", "Contact Person", "Email", "Phone", "Rating"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            vendorTable = new JTable(tableModel);
            vendorTable.setFont(EventManagementSystem.NORMAL_FONT);
            vendorTable.setRowHeight(30);
            vendorTable.getTableHeader().setFont(EventManagementSystem.NORMAL_FONT);
            vendorTable.getTableHeader().setBackground(EventManagementSystem.PRIMARY_COLOR);
            vendorTable.getTableHeader().setForeground(Color.BLACK);

            JScrollPane scrollPane = new JScrollPane(vendorTable);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            buttonPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);

            JButton addBtn = EventManagementSystem.createStyledButton("➕ Add Vendor", EventManagementSystem.SUCCESS_COLOR);
            JButton refreshBtn = EventManagementSystem.createStyledButton("🔄 Refresh", EventManagementSystem.SECONDARY_COLOR);

            addBtn.addActionListener(e -> showAddVendorDialog());
            refreshBtn.addActionListener(e -> loadVendors());

            buttonPanel.add(addBtn);
            buttonPanel.add(refreshBtn);

            add(headerPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            loadVendors();
        }

        private void loadVendors() {
            tableModel.setRowCount(0);
            List<Vendor> vendors = DatabaseManager.getAllVendors();
            for (Vendor vendor : vendors) {
                tableModel.addRow(new Object[]{
                        vendor.getId(),
                        vendor.getName(),
                        vendor.getType(),
                        vendor.getContactPerson(),
                        vendor.getEmail(),
                        vendor.getPhone(),
                        String.format("⭐ %.1f", vendor.getRating())
                });
            }
        }

        private void showAddVendorDialog() {
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Vendor", true);
            dialog.setSize(500, 500);
            dialog.setLocationRelativeTo(this);

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(new EmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.gridx = 0;

            JTextField nameField = new JTextField(20);
            String[] types = {"Catering", "Decorator", "Photography", "Entertainment", "Transportation", "Security", "Other"};
            JComboBox<String> typeCombo = new JComboBox<>(types);
            JTextField contactField = new JTextField(20);
            JTextField emailField = new JTextField(20);
            JTextField phoneField = new JTextField(20);
            JTextArea servicesArea = new JTextArea(3, 20);
            servicesArea.setLineWrap(true);
            JScrollPane servicesScroll = new JScrollPane(servicesArea);

            gbc.gridy = 0;
            panel.add(new JLabel("Vendor Name:*"), gbc);
            gbc.gridy = 1;
            panel.add(nameField, gbc);

            gbc.gridy = 2;
            panel.add(new JLabel("Type:*"), gbc);
            gbc.gridy = 3;
            panel.add(typeCombo, gbc);

            gbc.gridy = 4;
            panel.add(new JLabel("Contact Person:"), gbc);
            gbc.gridy = 5;
            panel.add(contactField, gbc);

            gbc.gridy = 6;
            panel.add(new JLabel("Email:"), gbc);
            gbc.gridy = 7;
            panel.add(emailField, gbc);

            gbc.gridy = 8;
            panel.add(new JLabel("Phone:"), gbc);
            gbc.gridy = 9;
            panel.add(phoneField, gbc);

            gbc.gridy = 10;
            panel.add(new JLabel("Services:"), gbc);
            gbc.gridy = 11;
            panel.add(servicesScroll, gbc);

            gbc.gridy = 12;
            gbc.insets = new Insets(20, 10, 10, 10);
            JButton saveBtn = EventManagementSystem.createStyledButton("Add Vendor", EventManagementSystem.SUCCESS_COLOR);
            saveBtn.addActionListener(e -> {
                String name = nameField.getText().trim();
                String type = typeCombo.getSelectedItem().toString();
                String contact = contactField.getText().trim();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();
                String services = servicesArea.getText().trim();

                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Vendor name is required!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    DatabaseManager.addVendor(name, type, contact, email, phone, services);
                    JOptionPane.showMessageDialog(dialog, "Vendor added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadVendors();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            panel.add(saveBtn, gbc);

            dialog.add(panel);
            dialog.setVisible(true);
        }
    }



    static class VenueManagementPanel extends JPanel {
        private JTable venueTable;
        private DefaultTableModel tableModel;

        public VenueManagementPanel() {
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            JLabel titleLabel = new JLabel("Venue Management");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.add(titleLabel);

            String[] columns = {"ID", "Venue Name", "Location", "Capacity", "Price/Day"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            venueTable = new JTable(tableModel);
            venueTable.setFont(EventManagementSystem.NORMAL_FONT);
            venueTable.setRowHeight(30);
            venueTable.getTableHeader().setFont(EventManagementSystem.NORMAL_FONT);
            venueTable.getTableHeader().setBackground(EventManagementSystem.PRIMARY_COLOR);
            venueTable.getTableHeader().setForeground(Color.BLACK);

            JScrollPane scrollPane = new JScrollPane(venueTable);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            buttonPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);

            JButton addBtn = EventManagementSystem.createStyledButton("➕ Add Venue", EventManagementSystem.SUCCESS_COLOR);
            JButton refreshBtn = EventManagementSystem.createStyledButton("🔄 Refresh", EventManagementSystem.SECONDARY_COLOR);

            addBtn.addActionListener(e -> showAddVenueDialog());
            refreshBtn.addActionListener(e -> loadVenues());

            buttonPanel.add(addBtn);
            buttonPanel.add(refreshBtn);

            add(headerPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            loadVenues();
        }

        private void loadVenues() {
            tableModel.setRowCount(0);
            List<Venue> venues = DatabaseManager.getAllVenues();
            for (Venue venue : venues) {
                tableModel.addRow(new Object[]{
                        venue.getId(),
                        venue.getName(),
                        venue.getLocation(),
                        venue.getCapacity(),
                        "$" + String.format("%.2f", venue.getPricePerDay())
                });
            }
        }

        private void showAddVenueDialog() {
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Venue", true);
            dialog.setSize(450, 400);
            dialog.setLocationRelativeTo(this);

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(new EmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.gridx = 0;

            JTextField nameField = new JTextField(20);
            JTextField locationField = new JTextField(20);
            JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(50, 1, 10000, 10));
            JSpinner priceSpinner = new JSpinner(new SpinnerNumberModel(500.0, 0.0, 100000.0, 50.0));

            gbc.gridy = 0;
            panel.add(new JLabel("Venue Name:*"), gbc);
            gbc.gridy = 1;
            panel.add(nameField, gbc);

            gbc.gridy = 2;
            panel.add(new JLabel("Location:*"), gbc);
            gbc.gridy = 3;
            panel.add(locationField, gbc);

            gbc.gridy = 4;
            panel.add(new JLabel("Capacity:*"), gbc);
            gbc.gridy = 5;
            panel.add(capacitySpinner, gbc);

            gbc.gridy = 6;
            panel.add(new JLabel("Price per Day:"), gbc);
            gbc.gridy = 7;
            panel.add(priceSpinner, gbc);

            gbc.gridy = 8;
            gbc.insets = new Insets(20, 10, 10, 10);
            JButton saveBtn = EventManagementSystem.createStyledButton("Add Venue", EventManagementSystem.SUCCESS_COLOR);
            saveBtn.addActionListener(e -> {
                String name = nameField.getText().trim();
                String location = locationField.getText().trim();
                int capacity = (Integer) capacitySpinner.getValue();
                double price = (Double) priceSpinner.getValue();

                if (name.isEmpty() || location.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Name and location are required!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    DatabaseManager.addVenue(name, location, capacity, price);
                    JOptionPane.showMessageDialog(dialog, "Venue added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadVenues();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            panel.add(saveBtn, gbc);

            dialog.add(panel);
            dialog.setVisible(true);
        }
    }



    static class ParticipantManagementPanel extends JPanel {
        private JTable participantTable;
        private DefaultTableModel tableModel;

        public ParticipantManagementPanel() {
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            JLabel titleLabel = new JLabel("Participant Management");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.add(titleLabel);

            String[] columns = {"ID", "Name", "Email", "Phone"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            participantTable = new JTable(tableModel);
            participantTable.setFont(EventManagementSystem.NORMAL_FONT);
            participantTable.setRowHeight(30);
            participantTable.getTableHeader().setFont(EventManagementSystem.NORMAL_FONT);
            participantTable.getTableHeader().setBackground(EventManagementSystem.PRIMARY_COLOR);
            participantTable.getTableHeader().setForeground(Color.BLACK);

            JScrollPane scrollPane = new JScrollPane(participantTable);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            buttonPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);

            JButton refreshBtn = EventManagementSystem.createStyledButton("🔄 Refresh", EventManagementSystem.SECONDARY_COLOR);
            refreshBtn.addActionListener(e -> loadParticipants());

            buttonPanel.add(refreshBtn);

            add(headerPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            loadParticipants();
        }

        private void loadParticipants() {
            tableModel.setRowCount(0);
            List<Participant> participants = DatabaseManager.getAllParticipants();
            for (Participant p : participants) {
                tableModel.addRow(new Object[]{
                        p.getId(),
                        p.getName(),
                        p.getEmail(),
                        p.getPhone()
                });
            }
        }
    }



    static class ComplaintManagementPanel extends JPanel {
        private JTable complaintTable;
        private DefaultTableModel tableModel;

        public ComplaintManagementPanel() {
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            JLabel titleLabel = new JLabel("Complaint Management");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.add(titleLabel);

            String[] columns = {"ID", "Event", "Participant", "Email", "Message", "Date", "Status"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            complaintTable = new JTable(tableModel);
            complaintTable.setFont(EventManagementSystem.NORMAL_FONT);
            complaintTable.setRowHeight(30);
            complaintTable.getTableHeader().setFont(EventManagementSystem.NORMAL_FONT);
            complaintTable.getTableHeader().setBackground(EventManagementSystem.PRIMARY_COLOR);
            complaintTable.getTableHeader().setForeground(Color.BLACK);

            JScrollPane scrollPane = new JScrollPane(complaintTable);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            buttonPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);

            JButton resolveBtn = EventManagementSystem.createStyledButton("✓ Mark Resolved", EventManagementSystem.SUCCESS_COLOR);
            JButton pendingBtn = EventManagementSystem.createStyledButton("⏳ Mark Pending", EventManagementSystem.WARNING_COLOR);
            JButton refreshBtn = EventManagementSystem.createStyledButton("🔄 Refresh", EventManagementSystem.SECONDARY_COLOR);

            resolveBtn.addActionListener(e -> updateComplaintStatus("Resolved"));
            pendingBtn.addActionListener(e -> updateComplaintStatus("Pending"));
            refreshBtn.addActionListener(e -> loadComplaints());

            buttonPanel.add(resolveBtn);
            buttonPanel.add(pendingBtn);
            buttonPanel.add(refreshBtn);

            add(headerPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            loadComplaints();
        }

        private void loadComplaints() {
            tableModel.setRowCount(0);
            List<Complaint> complaints = DatabaseManager.getAllComplaints();
            for (Complaint c : complaints) {
                tableModel.addRow(new Object[]{
                        c.getId(),
                        c.getEventName(),
                        c.getParticipantName(),
                        c.getEmail(),
                        c.getMessage().length() > 50 ? c.getMessage().substring(0, 47) + "..." : c.getMessage(),
                        c.getFormattedDate(),
                        c.getStatus()
                });
            }
        }

        private void updateComplaintStatus(String status) {
            int selectedRow = complaintTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a complaint!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int complaintId = (Integer) tableModel.getValueAt(selectedRow, 0);

            try {
                DatabaseManager.updateComplaintStatus(complaintId, status);
                JOptionPane.showMessageDialog(this, "Status updated to: " + status, "Success", JOptionPane.INFORMATION_MESSAGE);
                loadComplaints();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    static class ReportsPanel extends JPanel {

        public ReportsPanel() {
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            JLabel titleLabel = new JLabel("Reports & Analytics");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.add(titleLabel);


            JPanel contentPanel = new JPanel();
            contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
            contentPanel.setBackground(Color.WHITE);
            contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));


            JPanel summaryPanel = new JPanel(new GridLayout(2, 3, 15, 15));
            summaryPanel.setBackground(Color.WHITE);
            summaryPanel.setMaximumSize(new Dimension(1100, 250));

            List<Event> events = DatabaseManager.getAllEvents();
            List<Client> clients = DatabaseManager.getAllClients();
            List<Vendor> vendors = DatabaseManager.getAllVendors();
            List<Participant> participants = DatabaseManager.getAllParticipants();
            List<Complaint> complaints = DatabaseManager.getAllComplaints();


            int pendingEvents = 0, confirmedEvents = 0, completedEvents = 0;
            double totalBudget = 0;
            int totalRegistrations = 0;

            for (Event event : events) {
                totalBudget += event.getBudget();
                totalRegistrations += event.getRegisteredCount();
                switch (event.getStatus()) {
                    case "Pending": pendingEvents++; break;
                    case "Confirmed": confirmedEvents++; break;
                    case "Completed": completedEvents++; break;
                }
            }

            int pendingComplaints = 0;
            for (Complaint c : complaints) {
                if ("Pending".equals(c.getStatus())) pendingComplaints++;
            }

            summaryPanel.add(createSummaryCard("Total Events", String.valueOf(events.size()), EventManagementSystem.PRIMARY_COLOR));
            summaryPanel.add(createSummaryCard("Total Clients", String.valueOf(clients.size()), EventManagementSystem.WARNING_COLOR));
            summaryPanel.add(createSummaryCard("Total Vendors", String.valueOf(vendors.size()), EventManagementSystem.SUCCESS_COLOR));
            summaryPanel.add(createSummaryCard("Participants", String.valueOf(participants.size()), EventManagementSystem.SECONDARY_COLOR));
            summaryPanel.add(createSummaryCard("Total Budget", "$" + String.format("%.2f", totalBudget), EventManagementSystem.PRIMARY_COLOR));
            summaryPanel.add(createSummaryCard("Pending Complaints", String.valueOf(pendingComplaints), EventManagementSystem.DANGER_COLOR));

            contentPanel.add(summaryPanel);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));


            JPanel statusPanel = createReportSection("Event Status Breakdown");
            JTextArea statusText = new JTextArea(6, 40);
            statusText.setEditable(false);
            statusText.setFont(EventManagementSystem.NORMAL_FONT);
            statusText.setText(
                    "Pending Events: " + pendingEvents + "\n" +
                            "Confirmed Events: " + confirmedEvents + "\n" +
                            "Completed Events: " + completedEvents + "\n" +
                            "Cancelled Events: " + (events.size() - pendingEvents - confirmedEvents - completedEvents) + "\n" +
                            "\nTotal Registrations: " + totalRegistrations + "\n" +
                            "Average per Event: " + (events.size() > 0 ? String.format("%.1f", (double)totalRegistrations / events.size()) : "0")
            );
            statusPanel.add(new JScrollPane(statusText));
            contentPanel.add(statusPanel);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));


            JPanel typesPanel = createReportSection("Event Types Distribution");
            java.util.Map<String, Integer> typeCount = new java.util.HashMap<>();
            for (Event event : events) {
                typeCount.put(event.getType(), typeCount.getOrDefault(event.getType(), 0) + 1);
            }

            JTextArea typesText = new JTextArea(5, 40);
            typesText.setEditable(false);
            typesText.setFont(EventManagementSystem.NORMAL_FONT);
            StringBuilder typesStr = new StringBuilder();
            for (java.util.Map.Entry<String, Integer> entry : typeCount.entrySet()) {
                typesStr.append(entry.getKey()).append(": ").append(entry.getValue()).append(" events\n");
            }
            typesText.setText(typesStr.toString());
            typesPanel.add(new JScrollPane(typesText));
            contentPanel.add(typesPanel);

            JScrollPane mainScroll = new JScrollPane(contentPanel);
            mainScroll.getVerticalScrollBar().setUnitIncrement(16);
            mainScroll.setBorder(null);

            add(headerPanel, BorderLayout.NORTH);
            add(mainScroll, BorderLayout.CENTER);
        }

        private JPanel createSummaryCard(String title, String value, Color color) {
            JPanel card = new JPanel();
            card.setLayout(new BorderLayout());
            card.setBackground(color);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color.darker(), 2),
                    new EmptyBorder(15, 15, 15, 15)
            ));

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            titleLabel.setForeground(Color.WHITE);

            JLabel valueLabel = new JLabel(value);
            valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
            valueLabel.setForeground(Color.WHITE);

            card.add(titleLabel, BorderLayout.NORTH);
            card.add(valueLabel, BorderLayout.CENTER);

            return card;
        }

        private JPanel createReportSection(String title) {
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setBackground(Color.WHITE);
            panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200)),
                    new EmptyBorder(15, 15, 15, 15)
            ));
            panel.setMaximumSize(new Dimension(1100, 200));

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(titleLabel);
            panel.add(Box.createRigidArea(new Dimension(0, 10)));

            return panel;
        }
    }



    static class EventBrowsePanel extends JPanel {
        private JTable eventTable;
        private DefaultTableModel tableModel;

        public EventBrowsePanel() {
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            JLabel titleLabel = new JLabel("Browse Available Events");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.add(titleLabel);

            String[] columns = {"ID", "Event Name", "Type", "Venue", "Date & Time", "Reg/Cap", "Available", "Status"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            eventTable = new JTable(tableModel);
            eventTable.setFont(EventManagementSystem.NORMAL_FONT);
            eventTable.setRowHeight(30);
            eventTable.getTableHeader().setFont(EventManagementSystem.NORMAL_FONT);
            eventTable.getTableHeader().setBackground(EventManagementSystem.SUCCESS_COLOR);
            eventTable.getTableHeader().setForeground(Color.BLACK);

            JScrollPane scrollPane = new JScrollPane(eventTable);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            buttonPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);

            JButton registerBtn = EventManagementSystem.createStyledButton("📝 Register for Event", EventManagementSystem.SUCCESS_COLOR);
            JButton detailsBtn = EventManagementSystem.createStyledButton("ℹ️ View Details", EventManagementSystem.PRIMARY_COLOR);
            JButton refreshBtn = EventManagementSystem.createStyledButton("🔄 Refresh", EventManagementSystem.SECONDARY_COLOR);

            registerBtn.addActionListener(e -> registerForEvent());
            detailsBtn.addActionListener(e -> showEventDetails());
            refreshBtn.addActionListener(e -> loadEvents());

            buttonPanel.add(registerBtn);
            buttonPanel.add(detailsBtn);
            buttonPanel.add(refreshBtn);

            add(headerPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            loadEvents();
        }

        private void loadEvents() {
            tableModel.setRowCount(0);
            List<Event> events = DatabaseManager.getAllEvents();
            for (Event event : events) {

                if ("Confirmed".equals(event.getStatus()) || "Pending".equals(event.getStatus())) {
                    String status = event.isFull() ? "FULL" : "Open";
                    tableModel.addRow(new Object[]{
                            event.getId(),
                            event.getName(),
                            event.getType(),
                            event.getVenueName(),
                            event.getFormattedDateTime(),
                            event.getRegisteredCount() + "/" + event.getCapacity(),
                            event.getAvailableSlots(),
                            status
                    });
                }
            }
        }

        private void registerForEvent() {
            int selectedRow = eventTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an event first!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int eventId = (Integer) tableModel.getValueAt(selectedRow, 0);
            String eventName = (String) tableModel.getValueAt(selectedRow, 1);
            String status = (String) tableModel.getValueAt(selectedRow, 7);

            if ("FULL".equals(status)) {
                JOptionPane.showMessageDialog(this, "This event is full!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            showRegistrationDialog(eventId, eventName);
        }

        private void showRegistrationDialog(int eventId, String eventName) {
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Register: " + eventName, true);
            dialog.setSize(500, 450);
            dialog.setLocationRelativeTo(this);

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(new EmptyBorder(20, 20, 20, 20));
            panel.setBackground(Color.WHITE);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.gridx = 0;

            JLabel infoLabel = new JLabel("<html><b>Event: " + eventName + "</b></html>");
            infoLabel.setFont(EventManagementSystem.HEADER_FONT);
            infoLabel.setForeground(EventManagementSystem.PRIMARY_COLOR);
            gbc.gridy = 0;
            panel.add(infoLabel, gbc);

            gbc.gridy = 1;
            gbc.insets = new Insets(20, 10, 5, 10);
            panel.add(new JLabel("Full Name:*"), gbc);

            gbc.gridy = 2;
            gbc.insets = new Insets(5, 10, 10, 10);
            JTextField nameField = new JTextField(20);
            nameField.setFont(EventManagementSystem.NORMAL_FONT);
            nameField.setPreferredSize(new Dimension(300, 35));
            panel.add(nameField, gbc);

            gbc.gridy = 3;
            gbc.insets = new Insets(10, 10, 5, 10);
            panel.add(new JLabel("Email:*"), gbc);

            gbc.gridy = 4;
            gbc.insets = new Insets(5, 10, 10, 10);
            JTextField emailField = new JTextField(20);
            emailField.setFont(EventManagementSystem.NORMAL_FONT);
            emailField.setPreferredSize(new Dimension(300, 35));
            panel.add(emailField, gbc);

            gbc.gridy = 5;
            gbc.insets = new Insets(10, 10, 5, 10);
            panel.add(new JLabel("Phone:"), gbc);

            gbc.gridy = 6;
            gbc.insets = new Insets(5, 10, 10, 10);
            JTextField phoneField = new JTextField(20);
            phoneField.setFont(EventManagementSystem.NORMAL_FONT);
            phoneField.setPreferredSize(new Dimension(300, 35));
            panel.add(phoneField, gbc);

            gbc.gridy = 7;
            gbc.insets = new Insets(20, 10, 10, 10);
            JButton submitBtn = EventManagementSystem.createStyledButton("Complete Registration", EventManagementSystem.SUCCESS_COLOR);
            submitBtn.setPreferredSize(new Dimension(300, 45));
            submitBtn.addActionListener(e -> {
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();

                if (name.isEmpty() || email.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Name and Email are required!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!email.contains("@")) {
                    JOptionPane.showMessageDialog(dialog, "Please enter a valid email!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    int participantId = DatabaseManager.addParticipant(name, email, phone);

                    if (participantId > 0) {
                        boolean success = DatabaseManager.registerForEvent(eventId, participantId);
                        if (success) {
                            JOptionPane.showMessageDialog(dialog,
                                    "Registration successful!\n\nYou're registered for: " + eventName,
                                    "Success",
                                    JOptionPane.INFORMATION_MESSAGE);
                            dialog.dispose();
                            loadEvents();
                        } else {
                            JOptionPane.showMessageDialog(dialog, "Registration failed!", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } catch (SQLException ex) {
                    if (ex.getMessage().contains("UNIQUE")) {
                        JOptionPane.showMessageDialog(dialog,
                                "You are already registered for this event!",
                                "Already Registered",
                                JOptionPane.WARNING_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            panel.add(submitBtn, gbc);

            dialog.add(panel);
            dialog.setVisible(true);
        }

        private void showEventDetails() {
            int selectedRow = eventTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an event first!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int eventId = (Integer) tableModel.getValueAt(selectedRow, 0);
            List<Event> events = DatabaseManager.getAllEvents();
            Event selectedEvent = null;

            for (Event event : events) {
                if (event.getId() == eventId) {
                    selectedEvent = event;
                    break;
                }
            }

            if (selectedEvent != null) {
                String details = "Event Name: " + selectedEvent.getName() + "\n" +
                        "Type: " + selectedEvent.getType() + "\n" +
                        "Description: " + (selectedEvent.getDescription() != null ? selectedEvent.getDescription() : "N/A") + "\n" +
                        "Venue: " + selectedEvent.getVenueName() + "\n" +
                        "Date & Time: " + selectedEvent.getFormattedDateTime() + "\n" +
                        "Capacity: " + selectedEvent.getCapacity() + "\n" +
                        "Registered: " + selectedEvent.getRegisteredCount() + "\n" +
                        "Available Slots: " + selectedEvent.getAvailableSlots() + "\n" +
                        "Status: " + selectedEvent.getStatus();

                JOptionPane.showMessageDialog(this, details, "Event Details", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }


    static class MyRegistrationsPanel extends JPanel {
        private JTable regTable;
        private DefaultTableModel tableModel;
        private JTextField searchField;
        private User user;

        public MyRegistrationsPanel(User user) {
            this.user = user;
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel topPanel = new JPanel(new BorderLayout());
            topPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);

            JLabel titleLabel = new JLabel("My Event Registrations");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);

            JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            searchPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            searchPanel.add(new JLabel("Search by Email:"));
            searchField = new JTextField(20);
            searchField.setText(user.getEmail());
            searchPanel.add(searchField);
            JButton searchBtn = EventManagementSystem.createStyledButton("🔍 Search", EventManagementSystem.PRIMARY_COLOR);
            searchBtn.addActionListener(e -> searchRegistrations());
            searchPanel.add(searchBtn);

            topPanel.add(titleLabel, BorderLayout.WEST);
            topPanel.add(searchPanel, BorderLayout.EAST);

            String[] columns = {"ID", "Event Name", "Event Type", "Date & Time", "Registration Date", "Attended"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            regTable = new JTable(tableModel);
            regTable.setFont(EventManagementSystem.NORMAL_FONT);
            regTable.setRowHeight(30);
            regTable.getTableHeader().setFont(EventManagementSystem.NORMAL_FONT);
            regTable.getTableHeader().setBackground(EventManagementSystem.SUCCESS_COLOR);
            regTable.getTableHeader().setForeground(Color.BLACK);

            JScrollPane scrollPane = new JScrollPane(regTable);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            buttonPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);

            JButton refreshBtn = EventManagementSystem.createStyledButton("🔄 Refresh", EventManagementSystem.SECONDARY_COLOR);
            refreshBtn.addActionListener(e -> {
                searchField.setText(user.getEmail());
                searchRegistrations();
            });

            buttonPanel.add(refreshBtn);

            add(topPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);


            if (user.getEmail() != null && !user.getEmail().isEmpty()) {
                searchRegistrations();
            }
        }

        private void searchRegistrations() {
            String email = searchField.getText().trim();

            if (email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter an email to search!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            tableModel.setRowCount(0);

            try (Connection conn = DatabaseManager.getConnection()) {
                String sql = "SELECT r.id, e.name as event_name, e.type, e.date_time, " +
                        "r.registration_date, r.attended " +
                        "FROM registrations r " +
                        "JOIN events e ON r.event_id = e.id " +
                        "JOIN participants p ON r.participant_id = p.id " +
                        "WHERE p.email = ? " +
                        "ORDER BY e.date_time DESC";

                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, email);
                ResultSet rs = pstmt.executeQuery();

                int count = 0;
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                while (rs.next()) {
                    count++;
                    tableModel.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("event_name"),
                            rs.getString("type"),
                            LocalDateTime.parse(rs.getString("date_time")).format(formatter),
                            LocalDateTime.parse(rs.getString("registration_date")).format(formatter),
                            rs.getInt("attended") == 1 ? "✓ Yes" : "✗ No"
                    });
                }

                if (count == 0) {
                    JOptionPane.showMessageDialog(this,
                            "No registrations found for: " + email,
                            "No Results",
                            JOptionPane.INFORMATION_MESSAGE);
                }

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Error searching: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }


    static class ParticipantFeedbackPanel extends JPanel {
        private User user;

        public ParticipantFeedbackPanel(User user) {
            this.user = user;
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            JLabel titleLabel = new JLabel("Give Feedback");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.add(titleLabel);

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(Color.WHITE);
            formPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.gridx = 0;

            JLabel infoLabel = new JLabel("<html><b>Share Your Event Experience</b></html>");
            infoLabel.setFont(EventManagementSystem.HEADER_FONT);
            infoLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            gbc.gridy = 0;
            formPanel.add(infoLabel, gbc);

            List<Event> events = DatabaseManager.getAllEvents();
            JComboBox<Event> eventCombo = new JComboBox<>(events.toArray(new Event[0]));
            eventCombo.setFont(EventManagementSystem.NORMAL_FONT);
            eventCombo.setPreferredSize(new Dimension(400, 35));

            JTextField emailField = new JTextField(30);
            emailField.setText(user.getEmail()); // Pre-fill with user's email
            emailField.setFont(EventManagementSystem.NORMAL_FONT);
            emailField.setPreferredSize(new Dimension(400, 35));

            JPanel ratingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            ratingPanel.setBackground(Color.WHITE);
            ButtonGroup ratingGroup = new ButtonGroup();
            JRadioButton[] ratingButtons = new JRadioButton[5];
            for (int i = 0; i < 5; i++) {
                String stars = "★".repeat(i + 1) + "☆".repeat(4 - i);
                ratingButtons[i] = new JRadioButton(stars + " (" + (i + 1) + ")");
                ratingButtons[i].setBackground(Color.WHITE);
                ratingButtons[i].setFont(EventManagementSystem.NORMAL_FONT);
                ratingGroup.add(ratingButtons[i]);
                ratingPanel.add(ratingButtons[i]);
            }
            ratingButtons[4].setSelected(true);

            JTextArea commentsArea = new JTextArea(6, 30);
            commentsArea.setFont(EventManagementSystem.NORMAL_FONT);
            commentsArea.setLineWrap(true);
            commentsArea.setWrapStyleWord(true);
            JScrollPane commentsScroll = new JScrollPane(commentsArea);
            commentsScroll.setPreferredSize(new Dimension(400, 150));

            gbc.gridy = 1;
            formPanel.add(new JLabel("Select Event:*"), gbc);
            gbc.gridy = 2;
            formPanel.add(eventCombo, gbc);

            gbc.gridy = 3;
            formPanel.add(new JLabel("Your Email:*"), gbc);
            gbc.gridy = 4;
            formPanel.add(emailField, gbc);

            gbc.gridy = 5;
            formPanel.add(new JLabel("Rating:*"), gbc);
            gbc.gridy = 6;
            formPanel.add(ratingPanel, gbc);

            gbc.gridy = 7;
            formPanel.add(new JLabel("Comments:"), gbc);
            gbc.gridy = 8;
            formPanel.add(commentsScroll, gbc);

            gbc.gridy = 9;
            gbc.insets = new Insets(20, 10, 10, 10);
            JButton submitBtn = EventManagementSystem.createStyledButton("Submit Feedback", EventManagementSystem.SUCCESS_COLOR);
            submitBtn.setPreferredSize(new Dimension(400, 45));
            submitBtn.addActionListener(e -> {
                Event selectedEvent = (Event) eventCombo.getSelectedItem();
                String email = emailField.getText().trim();
                String comments = commentsArea.getText().trim();

                int rating = 5;
                for (int i = 0; i < 5; i++) {
                    if (ratingButtons[i].isSelected()) {
                        rating = i + 1;
                        break;
                    }
                }

                if (selectedEvent == null || email.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Event and email are required!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    DatabaseManager.addFeedback(selectedEvent.getId(), email, rating, comments);
                    JOptionPane.showMessageDialog(this,
                            "Thank you for your feedback!\n\nYour " + rating + "-star rating has been submitted.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    commentsArea.setText("");
                    ratingButtons[4].setSelected(true);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            formPanel.add(submitBtn, gbc);

            add(headerPanel, BorderLayout.NORTH);
            add(formPanel, BorderLayout.CENTER);
        }
    }



    static class ParticipantComplaintPanel extends JPanel {
        private User user;

        public ParticipantComplaintPanel(User user) {
            this.user = user;
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            JLabel titleLabel = new JLabel("Submit a Complaint");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.add(titleLabel);

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(Color.WHITE);
            formPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.gridx = 0;

            JLabel infoLabel = new JLabel("<html><b>We're sorry you had a bad experience</b><br>Please let us know what happened</html>");
            infoLabel.setFont(EventManagementSystem.HEADER_FONT);
            infoLabel.setForeground(EventManagementSystem.DANGER_COLOR);
            gbc.gridy = 0;
            formPanel.add(infoLabel, gbc);

            List<Event> events = DatabaseManager.getAllEvents();
            JComboBox<Event> eventCombo = new JComboBox<>(events.toArray(new Event[0]));
            eventCombo.setFont(EventManagementSystem.NORMAL_FONT);
            eventCombo.setPreferredSize(new Dimension(400, 35));

            JTextField nameField = new JTextField(30);
            nameField.setText(user.getFullName());
            nameField.setFont(EventManagementSystem.NORMAL_FONT);
            nameField.setPreferredSize(new Dimension(400, 35));

            JTextField emailField = new JTextField(30);
            emailField.setText(user.getEmail());
            emailField.setFont(EventManagementSystem.NORMAL_FONT);
            emailField.setPreferredSize(new Dimension(400, 35));

            JTextArea messageArea = new JTextArea(8, 30);
            messageArea.setFont(EventManagementSystem.NORMAL_FONT);
            messageArea.setLineWrap(true);
            messageArea.setWrapStyleWord(true);
            JScrollPane messageScroll = new JScrollPane(messageArea);
            messageScroll.setPreferredSize(new Dimension(400, 180));

            gbc.gridy = 1;
            formPanel.add(new JLabel("Select Event:*"), gbc);
            gbc.gridy = 2;
            formPanel.add(eventCombo, gbc);

            gbc.gridy = 3;
            formPanel.add(new JLabel("Your Name:*"), gbc);
            gbc.gridy = 4;
            formPanel.add(nameField, gbc);

            gbc.gridy = 5;
            formPanel.add(new JLabel("Your Email:*"), gbc);
            gbc.gridy = 6;
            formPanel.add(emailField, gbc);

            gbc.gridy = 7;
            formPanel.add(new JLabel("Complaint Message:*"), gbc);
            gbc.gridy = 8;
            formPanel.add(messageScroll, gbc);

            gbc.gridy = 9;
            gbc.insets = new Insets(20, 10, 10, 10);
            JButton submitBtn = EventManagementSystem.createStyledButton("Submit Complaint", EventManagementSystem.DANGER_COLOR);
            submitBtn.setPreferredSize(new Dimension(400, 45));
            submitBtn.addActionListener(e -> {
                Event selectedEvent = (Event) eventCombo.getSelectedItem();
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String message = messageArea.getText().trim();

                if (selectedEvent == null || name.isEmpty() || email.isEmpty() || message.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    DatabaseManager.addComplaint(selectedEvent.getId(), name, email, message);
                    JOptionPane.showMessageDialog(this,
                            "Complaint submitted successfully!\n\nWe will review it and get back to you soon.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    messageArea.setText("");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            formPanel.add(submitBtn, gbc);

            add(headerPanel, BorderLayout.NORTH);
            add(formPanel, BorderLayout.CENTER);
        }
    }


    static class EventRequestPanel extends JPanel {
        private User user;

        public EventRequestPanel(User user) {
            this.user = user;
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            JLabel titleLabel = new JLabel("Request New Event");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.add(titleLabel);

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(Color.WHITE);
            formPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.gridx = 0;

            JTextField nameField = new JTextField(30);
            JTextArea descArea = new JTextArea(3, 30);
            descArea.setLineWrap(true);
            JScrollPane descScroll = new JScrollPane(descArea);
            descScroll.setPreferredSize(new Dimension(400, 100));

            String[] eventTypes = {"Wedding", "Conference", "Seminar", "Party", "Concert", "Workshop", "Corporate Event", "Birthday", "Other"};
            JComboBox<String> typeCombo = new JComboBox<>(eventTypes);
            typeCombo.setPreferredSize(new Dimension(400, 35));

            List<Venue> venues = DatabaseManager.getAllVenues();
            JComboBox<Venue> venueCombo = new JComboBox<>(venues.toArray(new Venue[0]));
            venueCombo.setPreferredSize(new Dimension(400, 35));

            JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
            JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd HH:mm");
            dateSpinner.setEditor(dateEditor);
            dateSpinner.setPreferredSize(new Dimension(400, 35));

            JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(50, 1, 1000, 10));
            capacitySpinner.setPreferredSize(new Dimension(400, 35));

            JSpinner budgetSpinner = new JSpinner(new SpinnerNumberModel(5000.0, 0.0, 1000000.0, 500.0));
            budgetSpinner.setPreferredSize(new Dimension(400, 35));

            gbc.gridy = 0;
            formPanel.add(new JLabel("Event Name:*"), gbc);
            gbc.gridy = 1;
            formPanel.add(nameField, gbc);

            gbc.gridy = 2;
            formPanel.add(new JLabel("Description:"), gbc);
            gbc.gridy = 3;
            formPanel.add(descScroll, gbc);

            gbc.gridy = 4;
            formPanel.add(new JLabel("Event Type:*"), gbc);
            gbc.gridy = 5;
            formPanel.add(typeCombo, gbc);

            gbc.gridy = 6;
            formPanel.add(new JLabel("Preferred Venue:*"), gbc);
            gbc.gridy = 7;
            formPanel.add(venueCombo, gbc);

            gbc.gridy = 8;
            formPanel.add(new JLabel("Preferred Date & Time:*"), gbc);
            gbc.gridy = 9;
            formPanel.add(dateSpinner, gbc);

            gbc.gridy = 10;
            formPanel.add(new JLabel("Expected Guests:*"), gbc);
            gbc.gridy = 11;
            formPanel.add(capacitySpinner, gbc);

            gbc.gridy = 12;
            formPanel.add(new JLabel("Budget:*"), gbc);
            gbc.gridy = 13;
            formPanel.add(budgetSpinner, gbc);

            gbc.gridy = 14;
            gbc.insets = new Insets(20, 10, 10, 10);
            JButton submitBtn = EventManagementSystem.createStyledButton("Submit Request", EventManagementSystem.WARNING_COLOR);
            submitBtn.setPreferredSize(new Dimension(400, 45));
            submitBtn.addActionListener(e -> {
                String name = nameField.getText().trim();
                String desc = descArea.getText().trim();
                String type = typeCombo.getSelectedItem().toString();
                Venue venue = (Venue) venueCombo.getSelectedItem();
                java.util.Date date = (java.util.Date) dateSpinner.getValue();
                LocalDateTime dateTime = LocalDateTime.ofInstant(date.toInstant(), java.time.ZoneId.systemDefault());
                int capacity = (Integer) capacitySpinner.getValue();
                double budget = (Double) budgetSpinner.getValue();

                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Event name is required!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {

                    DatabaseManager.addEvent(name, desc, type, null, venue.getId(), dateTime, capacity, budget, user.getId());
                    JOptionPane.showMessageDialog(this,
                            "Event request submitted successfully!\n\nOur event planner will review and contact you soon.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    nameField.setText("");
                    descArea.setText("");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            formPanel.add(submitBtn, gbc);

            JScrollPane mainScroll = new JScrollPane(formPanel);
            mainScroll.getVerticalScrollBar().setUnitIncrement(16);
            mainScroll.setBorder(null);

            add(headerPanel, BorderLayout.NORTH);
            add(mainScroll, BorderLayout.CENTER);
        }
    }



    static class MyEventsPanel extends JPanel {
        private JTable eventTable;
        private DefaultTableModel tableModel;
        private User user;

        public MyEventsPanel(User user) {
            this.user = user;
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            JLabel titleLabel = new JLabel("My Events");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.add(titleLabel);

            String[] columns = {"ID", "Event Name", "Type", "Date & Time", "Registered", "Budget", "Status"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            eventTable = new JTable(tableModel);
            eventTable.setFont(EventManagementSystem.NORMAL_FONT);
            eventTable.setRowHeight(30);
            eventTable.getTableHeader().setFont(EventManagementSystem.NORMAL_FONT);
            eventTable.getTableHeader().setBackground(EventManagementSystem.WARNING_COLOR);
            eventTable.getTableHeader().setForeground(Color.BLACK);

            JScrollPane scrollPane = new JScrollPane(eventTable);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            buttonPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);

            JButton detailsBtn = EventManagementSystem.createStyledButton("📋 View Details", EventManagementSystem.PRIMARY_COLOR);
            JButton refreshBtn = EventManagementSystem.createStyledButton("🔄 Refresh", EventManagementSystem.SECONDARY_COLOR);

            detailsBtn.addActionListener(e -> showEventDetails());
            refreshBtn.addActionListener(e -> loadEvents());

            buttonPanel.add(detailsBtn);
            buttonPanel.add(refreshBtn);

            add(headerPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            loadEvents();
        }

        private void loadEvents() {
            tableModel.setRowCount(0);
            List<Event> events = DatabaseManager.getAllEvents();

            for (Event event : events) {
                tableModel.addRow(new Object[]{
                        event.getId(),
                        event.getName(),
                        event.getType(),
                        event.getFormattedDateTime(),
                        event.getRegisteredCount() + "/" + event.getCapacity(),
                        "$" + String.format("%.2f", event.getBudget()),
                        event.getStatus()
                });
            }
        }

        private void showEventDetails() {
            int selectedRow = eventTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an event first!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int eventId = (Integer) tableModel.getValueAt(selectedRow, 0);
            String eventName = (String) tableModel.getValueAt(selectedRow, 1);

            JOptionPane.showMessageDialog(this,
                    "Event details for: " + eventName + "\n\n" +
                            "Feature coming soon: View full event details,\n" +
                            "assigned vendors, tasks, and expenses.",
                    "Event Details",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }



    static class ClientBudgetPanel extends JPanel {
        private User user;

        public ClientBudgetPanel(User user) {
            this.user = user;
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            JLabel titleLabel = new JLabel("Budget & Payments");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.add(titleLabel);

            JPanel contentPanel = new JPanel();
            contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
            contentPanel.setBackground(Color.WHITE);
            contentPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

            JLabel infoLabel = new JLabel("<html><h2>Financial Overview</h2>" +
                    "<p>View your event budgets and payment status here.</p></html>");
            infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(infoLabel);

            contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            JTextArea summaryArea = new JTextArea(15, 50);
            summaryArea.setEditable(false);
            summaryArea.setFont(EventManagementSystem.NORMAL_FONT);

            List<Event> events = DatabaseManager.getAllEvents();
            StringBuilder summary = new StringBuilder("YOUR EVENTS BUDGET SUMMARY\n");
            summary.append("=".repeat(50)).append("\n\n");

            double totalBudget = 0;
            for (Event event : events) {
                summary.append("Event: ").append(event.getName()).append("\n");
                summary.append("  Status: ").append(event.getStatus()).append("\n");
                summary.append("  Budget: $").append(String.format("%.2f", event.getBudget())).append("\n");
                summary.append("\n");
                totalBudget += event.getBudget();
            }

            summary.append("=".repeat(50)).append("\n");
            summary.append("TOTAL BUDGET: $").append(String.format("%.2f", totalBudget)).append("\n");

            summaryArea.setText(summary.toString());
            JScrollPane scrollPane = new JScrollPane(summaryArea);
            scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(scrollPane);

            add(headerPanel, BorderLayout.NORTH);
            add(contentPanel, BorderLayout.CENTER);
        }
    }



    static class ClientFeedbackPanel extends JPanel {
        private User user;

        public ClientFeedbackPanel(User user) {
            this.user = user;
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            JLabel titleLabel = new JLabel("Event Feedback");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.add(titleLabel);

            JPanel contentPanel = new JPanel();
            contentPanel.setBackground(Color.WHITE);
            contentPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
            contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

            JLabel infoLabel = new JLabel("<html><h3>Rate Your Event Experience</h3>" +
                    "<p>Help us improve by sharing your feedback on the event planning and execution.</p></html>");
            infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(infoLabel);

            contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            JTextArea messageArea = new JTextArea(10, 40);
            messageArea.setFont(EventManagementSystem.NORMAL_FONT);
            messageArea.setLineWrap(true);
            messageArea.setWrapStyleWord(true);
            JScrollPane scrollPane = new JScrollPane(messageArea);
            scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(scrollPane);

            contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            JButton submitBtn = EventManagementSystem.createStyledButton("Submit Feedback", EventManagementSystem.WARNING_COLOR);
            submitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
            submitBtn.addActionListener(e -> {
                JOptionPane.showMessageDialog(this,
                        "Thank you for your feedback!\n\nYour input helps us provide better service.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                messageArea.setText("");
            });
            contentPanel.add(submitBtn);

            add(headerPanel, BorderLayout.NORTH);
            add(contentPanel, BorderLayout.CENTER);
        }
    }



    static class ClientMessagesPanel extends JPanel {
        private User user;

        public ClientMessagesPanel(User user) {
            this.user = user;
            setLayout(new BorderLayout(10, 10));
            setBackground(EventManagementSystem.BACKGROUND_COLOR);
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(EventManagementSystem.BACKGROUND_COLOR);
            JLabel titleLabel = new JLabel("Messages & Communication");
            titleLabel.setFont(EventManagementSystem.HEADER_FONT);
            titleLabel.setForeground(EventManagementSystem.SECONDARY_COLOR);
            headerPanel.add(titleLabel);

            JPanel contentPanel = new JPanel();
            contentPanel.setBackground(Color.WHITE);
            contentPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
            contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

            JLabel infoLabel = new JLabel("<html><h3>Contact Your Event Planner</h3>" +
                    "<p>Send messages and questions to your event planning team.</p></html>");
            infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(infoLabel);

            contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            JLabel subjectLabel = new JLabel("Subject:");
            subjectLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(subjectLabel);

            JTextField subjectField = new JTextField(40);
            subjectField.setMaximumSize(new Dimension(500, 35));
            subjectField.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(subjectField);

            contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

            JLabel messageLabel = new JLabel("Message:");
            messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(messageLabel);

            JTextArea messageArea = new JTextArea(10, 40);
            messageArea.setFont(EventManagementSystem.NORMAL_FONT);
            messageArea.setLineWrap(true);
            messageArea.setWrapStyleWord(true);
            JScrollPane scrollPane = new JScrollPane(messageArea);
            scrollPane.setMaximumSize(new Dimension(500, 200));
            scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(scrollPane);

            contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            JButton sendBtn = EventManagementSystem.createStyledButton("Send Message", EventManagementSystem.WARNING_COLOR);
            sendBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
            sendBtn.addActionListener(e -> {
                String subject = subjectField.getText().trim();
                String message = messageArea.getText().trim();

                if (subject.isEmpty() || message.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Subject and message are required!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                JOptionPane.showMessageDialog(this,
                        "Message sent successfully!\n\nOur event planner will respond within 24 hours.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                subjectField.setText("");
                messageArea.setText("");
            });
            contentPanel.add(sendBtn);

            add(headerPanel, BorderLayout.NORTH);
            add(contentPanel, BorderLayout.CENTER);
        }
    }
}