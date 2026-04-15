import java.sql.*;
import java.time.LocalDate;

public class StreakCalculator {

    public static int getStreak(int habitId) {

        int streak = 0;

        try {

            Connection con = DBConnection.getConnection();

            LocalDate date = LocalDate.now();

            while (true) {

                String query = "SELECT * FROM habit_logs WHERE habit_id=? AND log_date=?";

                PreparedStatement ps = con.prepareStatement(query);

                ps.setInt(1, habitId);
                ps.setDate(2, java.sql.Date.valueOf(date));

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {

                    streak++;
                    date = date.minusDays(1);

                } else {

                    break;

                }

            }

        } catch (Exception e) {

            e.printStackTrace();

        }

        return streak;

    }
    public static int getTotalCompletedDays(int habitId) {

        int count = 0;

        try {

            Connection con = DBConnection.getConnection();

            String query =
                    "SELECT COUNT(*) FROM habit_logs WHERE habit_id=?";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, habitId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                count = rs.getInt(1);

            }

        } catch (Exception e) {

            e.printStackTrace();

        }

        return count;
    }

}
