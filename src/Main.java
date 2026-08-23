
import architecture_a.ArchitectureARunner;
import architecture_b.ArchitectureBRunner;
import architecture_c.ArchitectureCRunner;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=========================================================");
        System.out.println("  DISTRIBUTED SYSTEMS: ASSIGNMENT 01 (MULTITHREADING)   ");
        System.out.println("=========================================================");
        System.out.println("Select an Architecture to run:");
        System.out.println("  [1] Architecture (A): Thread-per-Request (Checkout)");
        System.out.println("  [2] Architecture (B): Thread-per-Connection (Chat)");
        System.out.println("  [3] Architecture (C): Thread-per-Object (Tic-Tac-Toe)");
        System.out.println("  [4] Run ALL Simulations sequentially");
        System.out.print("Enter choice (1-4): ");

        String choice = scanner.hasNextLine() ? scanner.nextLine().trim() : "4";

        switch (choice) {
            case "1":
                ArchitectureARunner.runDemo();
                break;
            case "2":
                ArchitectureBRunner.runDemo();
                break;
            case "3":
                ArchitectureCRunner.runDemo();
                break;
            case "4":
            default:
                ArchitectureARunner.runDemo();
                ArchitectureBRunner.runDemo();
                ArchitectureCRunner.runDemo();
                break;
        }

        System.out.println("=========================================================");
        System.out.println("       ALL DEMONSTRATIONS COMPLETED SUCCESSFULLY!        ");
        System.out.println("=========================================================");
    }
}
