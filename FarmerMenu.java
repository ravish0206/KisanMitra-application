package com.kisanmitra.ui;

import com.kisanmitra.model.Farmer;
import com.kisanmitra.model.Order;
import com.kisanmitra.model.Product;
import com.kisanmitra.service.FarmerService;
import com.kisanmitra.service.OrderService;
import com.kisanmitra.service.ProductService;

import java.util.List;
import java.util.Scanner;

public class FarmerMenu {

    private final Scanner        sc             = new Scanner(System.in);
    private final FarmerService  farmerService  = new FarmerService();
    private final ProductService productService = new ProductService();
    private final OrderService   orderService   = new OrderService();

    public void show() {
        while (true) {
            System.out.println("\n╔══════════════════════════════╗");
            System.out.println("║        FARMER PORTAL         ║");
            System.out.println("╠══════════════════════════════╣");
            System.out.println("║  1. Register                 ║");
            System.out.println("║  2. Login                    ║");
            System.out.println("║  0. Back                     ║");
            System.out.println("╚══════════════════════════════╝");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> registerFarmer();
                case "2" -> { Farmer f = loginFarmer(); if (f != null) farmerDashboard(f); }
                case "0" -> { return; }
                default  -> System.out.println("Invalid option.");
            }
        }
    }

    private void registerFarmer() {
        System.out.println("\n-- Farmer Registration --");
        System.out.print("Name     : "); String name    = sc.nextLine();
        System.out.print("Phone    : "); String phone   = sc.nextLine();
        System.out.print("Address  : "); String address = sc.nextLine();
        System.out.print("Password : "); String pass    = sc.nextLine();
        try {
            Farmer f = farmerService.register(name, phone, address, pass);
            System.out.println("✅ Registered! Welcome, " + f.getName() + " (ID: " + f.getFarmerId() + ")");
        } catch (Exception e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    private Farmer loginFarmer() {
        System.out.println("\n-- Farmer Login --");
        System.out.print("Phone    : "); String phone = sc.nextLine();
        System.out.print("Password : "); String pass  = sc.nextLine();
        try {
            Farmer f = farmerService.login(phone, pass);
            System.out.println("✅ Welcome back, " + f.getName() + "!");
            return f;
        } catch (Exception e) {
            System.out.println("❌ " + e.getMessage());
            return null;
        }
    }

    private void farmerDashboard(Farmer farmer) {
        while (true) {
            System.out.println("\n╔══════════════════════════════════╗");
            System.out.println("║   Dashboard: " + padRight(farmer.getName(), 20) + "║");
            System.out.println("╠══════════════════════════════════╣");
            System.out.println("║  1. Add Product                  ║");
            System.out.println("║  2. View My Products             ║");
            System.out.println("║  3. Update Product               ║");
            System.out.println("║  4. Delete Product               ║");
            System.out.println("║  5. View Incoming Orders         ║");
            System.out.println("║  6. Update Order Status          ║");
            System.out.println("║  0. Logout                       ║");
            System.out.println("╚══════════════════════════════════╝");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> addProduct(farmer);
                case "2" -> viewMyProducts(farmer);
                case "3" -> updateProduct(farmer);
                case "4" -> deleteProduct(farmer);
                case "5" -> viewOrders(farmer);
                case "6" -> updateOrderStatus();
                case "0" -> { System.out.println("Logged out."); return; }
                default  -> System.out.println("Invalid option.");
            }
        }
    }

    private void addProduct(Farmer farmer) {
        System.out.println("\n-- Add Product --");
        System.out.print("Product Name : "); String name = sc.nextLine();
        System.out.print("Price (₹)    : "); double price = Double.parseDouble(sc.nextLine());
        System.out.print("Quantity     : "); int qty = Integer.parseInt(sc.nextLine());
        System.out.print("Description  : "); String desc = sc.nextLine();
        try {
            Product p = productService.addProduct(farmer.getFarmerId(), name, price, qty, desc);
            System.out.println("✅ Product added! ID: " + p.getProductId());
        } catch (Exception e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    private void viewMyProducts(Farmer farmer) {
        List<Product> products = productService.getMyProducts(farmer.getFarmerId());
        if (products.isEmpty()) { System.out.println("No products listed yet."); return; }
        System.out.printf("%-5s %-25s %-10s %-8s%n", "ID", "Product", "Price(₹)", "Qty");
        System.out.println("-".repeat(52));
        for (Product p : products)
            System.out.printf("%-5d %-25s %-10.2f %-8d%n", p.getProductId(), p.getProductName(), p.getPrice(), p.getQuantity());
    }

    private void updateProduct(Farmer farmer) {
        viewMyProducts(farmer);
        System.out.print("Enter Product ID to update: "); int pid = Integer.parseInt(sc.nextLine());
        Product p = productService.getProductById(pid);
        if (p == null || p.getFarmerId() != farmer.getFarmerId()) { System.out.println("❌ Product not found."); return; }
        System.out.print("New Name  [" + p.getProductName() + "]: "); String n = sc.nextLine();
        System.out.print("New Price [" + p.getPrice() + "]: ");       String pr = sc.nextLine();
        System.out.print("New Qty   [" + p.getQuantity() + "]: ");    String q  = sc.nextLine();
        System.out.print("New Desc  [" + p.getDescription() + "]: "); String d  = sc.nextLine();
        if (!n.isBlank())  p.setProductName(n);
        if (!pr.isBlank()) p.setPrice(Double.parseDouble(pr));
        if (!q.isBlank())  p.setQuantity(Integer.parseInt(q));
        if (!d.isBlank())  p.setDescription(d);
        System.out.println(productService.updateProduct(p) ? "✅ Updated!" : "❌ Update failed.");
    }

    private void deleteProduct(Farmer farmer) {
        viewMyProducts(farmer);
        System.out.print("Enter Product ID to delete: "); int pid = Integer.parseInt(sc.nextLine());
        System.out.println(productService.deleteProduct(pid, farmer.getFarmerId()) ? "✅ Deleted!" : "❌ Delete failed.");
    }

    private void viewOrders(Farmer farmer) {
        List<Order> orders = orderService.getOrdersForFarmer(farmer.getFarmerId());
        if (orders.isEmpty()) { System.out.println("No orders yet."); return; }
        System.out.printf("%-6s %-20s %-20s %-5s %-10s %-12s%n", "OID", "Product", "Customer", "Qty", "Total(₹)", "Status");
        System.out.println("-".repeat(77));
        for (Order o : orders)
            System.out.printf("%-6d %-20s %-20s %-5d %-10.2f %-12s%n",
                    o.getOrderId(), o.getProductName(), o.getCustomerName(),
                    o.getQuantity(), o.getTotalPrice(), o.getStatus());
    }

    private void updateOrderStatus() {
        System.out.print("Enter Order ID  : "); int oid = Integer.parseInt(sc.nextLine());
        System.out.print("New Status (CONFIRMED/DISPATCHED/DELIVERED/CANCELLED): ");
        String status = sc.nextLine().toUpperCase().trim();
        try {
            System.out.println(orderService.updateOrderStatus(oid, status) ? "✅ Status updated!" : "❌ Update failed.");
        } catch (Exception e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    private static String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }
}
