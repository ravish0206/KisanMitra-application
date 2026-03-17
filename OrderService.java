package com.kisanmitra.service;

import com.kisanmitra.dao.OrderDAO;
import com.kisanmitra.dao.ProductDAO;
import com.kisanmitra.model.Order;
import com.kisanmitra.model.Product;

import java.util.List;

public class OrderService {

    private final OrderDAO   orderDAO   = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();

    /**
     * Place an order: validates stock, calculates price, reduces inventory, saves order.
     */
    public Order placeOrder(int customerId, int productId, int qty) {
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be at least 1.");

        Product product = productDAO.findById(productId);
        if (product == null)           throw new RuntimeException("Product not found.");
        if (product.getQuantity() < qty)
            throw new RuntimeException("Insufficient stock. Available: " + product.getQuantity());

        double total = product.getPrice() * qty;
        Order order  = new Order(customerId, productId, qty, total);

        // Reduce stock atomically
        boolean stockOk = productDAO.reduceStock(productId, qty);
        if (!stockOk) throw new RuntimeException("Stock update failed. Try again.");

        int orderId = orderDAO.placeOrder(order);
        if (orderId == -1) {
            // Rollback stock (best-effort)
            productDAO.addProduct(product); // Re-add isn't perfect; in production use a transaction
            throw new RuntimeException("Order placement failed.");
        }
        order.setOrderId(orderId);
        order.setStatus("PLACED");
        order.setProductName(product.getProductName());
        order.setTotalPrice(total);
        return order;
    }

    public boolean updateOrderStatus(int orderId, String status) {
        List<String> valid = List.of("PLACED","CONFIRMED","DISPATCHED","DELIVERED","CANCELLED");
        if (!valid.contains(status)) throw new IllegalArgumentException("Invalid status: " + status);
        return orderDAO.updateStatus(orderId, status);
    }

    public List<Order> getMyOrders(int customerId) {
        return orderDAO.getOrdersByCustomer(customerId);
    }

    public List<Order> getOrdersForFarmer(int farmerId) {
        return orderDAO.getOrdersForFarmer(farmerId);
    }

    public List<Order> getAllOrders() {
        return orderDAO.getAllOrders();
    }
}
