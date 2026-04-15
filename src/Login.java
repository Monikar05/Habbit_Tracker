import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Login extends JFrame implements ActionListener {

    JTextField usernameField;
    JPasswordField passwordField;
    JButton loginButton, registerButton;

    public Login() {

        setTitle("Habit Tracker Login");
        setSize(900, 300);
        setLayout(new GridLayout(4,2));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel userLabel = new JLabel("Username:");
        usernameField = new JTextField();

        JLabel passLabel = new JLabel("Password:");
        passwordField = new JPasswordField();

        loginButton = new JButton("Login");
        registerButton = new JButton("Register");

        loginButton.addActionListener(this);
        registerButton.addActionListener(this);

        add(userLabel);
        add(usernameField);
        add(passLabel);
        add(passwordField);
        add(loginButton);
        add(registerButton);

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {

        String username = usernameField.getText();
        String password = passwordField.getText();

        if (e.getSource() == registerButton) {

            try {

                Connection con = DBConnection.getConnection();

                String query = "INSERT INTO users(username, password) VALUES (?, ?)";

                PreparedStatement ps = con.prepareStatement(query);

                ps.setString(1, username);
                ps.setString(2, password);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "User Registered!");

            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }

        if (e.getSource() == loginButton) {

            try {

                Connection con = DBConnection.getConnection();

                String query = "SELECT * FROM users WHERE username=? AND password=?";

                PreparedStatement ps = con.prepareStatement(query);

                ps.setString(1, username);
                ps.setString(2, password);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {

                    int userId = rs.getInt("id");

                    JOptionPane.showMessageDialog(this,
                            "Login Successful!");

                    new Dashboard(userId);

                    dispose();

                } else {

                    JOptionPane.showMessageDialog(this,
                            "Invalid Login!");

                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }

    }

    public static void main(String[] args) {

        new Login();


    }
}
