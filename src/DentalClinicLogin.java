




    

import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class DentalClinicLogin extends Frame implements ActionListener {
    private final TextField usernameField;
    private final TextField passwordField;
    private final Button loginButton;
    private final Button resetButton;
    private final Label messageLabel;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/dental_clinic";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "nimya123";

    public DentalClinicLogin() {
        setLayout(new BorderLayout());

        Panel formPanel = new Panel(new GridLayout(3, 2, 10, 10));
        formPanel.add(new Label("UserName:"));
        usernameField = new TextField(20);
        formPanel.add(usernameField);

        formPanel.add(new Label("Password:"));
        passwordField = new TextField(20);
        passwordField.setEchoChar('*');
        formPanel.add(passwordField);

        loginButton = new Button("LOGIN");
        loginButton.addActionListener(this);
        formPanel.add(loginButton);

        resetButton = new Button("Reset");
        resetButton.addActionListener(this);
        formPanel.add(resetButton);

        Panel messagePanel = new Panel();
        messageLabel = new Label("");
        messagePanel.add(messageLabel);

        add(formPanel, BorderLayout.CENTER);
        add(messagePanel, BorderLayout.SOUTH);

        setTitle("Dental Clinic");
        setSize(300, 200);
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });

        // Ensure the frame is set to visible after all components are added
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if (command.equals("LOGIN")) {
            String username = usernameField.getText();
            String password = passwordField.getText();

            if (validateLogin(username, password)) {
                messageLabel.setText("Login Successful!");
            } else {
                messageLabel.setText("Invalid username or password.");
            }
        } else if (command.equals("Reset")) {
            usernameField.setText("");
            passwordField.setText("");
            messageLabel.setText("");
        }
    }

    private boolean validateLogin(String username, String password) {
        boolean isValid = false;

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String query = "SELECT * FROM adminpanel  WHERE username = ? AND password = ?";
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(1, username);
                preparedStatement.setString(2, password);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    if (resultSet.next()) {
                        isValid = true;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return isValid;
    }

    public static void main(String[] args) {
        // Ensure the frame is created and shown on the Event Dispatch Thread (EDT)
        EventQueue.invokeLater(DentalClinicLogin::new);
    }
}



