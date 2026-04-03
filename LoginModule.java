import java.sql.*;
import java.util.Scanner;

public class LoginModule {

    static Scanner sc = new Scanner(System.in);

    // ================= LOGIN =================
    public static void login() {

        try (Connection con = DBConnection.getConnection()) {
        	sc.nextLine();
            System.out.print("👤 Enter Username: ");
            String username = sc.nextLine();

            System.out.print("🔐 Enter Password: ");
            String password = sc.nextLine();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT role FROM users WHERE BINARY username=? AND BINARY password=?");

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String role = rs.getString("role");

                System.out.println("✅ Login Successful!");

                if (role.equalsIgnoreCase("ADMIN")) {
                    AdminModule.adminDashboard();
                } else {
                    UserModule.userDashboard(username);
                }

            } else {
                System.out.println("❌ Invalid Username or Password!");
            }

        } catch (Exception e) {
            System.out.println("⚠ Login Error!");
        }
    }

    // ================= REGISTER =================
    public static void register() {

        try (Connection con = DBConnection.getConnection()) {

            sc.nextLine();
            System.out.print("👤 Choose Username: ");
            String username = sc.nextLine();

            System.out.print("🔐 Choose Password: ");
            String password = sc.nextLine();

            PreparedStatement check =
                    con.prepareStatement("SELECT * FROM users WHERE username=?");

            check.setString(1, username);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                System.out.println("❌ Username already exists!");
                return;
            }

            PreparedStatement insert =
                    con.prepareStatement("INSERT INTO users(username,password,role) VALUES(?,?,?)");

            insert.setString(1, username);
            insert.setString(2, password);
            insert.setString(3, "USER");

            insert.executeUpdate();

            System.out.println("✅ Account Created Successfully!");

        } catch (Exception e) {
            System.out.println("⚠ Registration Error!");
        }
    }
}