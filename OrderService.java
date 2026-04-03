import java.sql.*;
import java.util.Scanner;

public class OrderService {

    static Scanner sc = new Scanner(System.in);

    // ================= PLACE ORDER =================
    public static void placeOrder(String username) {
        try (Connection con = DBConnection.getConnection()) {

            // 1️⃣ Display cart items
            PreparedStatement ps = con.prepareStatement(
                    "SELECT c.product_id, p.name, p.price, c.quantity, p.stock " +
                    "FROM cart c JOIN products p ON c.product_id=p.product_id WHERE c.username=?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            boolean empty = true;
            System.out.println("\n============= YOUR CART =============");
            while (rs.next()) {
                empty = false;
                double subtotal = rs.getDouble("price") * rs.getInt("quantity");
                System.out.println("Product ID: " + rs.getInt("product_id") +
                        " | " + rs.getString("name") +
                        " | Qty in cart: " + rs.getInt("quantity") +
                        " | Price: ₹" + rs.getDouble("price") +
                        " | Stock: " + rs.getInt("stock") +
                        " | Subtotal: ₹" + subtotal);
            }

            if (empty) {
                System.out.println("❌ Your cart is empty. Cannot place order.");
                return;
            }

            System.out.println("======================================");
            System.out.println("1. Order Single Item");
            System.out.println("2. Order All Items");
            System.out.print("Choose option: ");
            int option = sc.nextInt();

            double total = 0;
            int selectedProductId = -1;
            int orderQuantity = 0;

            if (option == 1) {
                System.out.print("Enter Product ID to order: ");
                selectedProductId = sc.nextInt();
                System.out.print("Enter quantity to order: ");
                orderQuantity = sc.nextInt();

                PreparedStatement single = con.prepareStatement(
                        "SELECT c.quantity, p.price, p.stock FROM cart c JOIN products p " +
                        "ON c.product_id=p.product_id WHERE c.username=? AND c.product_id=?");
                single.setString(1, username);
                single.setInt(2, selectedProductId);
                ResultSet rs2 = single.executeQuery();

                if (rs2.next()) {
                    int available = rs2.getInt("quantity");
                    int stock     = rs2.getInt("stock");
                    double price  = rs2.getDouble("price");

                    if (orderQuantity > available) {
                        System.out.println("❌ You only have " + available + " in your cart.");
                        return;
                    }
                    if (orderQuantity > stock) {
                        System.out.println("❌ Stock insufficient. Only " + stock + " available.");
                        return;
                    }

                    total = price * orderQuantity;

                } else {
                    System.out.println("❌ Product not found in your cart.");
                    return;
                }

            } else if (option == 2) {
                PreparedStatement totalPs = con.prepareStatement(
                        "SELECT SUM(p.price*c.quantity) AS total FROM cart c JOIN products p " +
                                "ON c.product_id=p.product_id WHERE c.username=?");
                totalPs.setString(1, username);
                ResultSet totalRs = totalPs.executeQuery();
                if (totalRs.next()) total = totalRs.getDouble("total");
            } else {
                System.out.println("❌ Invalid option.");
                return;
            }

            System.out.println("Total Amount: ₹" + total);
            sc.nextLine();

            // ✅ Phone validation — retries until valid
            String phone;
            while (true) {
                System.out.print("Enter Phone Number: ");
                phone = sc.nextLine();
                if (phone.matches("\\d{10}")) {
                    break;
                }
                System.out.println("❌ Invalid phone number! Please enter exactly 10 digits (numbers only).");
            }

            // ✅ Address validation — retries until valid
            String address;
            while (true) {
                System.out.print("Enter Delivery Address: ");
                address = sc.nextLine().trim();
                if (address.length() < 10) {
                    System.out.println("❌ Address too short! Minimum 10 characters required.");
                } else {
                    break; // ✅ valid
                }
            }

            // ✅ Payment mode validation — retries until valid
            String paymentMode;
            while (true) {
                System.out.print("Enter Payment Mode (Cash/Card/UPI/NetBanking): ");
                paymentMode = sc.nextLine().trim();
                if (paymentMode.equalsIgnoreCase("Cash")       ||
                    paymentMode.equalsIgnoreCase("Card")       ||
                    paymentMode.equalsIgnoreCase("UPI")        ||
                    paymentMode.equalsIgnoreCase("NetBanking")) {
                    break;
                }
                System.out.println("❌ Invalid payment mode! Please enter Cash, Card, UPI, or NetBanking.");
            }

            System.out.print("Confirm Order? (yes/no): ");
            String confirm = sc.nextLine();
            if (!confirm.equalsIgnoreCase("yes")) {
                System.out.println("❌ Order Cancelled.");
                return;
            }

            // 2️⃣ Insert into orders table
            PreparedStatement insertOrder = con.prepareStatement(
                    "INSERT INTO orders(username, phone_number, address, total_amount, " +
                    "delivery_status, order_status, payment_mode, order_date) " +
                    "VALUES(?,?,?,?,'Pending','PLACED',?,NOW())",
                    Statement.RETURN_GENERATED_KEYS);
            insertOrder.setString(1, username);
            insertOrder.setString(2, phone);
            insertOrder.setString(3, address);
            insertOrder.setDouble(4, total);
            insertOrder.setString(5, paymentMode);
            insertOrder.executeUpdate();

            ResultSet generatedKeys = insertOrder.getGeneratedKeys();
            int orderId = -1;
            if (generatedKeys.next()) orderId = generatedKeys.getInt(1);

            // 3️⃣ Insert into order_details WITH snapshot + update stock
            PreparedStatement cartItems;
            if (option == 1) {
                cartItems = con.prepareStatement(
                        "SELECT c.product_id, p.name, c.quantity, p.price, p.stock " +
                        "FROM cart c JOIN products p " +
                        "ON c.product_id=p.product_id WHERE c.username=? AND c.product_id=?");
                cartItems.setString(1, username);
                cartItems.setInt(2, selectedProductId);
            } else {
                cartItems = con.prepareStatement(
                        "SELECT c.product_id, p.name, c.quantity, p.price, p.stock " +
                        "FROM cart c JOIN products p " +
                        "ON c.product_id=p.product_id WHERE c.username=?");
                cartItems.setString(1, username);
            }

            rs.close(); // ✅ KEY FIX — close first ResultSet before opening second
            ResultSet rsCart = cartItems.executeQuery();

            PreparedStatement insertDetail = con.prepareStatement(
                    "INSERT INTO order_details(order_id, product_id, product_name, quantity, price) " +
                    "VALUES(?,?,?,?,?)");
            PreparedStatement updateStock = con.prepareStatement(
                    "UPDATE products SET stock = stock - ? WHERE product_id=?");

            while (rsCart.next()) {
                int productId    = rsCart.getInt("product_id");
                String prodName  = rsCart.getString("name");      // ✅ snapshot
                int qtyToInsert  = option == 1 ? orderQuantity : rsCart.getInt("quantity");
                double price     = rsCart.getDouble("price");

                insertDetail.setInt(1, orderId);
                insertDetail.setInt(2, productId);
                insertDetail.setString(3, prodName);
                insertDetail.setInt(4, qtyToInsert);
                insertDetail.setDouble(5, price);
                insertDetail.executeUpdate();

                updateStock.setInt(1, qtyToInsert);
                updateStock.setInt(2, productId);
                updateStock.executeUpdate();
            }

            // 4️⃣ Clear cart
            PreparedStatement deleteCart;
            if (option == 1) {
                deleteCart = con.prepareStatement(
                        "DELETE FROM cart WHERE username=? AND product_id=?");
                deleteCart.setString(1, username);
                deleteCart.setInt(2, selectedProductId);
            } else {
                deleteCart = con.prepareStatement("DELETE FROM cart WHERE username=?");
                deleteCart.setString(1, username);
            }
            deleteCart.executeUpdate();

            System.out.println("✅ Order Placed Successfully! Order ID: " + orderId);

        } catch (Exception e) {
            System.out.println("⚠ Order Failed: " + e.getMessage());
        }
    }

    // ================= ORDER HISTORY =================
    public static void orderHistory(String username) {
        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement ps;
            if (username.equalsIgnoreCase("ADMIN")) {
                ps = con.prepareStatement("SELECT * FROM orders ORDER BY order_id DESC");
            } else {
                ps = con.prepareStatement(
                        "SELECT * FROM orders WHERE username=? ORDER BY order_id DESC");
                ps.setString(1, username);
            }

            ResultSet rs = ps.executeQuery();
            System.out.println("\n----------- ORDER HISTORY -----------");
            boolean empty = true;

            while (rs.next()) {
                empty = false;
                int orderId = rs.getInt("order_id");

                System.out.println("Order ID     : " + orderId);
                System.out.println("User         : " + rs.getString("username"));
                System.out.println("Total        : ₹" + rs.getDouble("total_amount"));
                System.out.println("Phone        : " + rs.getString("phone_number"));
                System.out.println("Address      : " + rs.getString("address"));
                System.out.println("Order Date   : " + rs.getString("order_date"));
                System.out.println("Payment Mode : " + rs.getString("payment_mode"));
                System.out.println("Delivery     : " + rs.getString("delivery_status"));
                System.out.println("Order Status : " + rs.getString("order_status"));

                // ✅ Reads from snapshot — works even if product deleted
                PreparedStatement detailPs = con.prepareStatement(
                        "SELECT product_name, quantity, price FROM order_details WHERE order_id=?");
                detailPs.setInt(1, orderId);
                ResultSet rsDetails = detailPs.executeQuery();

                System.out.println("Items:");
                while (rsDetails.next()) {
                    System.out.println("  - " + rsDetails.getString("product_name") +
                            " | Qty: " + rsDetails.getInt("quantity") +
                            " | Price: ₹" + rsDetails.getDouble("price"));
                }
                System.out.println("------------------------------------");
            }

            if (empty) System.out.println("❌ No orders found.");

        } catch (Exception e) {
            System.out.println("⚠ Unable to fetch history: " + e.getMessage());
        }
    }

