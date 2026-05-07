import java.sql.*;

public class TransactionDemo {

    private static String URL = "jdbc:mysql://localhost:3306/demo_db";
    private static String USER = "root";
    private static String PASSWORD = "8513097807hasnain";

    public static void main(String[] args) {

        Connection conn = null;

        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);

            conn.setAutoCommit(false); // Start transaction

            System.out.println("Connected to database");

            int orderID = insertOrder(conn, 101, "Alex", 2000);

            insertOrderItem(conn, orderID, "laptop01", 1, 2000);

            conn.commit(); // Save permanently
            System.out.println("Transaction committed");

        } catch (Exception e) {

            try {
                if (conn != null) {
                    conn.rollback(); // 🔥 Undo all queries
                    System.out.println("Transaction rolled back");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            e.printStackTrace();

        } finally {

            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private static void insertOrderItem(Connection conn, int orderID,
                                        String product_name,
                                        int quantity,
                                        int price) {

        String sql = "INSERT INTO order_items(order_id, product_name, quantity, price) VALUES (?, ?, ?, ?)";

        try (PreparedStatement psmt = conn.prepareStatement(sql)) {

            psmt.setInt(1, orderID);
            psmt.setString(2, product_name);
            psmt.setInt(3, quantity);
            psmt.setInt(4, price);

            int rows = psmt.executeUpdate();

            System.out.println("Inserted into order_item: " + rows);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static int insertOrder(Connection conn,
                                   int customerId,
                                   String customerName,
                                   int amount) {

        String sql = "INSERT INTO orders(user_id, customer_name, total_amount) VALUES (?, ?, ?)";

        try (PreparedStatement psmt =
                     conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            psmt.setInt(1, customerId);
            psmt.setString(2, customerName);
            psmt.setDouble(3, amount);

            int rows = psmt.executeUpdate();

            System.out.println("Inserted into orders: " + rows);

            ResultSet rs = psmt.getGeneratedKeys();

            if (rs.next()) {
                int orderID = rs.getInt(1);

                System.out.println("Order ID: " + orderID);

                return orderID;
            } else {
                throw new SQLException("Order ID not generated");
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}