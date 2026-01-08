import java.sql.*;

public class AccountDAO {

    public static void createAccount(String name, String card, int pin) {
        try (Connection con = DBConnection.getConnection()) {

            String sql = "INSERT INTO account(name, card_number, pin, balance) VALUES (?, ?, ?, 0)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, card);
            ps.setInt(3, pin);

            ps.executeUpdate();
            System.out.println("✅ Account created successfully");

        } catch (Exception e) {
            System.out.println("❌ Error creating account");
            e.printStackTrace();
        }
    }

    public static int login(String card, int pin) {
        try (Connection con = DBConnection.getConnection()) {

            String sql = "SELECT account_id FROM account WHERE card_number=? AND pin=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, card);
            ps.setInt(2, pin);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("account_id");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public static void checkBalance(int accId) {
        try (Connection con = DBConnection.getConnection()) {

            String sql = "SELECT balance FROM account WHERE account_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, accId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("💰 Balance: ₹" + rs.getDouble("balance"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public boolean deleteAccount(String cardNo) {
        try (Connection con = DBConnection.getConnection()) {

            // delete transactions first
            PreparedStatement ps1 = con.prepareStatement(
                    "DELETE FROM `transaction` WHERE account_id = (SELECT account_id FROM account WHERE card_number=?)");
            ps1.setString(1, cardNo);
            ps1.executeUpdate();

            // delete account
            PreparedStatement ps2 = con.prepareStatement(
                    "DELETE FROM account WHERE card_number=?");
            ps2.setString(1, cardNo);

            return ps2.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
