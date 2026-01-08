import java.sql.*;

public class TransactionDAO {

    public static void deposit(int accId, double amount) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            PreparedStatement ps1 = con.prepareStatement(
                    "UPDATE account SET balance = balance + ? WHERE account_id=?");
            ps1.setDouble(1, amount);
            ps1.setInt(2, accId);
            ps1.executeUpdate();

            PreparedStatement ps2 = con.prepareStatement(
                    "INSERT INTO `transaction`(account_id, txn_type, amount) VALUES (?, 'DEPOSIT', ?)");
            ps2.setInt(1, accId);
            ps2.setDouble(2, amount);
            ps2.executeUpdate();

            con.commit();
            System.out.println("✅ Amount Deposited");

        } catch (Exception e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public static void withdraw(int accId, double amount) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();

            PreparedStatement bal = con.prepareStatement(
                    "SELECT balance FROM account WHERE account_id=?");
            bal.setInt(1, accId);
            ResultSet rs = bal.executeQuery();

            if (rs.next() && rs.getDouble("balance") >= amount) {

                con.setAutoCommit(false);

                PreparedStatement ps1 = con.prepareStatement(
                        "UPDATE account SET balance = balance - ? WHERE account_id=?");
                ps1.setDouble(1, amount);
                ps1.setInt(2, accId);
                ps1.executeUpdate();

                PreparedStatement ps2 = con.prepareStatement(
                        "INSERT INTO `transaction`(account_id, txn_type, amount) VALUES (?, 'WITHDRAW', ?)");
                ps2.setInt(1, accId);
                ps2.setDouble(2, amount);
                ps2.executeUpdate();

                con.commit();
                System.out.println("✅ Withdrawal Successful");

            } else {
                System.out.println("❌ Insufficient Balance");
            }

        } catch (Exception e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public static void miniStatement(int accId) {
        try (Connection con = DBConnection.getConnection()) {

            String sql = "SELECT txn_type, amount, txn_date FROM transaction WHERE account_id=? ORDER BY txn_date DESC";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, accId);

            ResultSet rs = ps.executeQuery();
            System.out.println("Type\tAmount\tDate");
            while (rs.next()) {
                System.out.println(
                        rs.getString("txn_type") + "\t" +
                                rs.getDouble("amount") + "\t" +
                                rs.getTimestamp("txn_date"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
