import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;

public class AddHabit extends JFrame implements ActionListener {

    JTextField habitField;
    JButton saveButton;

    int userId;
    Dashboard dashboard;

    public AddHabit(int userId,Dashboard dashboard) {

        this.userId = userId;
        this.dashboard=dashboard;

        setTitle("Add Habit");
        setSize(300,200);
        setLayout(new GridLayout(2,2));

        JLabel label = new JLabel("Habit Name:");

        habitField = new JTextField();

        saveButton = new JButton("Save");

        saveButton.addActionListener(this);

        add(label);
        add(habitField);
        add(saveButton);

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {

        String habitName = habitField.getText();

        try {

            Connection con = DBConnection.getConnection();

            String query = "INSERT INTO habits(user_id, habit_name, created_date) VALUES (?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, userId);
            ps.setString(2, habitName);
            ps.setDate(3, java.sql.Date.valueOf(LocalDate.now()));

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Habit Added!");

            dashboard.loadHabits();
            dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

}