    // ================= CANCEL ORDER =================
    public static void cancelOrder(String username) {
        try (Connection con = DBConnection.getConnection()) {

            // Show cancellable orders
            PreparedStatement showPs = con.prepareStatement(
                    "SELECT order_id, total_amount, order_date, order_status " +
                    "FROM orders WHERE username=? " +
                    "AND order_status NOT IN ('DELIVERED','CANCELLED') " +
                    "ORDER BY order_id DESC");
            showPs.setString(1, username);
            ResultSet showRs = showPs.executeQuery();

            System.out.println("\n------- CANCELLABLE ORDERS -------");
            boolean hasCancellable = false;
            while (showRs.next()) {
                hasCancellable = true;
                System.out.println("Order ID : " + showRs.getInt("order_id") +
                        " | Total: ₹" + showRs.getDouble("total_amount") +
                        " | Date: " + showRs.getString("order_date") +
                        " | Status: " + showRs.getString("order_status"));
            }

            if (!hasCancellable) {
                System.out.println("❌ No orders available to cancel.");
                return;
            }

            System.out.println("----------------------------------");
            System.out.print("Enter Order ID to cancel: ");
            int orderId = sc.nextInt();
            sc.nextLine();

            // Fetch and validate order
            PreparedStatement fetchPs = con.prepareStatement(
                    "SELECT username, order_status FROM orders WHERE order_id=?");
            fetchPs.setInt(1, orderId);
            ResultSet fetchRs = fetchPs.executeQuery();

            if (!fetchRs.next()) {
                System.out.println("❌ Order not found.");
                return;
            }

            if (!fetchRs.getString("username").equals(username)) {
                System.out.println("❌ Unauthorized! This order does not belong to you.");
                return;
            }

            String status = fetchRs.getString("order_status");

            if (status.equals("SHIPPED") || status.equals("DELIVERED")) {
                System.out.println("❌ Cannot cancel — order is already " + status + ".");
                return;
            }
            if (status.equals("CANCELLED")) {
                System.out.println("⚠ This order is already cancelled.");
                return;
            }

            System.out.print("Are you sure you want to cancel Order #" + orderId + "? (yes/no): ");
            String confirm = sc.nextLine();
            if (!confirm.equalsIgnoreCase("yes")) {
                System.out.println("↩ Cancellation aborted.");
                return;
            }

            // ✅ Cancel order
            PreparedStatement cancelPs = con.prepareStatement(
                    "UPDATE orders SET order_status='CANCELLED', delivery_status='CANCELLED' WHERE order_id=?");
            cancelPs.setInt(1, orderId);
            cancelPs.executeUpdate();

            // ✅ Restore stock
            PreparedStatement itemsPs = con.prepareStatement(
                    "SELECT product_id, quantity FROM order_details WHERE order_id=?");
            itemsPs.setInt(1, orderId);
            ResultSet itemsRs = itemsPs.executeQuery();

            PreparedStatement restorePs = con.prepareStatement(
                    "UPDATE products SET stock = stock + ? WHERE product_id=?");

            while (itemsRs.next()) {
                restorePs.setInt(1, itemsRs.getInt("quantity"));
                restorePs.setInt(2, itemsRs.getInt("product_id"));
                restorePs.executeUpdate();
            }

            System.out.println("✅ Order #" + orderId + " cancelled successfully! Stock restored.");

        } catch (Exception e) {
            System.out.println("⚠ Cancellation failed: " + e.getMessage());
        }
    }

