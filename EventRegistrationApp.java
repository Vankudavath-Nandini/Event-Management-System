import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class EventRegistrationApp {
    // Database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/project_1";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "G#4dL8p";

    // Main GUI components
    private JFrame frame;
    private JTextField nameField, emailField, phoneField;
    private JComboBox<String> eventComboBox;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EventRegistrationApp());
    }

    public EventRegistrationApp() {
        // Setup frame
        frame = new JFrame("Event Registration");
        frame.setSize(600, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(6, 2));

        // Input fields
        frame.add(new JLabel("Attendee Name:"));
        nameField = new JTextField();
        frame.add(nameField);

        frame.add(new JLabel("Email:"));
        emailField = new JTextField();
        frame.add(emailField);

        frame.add(new JLabel("Phone:"));
        phoneField = new JTextField();
        frame.add(phoneField);

        frame.add(new JLabel("Select Event:"));
        eventComboBox = new JComboBox<>();
        populateEventComboBox();
        frame.add(eventComboBox);

        // Register button
        JButton registerButton = new JButton("Register New Attendee");
        registerButton.addActionListener(e -> registerAttendee());
        frame.add(registerButton);

        // Show attendees button
        JButton showAttendeesButton = new JButton("Show Registered Attendees");
        showAttendeesButton.addActionListener(e -> showRegisteredAttendees());
        frame.add(showAttendeesButton);

        frame.setVisible(true);
    }

    // Populate event combo box from database
    private void populateEventComboBox() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT event_id, event_name FROM Events2")) {

            while (rs.next()) {
                int event_id = rs.getInt("event_id");
                String eventName = rs.getString("event_name");
                eventComboBox.addItem(event_id + ": " + eventName);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error fetching events: " + e.getMessage());
        }
    }

    // Register attendee in the database
    private void registerAttendee() {
        String name = nameField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();
        String selectedEvent = (String) eventComboBox.getSelectedItem();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || selectedEvent == null) {
            JOptionPane.showMessageDialog(frame, "All fields are required!");
            return;
        }

        int eventId = Integer.parseInt(selectedEvent.split(":")[0]); // Extract event ID

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement("INSERT INTO Attendees1 (name, email, phone, event_id) VALUES (?, ?, ?, ?)")) {

            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, phone);
            pstmt.setInt(4, eventId);

            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(frame, "Attendee registered successfully!");

            // Clear fields
            nameField.setText("");
            emailField.setText("");
            phoneField.setText("");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error registering attendee: " + e.getMessage());
        }
    }

    // Show registered attendees based on the selected event
    private void showRegisteredAttendees() {
        // Get the selected event's ID from the combo box
        String selectedEvent = (String) eventComboBox.getSelectedItem();
        if (selectedEvent == null) {
            JOptionPane.showMessageDialog(frame, "Please select an event!");
            return;
        }

        // Extract the event ID from the selected item (assuming the format "id: event_name")
        int selectedEventId = Integer.parseInt(selectedEvent.split(":")[0]);

        // Set up the frame to display attendees
        JFrame tableFrame = new JFrame("Registered Attendees for Selected Event");
        tableFrame.setSize(600, 400);

        String[] columnNames = {"Name", "Email", "Phone", "Event"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(tableModel);

        // SQL query to fetch attendees based on selected event_id
        String query = "SELECT a.name, a.email, a.phone, e.event_name "
                     + "FROM Attendees1 a "
                     + "JOIN Events2 e ON a.event_id = e.event_id "
                     + "WHERE a.event_id = ?";  // Using a parameterized query to prevent SQL injection

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            // Set the selected event's ID as the parameter
            pstmt.setInt(1, selectedEventId);

            // Execute the query and get the result set
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("name");
                    String email = rs.getString("email");
                    String phone = rs.getString("phone");
                    String event = rs.getString("event_name");
                    tableModel.addRow(new Object[]{name, email, phone, event});
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error fetching attendees: " + e.getMessage());
        }

        // Add the table to the frame and display it
        tableFrame.add(new JScrollPane(table));
        tableFrame.setVisible(true);
    }
}
