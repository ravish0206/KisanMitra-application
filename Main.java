package com.kisanmitra;

import com.kisanmitra.ui.AdminMenu;
import com.kisanmitra.ui.CustomerMenu;
import com.kisanmitra.ui.FarmerMenu;
import com.kisanmitra.util.DBConnection;

import java.util.Scanner;

/**
 * KisanMitra – Direct Farm-to-Consumer Platform
 * Main entry point for the console application.
 */
public class Main {

    public static void main(String[] args) {

        printBanner();

        Scanner sc = new Scanner(System.in);

        try {
            // Eagerly test DB connection on startup
            DBConnection.getConnection();
        } catch (Exception e) {
            System.err.println("⚠️  Could not connect to database: " + e.getMessage());
            System.err.println("   Please verify MySQL is running and credentials in DBConnection.java are correct.");
            System.exit(1);
        }

        FarmerMenu   farmerMenu   = new FarmerMenu();
        CustomerMenu customerMenu = new CustomerMenu();
        AdminMenu    adminMenu    = new AdminMenu();

        while (true) {
            System.out.println("\n╔══════════════════════════════════╗");
            System.out.println("║     Welcome to KisanMitra 🌾     ║");
            System.out.println("╠══════════════════════════════════╣");
            System.out.println("║  1. I am a Farmer                ║");
            System.out.println("║  2. I am a Customer              ║");
            System.out.println("║  3. Admin Panel                  ║");
            System.out.println("║  0. Exit                         ║");
            System.out.println("╚══════════════════════════════════╝");
            System.out.print("Select role: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> farmerMenu.show();
                case "2" -> customerMenu.show();
                case "3" -> adminMenu.show();
                case "0" -> {
                    DBConnection.closeConnection();
                    System.out.println("Thank you for using KisanMitra. Goodbye! 🌿");
                    System.exit(0);
                }
                default  -> System.out.println("Please enter 0-3.");
            }
        }
    }

    private static void printBanner() {
        System.out.println("""
                ╔══════════════════════════════════════════════════════════╗
                ║                                                          ║
                ║    ██╗  ██╗██╗███████╗ █████╗ ███╗   ██╗               ║
                ║    ██║ ██╔╝██║██╔════╝██╔══██╗████╗  ██║               ║
                ║    █████╔╝ ██║███████╗███████║██╔██╗ ██║               ║
                ║    ██╔═██╗ ██║╚════██║██╔══██║██║╚██╗██║               ║
                ║    ██║  ██╗██║███████║██║  ██║██║ ╚████║               ║
                ║    ╚═╝  ╚═╝╚═╝╚══════╝╚═╝  ╚═╝╚═╝  ╚═══╝               ║
                ║              ███╗   ███╗██╗████████╗██████╗ █████╗      ║
                ║              ████╗ ████║██║╚══██╔══╝██╔══██╗██╔══██╗   ║
                ║              ██╔████╔██║██║   ██║   ██████╔╝███████║   ║
                ║              ██║╚██╔╝██║██║   ██║   ██╔══██╗██╔══██║   ║
                ║              ██║ ╚═╝ ██║██║   ██║   ██║  ██║██║  ██║   ║
                ║              ╚═╝     ╚═╝╚═╝   ╚═╝   ╚═╝  ╚═╝╚═╝  ╚═╝  ║
                ║                                                          ║
                ║          🌾 Connecting Farmers & Customers 🌾            ║
                ║          Direct. Fair. Transparent.                      ║
                ╚══════════════════════════════════════════════════════════╝
                """);
    }
}
