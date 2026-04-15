import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Dashboard extends JFrame implements ActionListener {

    JTable table;
    DefaultTableModel model;
    JButton addHabitButton, completeButton, streakButton,progressButton,deleteButton,historyButton;
    int userId; // temporary (we will fix later)

    public Dashboard(int userId) {
        this.userId=userId;
        setTitle("Habit Tracker Dashboard");
        setSize(900,400);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Table
        model = new DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("Habit Name");

        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);

        add(scrollPane, BorderLayout.CENTER);

        // Button
        addHabitButton = new JButton("Add Habit");
        completeButton = new JButton("Mark Complete");
        streakButton = new JButton("View Streak");
        progressButton = new JButton("View Progress");
        deleteButton = new JButton("Delete Habit");
        historyButton = new JButton("View History");

        streakButton.addActionListener(this);
        completeButton.addActionListener(this);
        progressButton.addActionListener(this);
        addHabitButton.addActionListener(this);
        deleteButton.addActionListener(this);
        historyButton.addActionListener(this);

        JPanel panel = new JPanel();

        panel.add(addHabitButton);
        panel.add(completeButton);
        panel.add(streakButton);
        panel.add(progressButton);
        panel.add(deleteButton);
        panel.add(historyButton);

        add(panel, BorderLayout.SOUTH);

        loadHabits();

        setVisible(true);
    }

    public void loadHabits() {

        try {

            Connection con = DBConnection.getConnection();

            String query = "SELECT * FROM habits WHERE user_id=?";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            model.setRowCount(0);

            while (rs.next()) {

                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("habit_name")
                });

            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void actionPerformed(ActionEvent e) {

        // ➕ Add Habit Button
        if (e.getSource() == addHabitButton) {

            new AddHabit(userId, this);

        }

        // ✅ Mark Complete Button
        if (e.getSource() == completeButton) {

            int selectedRow = table.getSelectedRow();

            if (selectedRow == -1) {

                JOptionPane.showMessageDialog(this,
                        "Select a habit first!");
                return;
            }

            int habitId =
                    (int) model.getValueAt(selectedRow, 0);

            try {

                Connection con =
                        DBConnection.getConnection();
                //check if already marked today
                String checkQuery =
                        "SELECT * FROM habit_logs WHERE habit_id=? AND log_date=?";

                PreparedStatement checkPs =
                        con.prepareStatement(checkQuery);

                checkPs.setInt(1, habitId);
                checkPs.setDate(2,
                        java.sql.Date.valueOf(
                                java.time.LocalDate.now()));

                ResultSet rs = checkPs.executeQuery();

                if (rs.next()) {

                    JOptionPane.showMessageDialog(this,
                            "Already marked today!");

                    return;

                }
                String insertquery =
                        "INSERT INTO habit_logs(habit_id, log_date, status) VALUES (?, ?, ?)";

                PreparedStatement ps =
                        con.prepareStatement(insertquery);

                ps.setInt(1, habitId);
                ps.setDate(2,
                        java.sql.Date.valueOf(
                                java.time.LocalDate.now()));

                ps.setBoolean(3, true);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(this,
                        "Habit marked complete!");

            } catch (Exception ex) {

                ex.printStackTrace();

            }

        }

        // 🔥 View Streak Button
        if (e.getSource() == streakButton) {

            int selectedRow = table.getSelectedRow();

            if (selectedRow == -1) {

                JOptionPane.showMessageDialog(this,
                        "Select a habit first!");
                return;

            }

            int habitId =
                    (int) model.getValueAt(selectedRow, 0);

            int streak =
                    StreakCalculator.getStreak(habitId);

            JOptionPane.showMessageDialog(this,
                    "🔥 Current Streak: "
                            + streak + " days");

        }

        // 📊 View Progress Button
        if (e.getSource() == progressButton) {

            int selectedRow = table.getSelectedRow();

            if (selectedRow == -1) {

                JOptionPane.showMessageDialog(this,
                        "Select a habit first!");
                return;

            }

            int habitId =
                    (int) model.getValueAt(selectedRow, 0);

            int streak =
                    StreakCalculator.getStreak(habitId);

            // Create Progress Bar
            JProgressBar progressBar =
                    new JProgressBar(0, 30);

            progressBar.setValue(streak);

            progressBar.setStringPainted(true);

            JOptionPane.showMessageDialog(
                    this,
                    progressBar,
                    "🔥 Streak Progress",
                    JOptionPane.PLAIN_MESSAGE
            );

        }
        // 🗑 Delete Habit Button
        if (e.getSource() == deleteButton) {
            System.out.println("Delete button clicked");
            int selectedRow = table.getSelectedRow();

            if (selectedRow == -1) {

                JOptionPane.showMessageDialog(this,
                        "Select a habit to delete!");
                return;
            }

            int habitId =
                    (int) model.getValueAt(selectedRow, 0);

            int confirm =
                    JOptionPane.showConfirmDialog(
                            this,
                            "Are you sure you want to delete this habit?",
                            "Confirm Delete",
                            JOptionPane.YES_NO_OPTION
                    );

            if (confirm == JOptionPane.YES_OPTION) {

                try {

                    Connection con =
                            DBConnection.getConnection();

                    // Delete related logs first
                    String deleteLogs =
                            "DELETE FROM habit_logs WHERE habit_id=?";

                    PreparedStatement ps1 =
                            con.prepareStatement(deleteLogs);

                    ps1.setInt(1, habitId);
                    ps1.executeUpdate();

                    // Delete habit
                    String deleteHabit =
                            "DELETE FROM habits WHERE id=?";

                    PreparedStatement ps2 =
                            con.prepareStatement(deleteHabit);

                    ps2.setInt(1, habitId);
                    ps2.executeUpdate();

                    JOptionPane.showMessageDialog(this,
                            "Habit deleted successfully!");

                    loadHabits(); // refresh table

                } catch (Exception ex) {

                    ex.printStackTrace();

                }

            }

        }
        // 📅 View History Button
        if (e.getSource() == historyButton) {

            int selectedRow = table.getSelectedRow();

            if (selectedRow == -1) {

                JOptionPane.showMessageDialog(this,
                        "Select a habit first!");
                return;
            }

            int habitId =
                    (int) model.getValueAt(selectedRow, 0);

            try {

                Connection con =
                        DBConnection.getConnection();

                String query =
                        "SELECT log_date FROM habit_logs WHERE habit_id=? ORDER BY log_date DESC";

                PreparedStatement ps =
                        con.prepareStatement(query);

                ps.setInt(1, habitId);

                ResultSet rs = ps.executeQuery();

                String history = "Completed Dates:\n\n";

                while (rs.next()) {

                    history += rs.getDate("log_date") + "\n";

                }

                JOptionPane.showMessageDialog(this,
                        history);

            } catch (Exception ex) {

                ex.printStackTrace();

            }
        }
    }
}