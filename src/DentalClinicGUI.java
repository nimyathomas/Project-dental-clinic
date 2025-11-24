import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class DentalClinicGUI extends JFrame {
    private static final Color PRIMARY = new Color(15, 107, 169);
    private static final Color PRIMARY_DARK = new Color(9, 75, 118);
    private static final Color BACKGROUND = new Color(249, 251, 253);

    private JTextField nameField, addressField, dobField, phoneField;
    private JComboBox<String> genderChoice;
    private JTextArea allergiesArea;
    private JButton saveButton, editButton, deleteButton, clearButton;
    private JTabbedPane tabbedPane;

    // Database connection variables
    private Connection connection;
    private PreparedStatement insertStatement;
    private PreparedStatement updateStatement;
    private PreparedStatement deleteStatement;

    public DentalClinicGUI() {
        setTitle("Dental Clinic | Patient Experience Suite");
        setMinimumSize(new Dimension(960, 640));
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND);

        initializeDatabaseConnection();

        tabbedPane = createTabbedPane();
        add(tabbedPane, BorderLayout.CENTER);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void initializeDatabaseConnection() {
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to the database
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/Dental_clinic", "root", "nimya123");
            // Prepare SQL statements
            insertStatement = connection.prepareStatement("INSERT INTO Patients (name, address, dob, phone, gender, allergies) VALUES (?, ?, ?, ?, ?, ?)");
            System.out.println("Insert statement initialized: " + (insertStatement!= null));

            updateStatement = connection.prepareStatement("UPDATE Patients SET name =?, address =?, dob =?, phone =?, gender =?, allergies =? WHERE id =?");
            System.out.println("Update statement initialized: " + (updateStatement!= null));

            deleteStatement = connection.prepareStatement("DELETE FROM Patients WHERE id =?");
            System.out.println("Delete statement initialized: " + (deleteStatement!= null));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void savePatient() {
        if (!validateForm()) {
            return;
        }

        if (!ensureStatement(insertStatement, "saving patients")) {
            return;
        }

        try {
            Date dob = toSqlDate(dobField.getText().trim());
            insertStatement.setString(1, nameField.getText().trim());
            insertStatement.setString(2, addressField.getText().trim());
            insertStatement.setDate(3, dob);
            insertStatement.setString(4, phoneField.getText().trim());
            insertStatement.setString(5, (String) genderChoice.getSelectedItem());
            insertStatement.setString(6, allergiesArea.getText().trim());
            insertStatement.executeUpdate();

            JOptionPane.showMessageDialog(this, "Patient saved successfully!");
            clearFields();
        } catch (IllegalArgumentException invalidDate) {
            showValidationMessage(invalidDate.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();  // Log the exception for debugging
            JOptionPane.showMessageDialog(this, "Error saving patient: " + e.getMessage());
        }
    }

    private void editPatient() {
        if (!ensureStatement(updateStatement, "updating patients") || !validateForm()) {
            return;
        }

        Integer patientId = promptForPatientId("edit");
        if (patientId == null) {
            return;
        }

        try {
            Date dob = toSqlDate(dobField.getText().trim());
            updateStatement.setString(1, nameField.getText().trim());
            updateStatement.setString(2, addressField.getText().trim());
            updateStatement.setDate(3, dob);
            updateStatement.setString(4, phoneField.getText().trim());
            updateStatement.setString(5, (String) genderChoice.getSelectedItem());
            updateStatement.setString(6, allergiesArea.getText().trim());
            updateStatement.setInt(7, patientId);
            updateStatement.executeUpdate();
            JOptionPane.showMessageDialog(this, "Patient updated successfully!");
            clearFields();
        } catch (IllegalArgumentException invalidDate) {
            showValidationMessage(invalidDate.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating patient: " + e.getMessage());
        }
    }

    private void deletePatient() {
        if (!ensureStatement(deleteStatement, "deleting patients")) {
            return;
        }

        Integer patientId = promptForPatientId("delete");
        if (patientId == null) {
            return;
        }

        int decision = JOptionPane.showConfirmDialog(this, "Delete patient with ID " + patientId + "?", "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (decision != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            deleteStatement.setInt(1, patientId);
            deleteStatement.executeUpdate();
            JOptionPane.showMessageDialog(this, "Patient deleted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting patient: " + e.getMessage());
        }
    }

    private void clearFields() {
        nameField.setText("");
        addressField.setText("");
        dobField.setText("");
        phoneField.setText("");
        allergiesArea.setText("");
        genderChoice.setSelectedIndex(0);
    }

    private JTabbedPane createTabbedPane() {
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.LEFT);
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD, 14f));
        tabs.setBackground(BACKGROUND);
        tabs.setBorder(new EmptyBorder(0, 16, 0, 0));
        tabs.addTab("Patients", buildPatientsPanel());
        tabs.addTab("Appointment", buildInfoPanel("Appointments", "Stay on top of chair time with a dedicated appointment workspace. Add scheduling tools here."));
        tabs.addTab("Prescription", buildInfoPanel("Prescription Center", "Generate and track prescriptions for each patient visit."));
        tabs.addTab("Logout", buildLogoutPanel());
        return tabs;
    }

    private JPanel buildPatientsPanel() {
        JPanel patientsPanel = new JPanel(new BorderLayout(0, 24));
        patientsPanel.setBorder(new EmptyBorder(24, 32, 24, 32));
        patientsPanel.setBackground(BACKGROUND);

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Patient Registry");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        title.setForeground(PRIMARY_DARK);
        JLabel subtitle = new JLabel("Capture demographic and medical information with confidence.");
        subtitle.setFont(subtitle.getFont().deriveFont(16f));
        subtitle.setForeground(new Color(90, 96, 110));

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.SOUTH);

        JPanel shortcuts = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        shortcuts.setOpaque(false);
        JButton appointmentShortcut = createGhostButton("Go to Appointments");
        appointmentShortcut.addActionListener(e -> tabbedPane.setSelectedIndex(1));
        JButton prescriptionShortcut = createGhostButton("Go to Prescriptions");
        prescriptionShortcut.addActionListener(e -> tabbedPane.setSelectedIndex(2));
        JButton refreshShortcut = createGhostButton("Refresh Form");
        refreshShortcut.addActionListener(e -> clearFields());
        shortcuts.add(appointmentShortcut);
        shortcuts.add(prescriptionShortcut);
        shortcuts.add(refreshShortcut);

        headerPanel.add(titlePanel);
        headerPanel.add(Box.createVerticalStrut(12));
        headerPanel.add(shortcuts);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 16, 16);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0;

        nameField = new JTextField();
        addressField = new JTextField();
        dobField = new JTextField();
        phoneField = new JTextField();
        genderChoice = new JComboBox<>(new String[]{"Select gender", "Female", "Male", "Non-binary", "Prefer not to say"});
        allergiesArea = new JTextArea(4, 20);
        allergiesArea.setLineWrap(true);
        allergiesArea.setWrapStyleWord(true);

        JScrollPane allergiesScrollPane = new JScrollPane(allergiesArea);
        allergiesScrollPane.setBorder(BorderFactory.createLineBorder(new Color(216, 222, 228)));
        allergiesScrollPane.setPreferredSize(new Dimension(280, 110));

        styleInput(nameField);
        styleInput(addressField);
        styleInput(dobField);
        styleInput(phoneField);
        styleCombo(genderChoice);

        addFormRow(formPanel, gbc, 0, "Full name", nameField);
        addFormRow(formPanel, gbc, 1, "Address", addressField);
        addFormRow(formPanel, gbc, 2, "Date of birth (YYYY-MM-DD)", dobField);
        addFormRow(formPanel, gbc, 3, "Phone", phoneField);
        addFormRow(formPanel, gbc, 4, "Gender", genderChoice);
        addFormRow(formPanel, gbc, 5, "Allergies / Notes", allergiesScrollPane);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionPanel.setOpaque(false);

        saveButton = createPrimaryButton("Save");
        saveButton.addActionListener(this::handleSave);
        editButton = createPrimaryButton("Update");
        editButton.addActionListener(e -> editPatient());
        deleteButton = createCriticalButton("Delete");
        deleteButton.addActionListener(e -> deletePatient());
        clearButton = createGhostButton("Clear");
        clearButton.addActionListener(e -> clearFields());
        JButton viewButton = createGhostButton("View Records");
        viewButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "Hook up to a table or report view to see saved patients."));

        actionPanel.add(viewButton);
        actionPanel.add(clearButton);
        actionPanel.add(deleteButton);
        actionPanel.add(editButton);
        actionPanel.add(saveButton);

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        patientsPanel.add(headerPanel, BorderLayout.NORTH);
        patientsPanel.add(scrollPane, BorderLayout.CENTER);
        patientsPanel.add(actionPanel, BorderLayout.SOUTH);

        return patientsPanel;
    }

    private JPanel buildInfoPanel(String title, String message) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(32, 48, 32, 48));
        panel.setBackground(BACKGROUND);

        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        heading.setForeground(PRIMARY_DARK);

        JTextArea copy = new JTextArea(message);
        copy.setLineWrap(true);
        copy.setWrapStyleWord(true);
        copy.setEditable(false);
        copy.setOpaque(false);
        copy.setFont(copy.getFont().deriveFont(16f));
        copy.setForeground(new Color(90, 96, 110));

        panel.add(heading, BorderLayout.NORTH);
        panel.add(copy, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buildLogoutPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(48, 48, 48, 48));
        panel.setBackground(BACKGROUND);

        JLabel heading = new JLabel("Ready to wrap up?");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        heading.setForeground(PRIMARY_DARK);

        JLabel copy = new JLabel("Confirm below to exit the Dental Clinic console.");
        copy.setAlignmentX(Component.CENTER_ALIGNMENT);
        copy.setForeground(new Color(90, 96, 110));

        JButton logoutButton = createCriticalButton("Logout");
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(180, 40));
        logoutButton.addActionListener(e -> {
            int decision = JOptionPane.showConfirmDialog(this, "Do you want to logout now?", "Logout", JOptionPane.YES_NO_OPTION);
            if (decision == JOptionPane.YES_OPTION) {
                dispose();
            }
        });

        panel.add(heading);
        panel.add(Box.createVerticalStrut(12));
        panel.add(copy);
        panel.add(Box.createVerticalStrut(24));
        panel.add(logoutButton);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        label.setForeground(PRIMARY_DARK);
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void styleInput(JComponent component) {
        component.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(216, 222, 228)),
            new EmptyBorder(10, 12, 10, 12)
        ));
        component.setFont(component.getFont().deriveFont(15f));
    }

    private void styleCombo(JComboBox<String> comboBox) {
        comboBox.setBorder(BorderFactory.createLineBorder(new Color(216, 222, 228)));
        comboBox.setFont(comboBox.getFont().deriveFont(15f));
        comboBox.setBackground(Color.WHITE);
        comboBox.setPreferredSize(new Dimension(200, 38));
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createCriticalButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(206, 66, 87));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createGhostButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setForeground(PRIMARY_DARK);
        button.setBackground(new Color(0, 0, 0, 0));
        button.setBorder(BorderFactory.createLineBorder(new Color(216, 222, 228)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void handleSave(ActionEvent event) {
        savePatient();
    }

    private boolean validateForm() {
        if (isEmpty(nameField)) {
            showValidationMessage("Name is required.");
            return false;
        }
        if (isEmpty(addressField)) {
            showValidationMessage("Address is required.");
            return false;
        }
        if (isEmpty(dobField)) {
            showValidationMessage("Date of birth is required.");
            return false;
        }
        if (!isValidDate(dobField.getText().trim())) {
            showValidationMessage("Date of birth must follow YYYY-MM-DD.");
            return false;
        }
        if (isEmpty(phoneField)) {
            showValidationMessage("Phone number is required.");
            return false;
        }
        if (genderChoice.getSelectedIndex() == 0) {
            showValidationMessage("Please select a gender option.");
            return false;
        }
        return true;
    }

    private boolean isEmpty(JTextComponent component) {
        return component.getText() == null || component.getText().trim().isEmpty();
    }

    private void showValidationMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation", JOptionPane.WARNING_MESSAGE);
    }

    private boolean isValidDate(String dateValue) {
        try {
            Date.valueOf(dateValue);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private Date toSqlDate(String value) {
        try {
            return Date.valueOf(value);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Invalid date format. Please use YYYY-MM-DD.");
        }
    }

    private Integer promptForPatientId(String action) {
        String input = JOptionPane.showInputDialog(this, "Enter Patient ID to " + action + ":");
        if (input == null || input.trim().isEmpty()) {
            return null;
        }

        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException ex) {
            showValidationMessage("Please enter a numeric patient ID.");
            return null;
        }
    }

    private boolean ensureStatement(PreparedStatement statement, String actionLabel) {
        if (statement == null) {
            JOptionPane.showMessageDialog(this, "Database connection is not available for " + actionLabel + ".", "Database unavailable", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DentalClinicGUI gui = new DentalClinicGUI();
            gui.setVisible(true);
        });
    }
}