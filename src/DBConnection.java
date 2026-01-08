import java.sql.*;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "Deepi@14";

    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection con = DriverManager.getConnection(URL, USER, PASSWORD);

        try (Statement s = con.createStatement()) {
            s.executeUpdate("CREATE DATABASE IF NOT EXISTS atm_db");
            s.executeUpdate("USE atm_db");

            s.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS account (
                            account_id INT AUTO_INCREMENT PRIMARY KEY,
                            name VARCHAR(100),
                            card_number VARCHAR(50) UNIQUE,
                            pin INT,
                            balance DOUBLE DEFAULT 0
                        )
                    """);

            s.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS transaction (
                            txn_id INT AUTO_INCREMENT PRIMARY KEY,
                            account_id INT,
                            txn_type VARCHAR(20),
                            amount DOUBLE,
                            txn_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            FOREIGN KEY (account_id)
                            REFERENCES account(account_id)
                        )
                    """);
        }

        con.setCatalog("atm_db");
        return con;
    }
}
