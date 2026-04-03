import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        while (true) {

            System.out.println("\n=================================================");
            System.out.println("        WELCOME TO SMART CART SYSTEM");
            System.out.println("=================================================");
            System.out.println("1️⃣  Login to your Account");
            System.out.println("2️⃣  Create New Account");
            System.out.println("3️⃣  Exit Application");
            System.out.println("-------------------------------------------------");
            System.out.print("Please select an option (1-3): ");

            if (!sc.hasNextInt()) {
                System.out.println("❌ Invalid input! Please enter a number (1-3).");
                sc.next(); // clear invalid input
                continue;
            }

            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    LoginModule.login();
                    break;

                case 2:
                    LoginModule.register();
                    break;

                case 3:
                    System.out.println("\n👋 Thank you for using Smart Cart System!");
                    System.exit(0);
                    break;

                default:
                    System.out.println("❌ Invalid Choice! Please select 1, 2, or 3.");
            }
        }
    }
}