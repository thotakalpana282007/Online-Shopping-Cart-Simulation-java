import java.util.Scanner;

public class AdminModule {

    static Scanner sc = new Scanner(System.in);

    public static void adminDashboard() {
        while (true) {
            System.out.println("\n============== ADMIN DASHBOARD ==============");
            System.out.println("1️⃣  Add Product");
            System.out.println("2️⃣  Update Product");
            System.out.println("3️⃣  Delete Product");
            System.out.println("4️⃣  View Products");
            System.out.println("5️⃣  View All Orders");
            System.out.println("6️⃣  Update Order Status");   // ✅ NEW
            System.out.println("7️⃣  Logout");                // ✅ shifted
            System.out.println("--------------------------------------------");
            System.out.print("Select option (1-7): ");        // ✅ updated

            if (!sc.hasNextInt()) {
                System.out.println("❌ Invalid input! Enter a number (1-7).");
                sc.next();
                continue;
            }

            int choice = sc.nextInt();
            switch (choice) {
                case 1 -> ProductService.addProduct();
                case 2 -> ProductService.updateProduct();
                case 3 -> ProductService.deleteProduct();
                case 4 -> ProductService.viewProducts();
                case 5 -> OrderService.orderHistory("ADMIN");
                case 6 -> OrderService.updateOrderStatus();   // ✅ NEW
                case 7 -> {                                   // ✅ shifted from 6
                    System.out.println("👋 Logging out of Admin Dashboard...");
                    return;
                }
                default -> System.out.println("❌ Invalid choice! Please select 1-7.");
            }
        }
    }
}