    // ================= UPDATE ORDER STATUS (ADMIN) =================
    public static void updateOrderStatus() {
        try (Connection con = DBConnection.getConnection()) {

            // Show all active orders
            PreparedStatement showPs = con.prepareStatement(
                    "SELECT order_id, username, total_amount, order_status, order_date " +
                    "FROM orders " +
                    "WHERE order_status NOT IN ('DELIVERED','CANCELLED') " +
                    "ORDER BY order_id ASC");
            ResultSet showRs = showPs.executeQuery();

            System.out.println("\n------- ACTIVE ORDERS -------");
            boolean hasOrders = false;
            while (showRs.next()) {
                hasOrders = true;
                System.out.println("Order ID : " + showRs.getInt("order_id") +
                        " | User: "   + showRs.getString("username") +
                        " | Total: ₹" + showRs.getDouble("total_amount") +
                        " | Status: " + showRs.getString("order_status") +
                        " | Date: "   + showRs.getString("order_date"));
            }

            if (!hasOrders) {
                System.out.println("✅ No active orders to update.");
                return;
            }

            System.out.println("-----------------------------");
            System.out.print("Enter Order ID to update: ");
            int orderId = sc.nextInt();
            sc.nextLine();

            // Fetch current status
            PreparedStatement fetchPs = con.prepareStatement(
                    "SELECT order_status FROM orders WHERE order_id=?");
            fetchPs.setInt(1, orderId);
            ResultSet fetchRs = fetchPs.executeQuery();

            if (!fetchRs.next()) {
                System.out.println("❌ Order not found.");
                return;
            }

            String currentStatus = fetchRs.getString("order_status");
            String nextStatus;

            // ✅ Determine next status automatically
            switch (currentStatus) {
                case "PLACED"     -> nextStatus = "PROCESSING";
                case "PROCESSING" -> nextStatus = "SHIPPED";
                case "SHIPPED"    -> nextStatus = "DELIVERED";
                default -> {
                    System.out.println("⚠ Order is already " + currentStatus + ". Cannot update.");
                    return;
                }
            }

            System.out.println("Current Status : " + currentStatus);
            System.out.println("New Status     : " + nextStatus);
            System.out.print("Confirm update? (yes/no): ");
            String confirm = sc.nextLine();

            if (!confirm.equalsIgnoreCase("yes")) {
                System.out.println("↩ Update cancelled.");
                return;
            }

            // ✅ Update both order_status and delivery_status together
            PreparedStatement updatePs = con.prepareStatement(
                    "UPDATE orders SET order_status=?, delivery_status=? WHERE order_id=?");
            updatePs.setString(1, nextStatus);
            updatePs.setString(2, nextStatus);
            updatePs.setInt(3, orderId);
            updatePs.executeUpdate();

            System.out.println("✅ Order #" + orderId + " updated: "
                    + currentStatus + " → " + nextStatus);

        } catch (Exception e) {
            System.out.println("⚠ Update failed: " + e.getMessage());
        }
    }
}