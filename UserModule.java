import java.util.Scanner;

public class UserModule {

    static Scanner sc = new Scanner(System.in);

    public static void userDashboard(String username) {

        while (true) {

            System.out.println("\n=================================================");
            System.out.println("              USER DASHBOARD");
            System.out.println("=================================================");
            System.out.println("   🎉  Welcome to SMART CART SYSTEM  🎉  ");
            System.out.println("   👤  Hello, " + username.toUpperCase() + "!");
            System.out.println("   🛒  Enjoy shopping with us!");
            System.out.println("=================================================\n");
            System.out.println("1️⃣  View All Products");
            System.out.println("2️⃣  🔍 Search Product by Name");
            System.out.println("3️⃣  Add Product to Cart");
            System.out.println("4️⃣  View My Cart");
            System.out.println("5️⃣  Update Cart Quantity / Remove Item");
            System.out.println("6️⃣  Place Order");
            System.out.println("7️⃣  View Order History");
            System.out.println("8️⃣  Cancel Order");          // ✅ NEW
            System.out.println("9️⃣  Logout");
            System.out.println("-------------------------------------------------");
            System.out.print("Please select an option (1-9): ");

            if (!sc.hasNextInt()) {
                System.out.println("❌ Invalid input! Please enter a number (1-9).");
                sc.next();
                continue;
            }

            int choice = sc.nextInt();

            switch (choice) {

                case 1:
                    ProductService.viewProducts();
                    break;

                case 2:
                    sc.nextLine();
                    System.out.print("🔍 Enter product name to search: ");
                    String name = sc.nextLine();
                    ProductService.searchProductByName(name);
                    break;

                case 3:
                    CartService.addToCart(username);
                    break;

                case 4:
                    CartService.viewCart(username);
                    break;

                case 5:
                    moduleUpdateRemoveCart(username);
                    break;

                case 6:
                    OrderService.placeOrder(username);
                    break;

                case 7:
                    OrderService.orderHistory(username);
                    break;

                case 8:                                        // ✅ NEW
                    OrderService.cancelOrder(username);
                    break;

                case 9:                                        // ✅ shifted from 8
                    System.out.println("👋 Logging out...");
                    return;

                default:
                    System.out.println("❌ Invalid choice! Please select between 1-9.");
            }
        }
    }

    // ================= CART UPDATE / REMOVE SUB-MODULE =================
    private static void moduleUpdateRemoveCart(String username) {

        while (true) {
            System.out.println("\n===== UPDATE / REMOVE CART ITEMS =====");
            System.out.println("1️⃣  Update Quantity");
            System.out.println("2️⃣  Remove Item");
            System.out.println("3️⃣  Back");
            System.out.print("Enter choice: ");

            if (!sc.hasNextInt()) {
                System.out.println("❌ Invalid input!");
                sc.next();
                continue;
            }

            int choice = sc.nextInt();

            switch (choice) {
                case 1 -> CartService.updateCart(username);
                case 2 -> CartService.removeItem(username);
                case 3 -> { return; }
                default -> System.out.println("❌ Invalid choice!");
            }
        }
    }
}