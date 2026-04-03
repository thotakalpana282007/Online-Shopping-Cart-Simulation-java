import java.sql.*;
import java.util.Scanner;

public class CartService {

    static Scanner sc = new Scanner(System.in);

    // ================= ADD TO CART =================
    public static void addToCart(String username) {
        try (Connection con = DBConnection.getConnection()) {

            System.out.print("🆔 Enter Product ID: ");
            int productId = sc.nextInt();
            System.out.print("📦 Enter Quantity: ");
            int quantity = sc.nextInt();

            // Check product exists and stock
            PreparedStatement checkProduct = con.prepareStatement(
                    "SELECT stock FROM products WHERE product_id=?");
            checkProduct.setInt(1, productId);
            ResultSet pr = checkProduct.executeQuery();

            if (!pr.next()) {
                System.out.println("❌ Product does not exist.");
                return;
            }

            int stock = pr.getInt("stock");
            if (quantity > stock) {
                System.out.println("❌ Not enough stock available.");
                return;
            }

            // Check if already in cart
            PreparedStatement checkCart = con.prepareStatement(
                    "SELECT quantity FROM cart WHERE username=? AND product_id=?");
            checkCart.setString(1, username);
            checkCart.setInt(2, productId);
            ResultSet cr = checkCart.executeQuery();

            if (cr.next()) {
                int existingQty = cr.getInt("quantity");
                int newQty = existingQty + quantity;

                if (newQty > stock) {
                    System.out.println("❌ Cannot exceed available stock.");
                    return;
                }

                PreparedStatement update = con.prepareStatement(
                        "UPDATE cart SET quantity=? WHERE username=? AND product_id=?");
                update.setInt(1, newQty);
                update.setString(2, username);
                update.setInt(3, productId);
                update.executeUpdate();

                System.out.println("✅ Cart quantity updated.");
            } else {
                PreparedStatement insert = con.prepareStatement(
                        "INSERT INTO cart(username, product_id, quantity) VALUES(?,?,?)");
                insert.setString(1, username);
                insert.setInt(2, productId);
                insert.setInt(3, quantity);
                insert.executeUpdate();

                System.out.println("✅ Product added to cart.");
            }

        } catch (SQLException e) {
            System.out.println("⚠ Error adding to cart: " + e.getMessage());
        }
    }

    // ================= VIEW CART =================
    public static void viewCart(String username) {
        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement ps = con.prepareStatement(
                    "SELECT p.product_id, p.name, p.price, c.quantity " +
                    "FROM cart c JOIN products p ON c.product_id=p.product_id " +
                    "WHERE c.username=?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            boolean empty = true;
            double total = 0;

            System.out.println("\n============== YOUR CART ==============");

            while (rs.next()) {
                empty = false;
                double sub = rs.getDouble("price") * rs.getInt("quantity");
                total += sub;

                System.out.println("🆔 ID: " + rs.getInt("product_id"));
                System.out.println("📦 " + rs.getString("name"));
                System.out.println("💰 Price: ₹" + rs.getDouble("price"));
                System.out.println("📦 Quantity: " + rs.getInt("quantity"));
                System.out.println("Subtotal: ₹" + sub);
                System.out.println("--------------------------------------");
            }

            if (empty) {
                System.out.println("❌ Cart is empty.");
            } else {
                System.out.println("Total Amount: ₹" + total);
            }

        } catch (SQLException e) {
            System.out.println("⚠ Error viewing cart: " + e.getMessage());
        }
    }

    // ================= UPDATE CART =================
    public static void updateCart(String username) {
        try (Connection con = DBConnection.getConnection()) {

            System.out.print("🆔 Enter Product ID to update: ");
            int productId = sc.nextInt();

            PreparedStatement check = con.prepareStatement(
                    "SELECT quantity FROM cart WHERE username=? AND product_id=?");
            check.setString(1, username);
            check.setInt(2, productId);
            ResultSet rs = check.executeQuery();

            if (!rs.next()) {
                System.out.println("❌ Product not found in your cart.");
                return;
            }

            System.out.print("📦 Enter new quantity: ");
            int newQty = sc.nextInt();

            PreparedStatement checkStock = con.prepareStatement(
                    "SELECT stock FROM products WHERE product_id=?");
            checkStock.setInt(1, productId);
            ResultSet stockRs = checkStock.executeQuery();
            if (!stockRs.next()) return;
            int stock = stockRs.getInt("stock");

            if (newQty > stock) {
                System.out.println("❌ Cannot exceed available stock.");
                return;
            }

            PreparedStatement update = con.prepareStatement(
                    "UPDATE cart SET quantity=? WHERE username=? AND product_id=?");
            update.setInt(1, newQty);
            update.setString(2, username);
            update.setInt(3, productId);
            update.executeUpdate();

            System.out.println("✅ Cart updated successfully.");

        } catch (SQLException e) {
            System.out.println("⚠ Error updating cart: " + e.getMessage());
        }
    }

    // ================= REMOVE ITEM =================
    public static void removeItem(String username) {
        try (Connection con = DBConnection.getConnection()) {

            System.out.print("🆔 Enter Product ID to remove: ");
            int productId = sc.nextInt();

            PreparedStatement check = con.prepareStatement(
                    "SELECT * FROM cart WHERE username=? AND product_id=?");
            check.setString(1, username);
            check.setInt(2, productId);
            ResultSet rs = check.executeQuery();

            if (!rs.next()) {
                System.out.println("❌ Product not found in your cart.");
                return;
            }

            PreparedStatement delete = con.prepareStatement(
                    "DELETE FROM cart WHERE username=? AND product_id=?");
            delete.setString(1, username);
            delete.setInt(2, productId);
            delete.executeUpdate();

            System.out.println("✅ Item removed successfully.");

        } catch (SQLException e) {
            System.out.println("⚠ Error removing item: " + e.getMessage());
        }
    }
}