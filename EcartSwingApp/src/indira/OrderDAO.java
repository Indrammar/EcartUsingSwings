package indira;

import java.sql.*;
import java.util.List;

public class OrderDAO {

    public static int placeOrder(List<CartItem> cart) {
        int orderId = -1;
        String insertOrder = "INSERT INTO orders (total) VALUES (?)";
        String insertItem = "INSERT INTO order_items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);

            double total = 0;
            for (CartItem item : cart) total += item.getTotal();

            try (PreparedStatement psOrder = conn.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                psOrder.setDouble(1, total);
                psOrder.executeUpdate();
                ResultSet rs = psOrder.getGeneratedKeys();
                if (rs.next()) orderId = rs.getInt(1);
            }

            try (PreparedStatement psItem = conn.prepareStatement(insertItem)) {
                for (CartItem item : cart) {
                    psItem.setInt(1, orderId);
                    psItem.setInt(2, item.getProduct().getId());
                    psItem.setInt(3, item.getQuantity());
                    psItem.setDouble(4, item.getProduct().getPrice());
                    psItem.addBatch();
                }
                psItem.executeBatch();
            }

            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orderId;
    }
}
