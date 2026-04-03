import java.sql.*;
import java.util.Scanner;

public class ProductService {

    static Scanner sc = new Scanner(System.in);

    // ================= VIEW PRODUCTS =================
    public static void viewProducts() {
        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement ps = con.prepareStatement("SELECT * FROM products");
            ResultSet rs = ps.executeQuery();

            System.out.println("\n=============== AVAILABLE PRODUCTS ===============");

            boolean empty = true;

            while (rs.next()) {
                empty = false;
                System.out.println(
                        "ID: " + rs.getInt("product_id") +
                        " | Name: " + rs.getString("name") +
                        " | Price: ₹" + rs.getDouble("price") +
                        " | Stock: " + rs.getInt("stock"));
            }

            if (empty) System.out.println("❌ No products available.");

        } catch (SQLException e) {
            System.out.println("⚠ Error fetching products: " + e.getMessage());
        }
    }

    // ================= SEARCH PRODUCT =================
    public static void searchProductByName(String name) {
        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM products WHERE name LIKE ?");
            ps.setString(1, "%" + name + "%");
            ResultSet rs = ps.executeQuery();

            System.out.println("\n=============== SEARCH RESULTS ===============");

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println("🆔 ID: " + rs.getInt("product_id") +
                        " | Name: " + rs.getString("name") +
                        " | Price: ₹" + rs.getDouble("price") +
                        " | Stock: " + rs.getInt("stock"));
            }

            if (!found) System.out.println("❌ No product found with that name.");

        } catch (SQLException e) {
            System.out.println("⚠ Error searching product: " + e.getMessage());
        }
    }

    // ================= ADD PRODUCT =================
    public static void addProduct() {
        try (Connection con = DBConnection.getConnection()) {

            sc.nextLine();
            System.out.print("📦 Enter Product Name: ");
            String name = sc.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("❌ Product name cannot be empty.");
                return;
            }

            PreparedStatement check = con.prepareStatement("SELECT * FROM products WHERE name=?");
            check.setString(1, name);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                System.out.println("⚠ Product already exists!");
                return;
            }

            System.out.print("💰 Enter Price: ");
            double price = sc.nextDouble();
            System.out.print("📊 Enter Stock: ");
            int stock = sc.nextInt();

            PreparedStatement insert = con.prepareStatement(
                    "INSERT INTO products(name, price, stock) VALUES(?,?,?)");
            insert.setString(1, name);
            insert.setDouble(2, price);
            insert.setInt(3, stock);
            insert.executeUpdate();

            System.out.println("✅ Product added successfully.");

        } catch (SQLException e) {
            System.out.println("⚠ Error adding product: " + e.getMessage());
        }
    }

    // ================= UPDATE PRODUCT =================
    public static void updateProduct() {
        try (Connection con = DBConnection.getConnection()) {

            System.out.print("🆔 Enter Product ID to update: ");
            int productId = sc.nextInt();

            PreparedStatement check = con.prepareStatement("SELECT * FROM products WHERE product_id=?");
            check.setInt(1, productId);
            ResultSet rs = check.executeQuery();

            if (!rs.next()) {
                System.out.println("❌ Product not found.");
                return;
            }

            System.out.print("💰 Enter New Price: ");
            double price = sc.nextDouble();
            System.out.print("📊 Enter New Stock: ");
            int stock = sc.nextInt();

            PreparedStatement update = con.prepareStatement(
                    "UPDATE products SET price=?, stock=? WHERE product_id=?");
            update.setDouble(1, price);
            update.setInt(2, stock);
            update.setInt(3, productId);
            update.executeUpdate();

            System.out.println("✅ Product updated successfully.");

        } catch (SQLException e) {
            System.out.println("⚠ Error updating product: " + e.getMessage());
        }
    }

    // ================= DELETE PRODUCT =================
    public static void deleteProduct() {
        try (Connection con = DBConnection.getConnection()) {

            System.out.print("🆔 Enter Product ID to delete: ");
            int productId = sc.nextInt();

            PreparedStatement check = con.prepareStatement("SELECT * FROM products WHERE product_id=?");
            check.setInt(1, productId);
            ResultSet rs = check.executeQuery();

            if (!rs.next()) {
                System.out.println("❌ Product not found.");
                return;
            }

            PreparedStatement delete = con.prepareStatement("DELETE FROM products WHERE product_id=?");
            delete.setInt(1, productId);
            delete.executeUpdate();

            System.out.println("✅ Product deleted successfully.");

        } catch (SQLException e) {
            System.out.println("⚠ Error deleting product: " + e.getMessage());
        }
    }
}