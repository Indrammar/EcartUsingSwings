package indira;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.sql.SQLException;

public class EcartSwingApp extends JFrame {

    private java.util.List<Product> products = new ArrayList<>();
    private java.util.List<CartItem> cart = new ArrayList<>();

    private JTextArea outputArea;
    private JTextField nameField, priceField, qtyField, searchField;

    public EcartSwingApp() {
        setTitle("E-Cart Swing App");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Panel
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        JPanel productPanel = new JPanel();
        productPanel.add(new JLabel("Product Name:"));
        nameField = new JTextField(10);
        productPanel.add(nameField);
        productPanel.add(new JLabel("Price:"));
        priceField = new JTextField(6);
        productPanel.add(priceField);
        productPanel.add(new JLabel("Quantity:"));
        qtyField = new JTextField(4);
        productPanel.add(qtyField);
        JButton addButton = new JButton("Add Product");
        productPanel.add(addButton);
        topPanel.add(productPanel);

        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("Search:"));
        searchField = new JTextField(15);
        searchPanel.add(searchField);
        JButton searchButton = new JButton("Search Product");
        searchPanel.add(searchButton);
        JButton viewButton = new JButton("View All Products");
        searchPanel.add(viewButton);
        JButton checkoutButton = new JButton("Checkout");
        searchPanel.add(checkoutButton);
        topPanel.add(searchPanel);

        add(topPanel, BorderLayout.NORTH);

        // Output area
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        // Button Actions
        addButton.addActionListener(e -> addProduct());
        searchButton.addActionListener(e -> searchProduct());
        viewButton.addActionListener(e -> viewAllProducts());
        checkoutButton.addActionListener(e -> checkout());

        viewAllProducts();
    }

    private void addProduct() {
        try {
            String name = nameField.getText();
            double price = Double.parseDouble(priceField.getText());
            int quantity = Integer.parseInt(qtyField.getText());
            ProductDAO.addProduct(name, price, quantity);
            outputArea.setText("Product added successfully!\n");
            viewAllProducts();
        } catch (Exception ex) {
            outputArea.setText("Error adding product: " + ex.getMessage());
        }
    }

    private void searchProduct() {
        try {
            String keyword = searchField.getText();
            products = ProductDAO.getAllProducts();
            outputArea.setText("");
            for (Product p : products) {
                if (p.getName().toLowerCase().contains(keyword.toLowerCase())) {
                    outputArea.append(p + "\n");
                }
            }
        } catch (Exception ex) {
            outputArea.setText("Error searching product: " + ex.getMessage());
        }
    }

    private void viewAllProducts() {
        try {
            products = ProductDAO.getAllProducts();
            outputArea.setText("Available Products:\n--------------------\n");
            for (Product p : products) {
                outputArea.append(p + "\n");
            }
        } catch (Exception ex) {
            outputArea.setText("Error loading products: " + ex.getMessage());
        }
    }

    private void checkout() {
        try {
            products = ProductDAO.getAllProducts();
            String selectedName = JOptionPane.showInputDialog(this, "Enter product name to buy:");
            int qty = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter quantity:"));

            Product selected = null;
            for (Product p : products) {
                if (p.getName().equalsIgnoreCase(selectedName)) {
                    selected = p;
                    break;
                }
            }

            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Product not found!");
                return;
            }

            if (qty > selected.getQuantity()) {
                JOptionPane.showMessageDialog(this, "Not enough stock!");
                return;
            }

            cart.add(new CartItem(selected, qty));
            outputArea.append("\nAdded to cart: " + selected.getName() + " x" + qty + "\n");
        } catch (Exception ex) {
            outputArea.setText("Error adding to cart: " + ex.getMessage());
        }
    }

    private void processCheckout() {
        try {
            if (cart.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Cart is empty!");
                return;
            }

            int orderId = OrderDAO.placeOrder(cart);
            JOptionPane.showMessageDialog(this, "Order placed successfully! ID: " + orderId);
            cart.clear();
            viewAllProducts();
        } catch (Exception ex) {
            outputArea.setText("Error processing order: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EcartSwingApp().setVisible(true));
    }
}
