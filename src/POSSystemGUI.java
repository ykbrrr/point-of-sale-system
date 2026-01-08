import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.DecimalFormat;
import java.util.List;

public class POSSystemGUI {
    private JFrame mainFrame;
    private JPanel productPanel;
    private JPanel cartPanel;
    private JPanel controlPanel;
    private JTextArea receiptArea;
    private JLabel totalLabel;
    private JTextArea cartArea; // Add cartArea reference

    private POSSystem posSystem;
    private java.util.List<SaleItem> currentCart;
    private double currentTotal;
    private DecimalFormat df;
    private java.util.List<SaleItem> currentReturnItems;
    private double currentReturnTotal;

    public POSSystemGUI() {
        this.posSystem = new POSSystem();
        this.currentCart = new ArrayList<>();
        this.currentTotal = 0.0;
        this.df = new DecimalFormat("#.00");
        this.currentReturnItems = new ArrayList<>();
        this.currentReturnTotal = 0.0;
        initializeGUI();
    }

    private void initializeGUI() {
        // Main window settings
        mainFrame = new JFrame("Smart POS System - Supermarket Checkout");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setLayout(new BorderLayout());
        mainFrame.setSize(1000, 700);
        mainFrame.setLocationRelativeTo(null);

        // Create menu bar
        createMenuBar();

        // Create main interface
        createMainInterface();

        mainFrame.setVisible(true);
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem reportItem = new JMenuItem("Generate Sales Report");
        JMenuItem exitItem = new JMenuItem("Exit");

        reportItem.addActionListener(e -> showSalesReport());
        exitItem.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(mainFrame,
                    "Are you sure you want to exit the system?", "Exit Confirmation", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        fileMenu.add(reportItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // Operations menu
        JMenu operationMenu = new JMenu("Operations");
        JMenuItem newSaleItem = new JMenuItem("New Sale");
        JMenuItem returnItem = new JMenuItem("handle return");

        newSaleItem.addActionListener(e -> newSale());
        returnItem.addActionListener(e -> handleReturn());

        operationMenu.add(newSaleItem);
        operationMenu.add(returnItem);

        // Management menu
        JMenu manageMenu = new JMenu("Management");
        JMenuItem productManageItem = new JMenuItem("Product Management");
        JMenuItem statsItem = new JMenuItem("View Statistics");

        productManageItem.addActionListener(e -> manageProducts());
        statsItem.addActionListener(e -> showStatistics());

        manageMenu.add(productManageItem);
        manageMenu.addSeparator();
        manageMenu.add(statsItem);

        menuBar.add(fileMenu);
        menuBar.add(operationMenu);
        menuBar.add(manageMenu);

        mainFrame.setJMenuBar(menuBar);
    }

    private void createMainInterface() {
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(70, 130, 180));
        titlePanel.setPreferredSize(new Dimension(1000, 60));

        JLabel titleLabel = new JLabel("Smart POS Checkout System", JLabel.CENTER);
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        productPanel = new JPanel();
        productPanel.setLayout(new GridLayout(0, 4, 10, 10));
        productPanel.setBorder(BorderFactory.createTitledBorder("Product Selection"));
        productPanel.setBackground(Color.WHITE);

        JScrollPane productScrollPane = new JScrollPane(productPanel);
        productScrollPane.setPreferredSize(new Dimension(700, 400));

        cartPanel = new JPanel();
        cartPanel.setLayout(new BorderLayout());
        cartPanel.setBorder(BorderFactory.createTitledBorder("Shopping Cart"));

        cartArea = new JTextArea(10, 25); // Initialize cartArea
        cartArea.setEditable(false);
        cartArea.setFont(new Font("SimSun", Font.PLAIN, 14));
        JScrollPane cartScrollPane = new JScrollPane(cartArea);

        totalLabel = new JLabel("Total: ¥0.00", JLabel.RIGHT);
        totalLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        totalLabel.setForeground(Color.RED);

        cartPanel.add(cartScrollPane, BorderLayout.CENTER);
        cartPanel.add(totalLabel, BorderLayout.SOUTH);

        controlPanel = new JPanel(new GridLayout(2, 3, 5, 5));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Operation Controls"));

        JButton newSaleBtn = createStyledButton("New Sale", new Color(70, 130, 180));
        JButton addProductBtn = createStyledButton("Add Product", new Color(60, 179, 113));
        JButton removeProductBtn = createStyledButton("Remove Item", new Color(205, 92, 92));

        JButton processPaymentBtn = createStyledButton("Process Payment", new Color(255, 165, 0));
        JButton printReceiptBtn = createStyledButton("Print Receipt", new Color(106, 90, 205));
        JButton returnBtn = createStyledButton("Handle Return", new Color(135, 206, 250));

        newSaleBtn.addActionListener(e -> newSale());
        addProductBtn.addActionListener(e -> showProductSelectionDialog());
        removeProductBtn.addActionListener(e -> removeFromCart());
        processPaymentBtn.addActionListener(e -> processPayment());
        printReceiptBtn.addActionListener(e -> printReceipt());
        returnBtn.addActionListener(e -> handleReturn());

        controlPanel.add(newSaleBtn);
        controlPanel.add(addProductBtn);
        controlPanel.add(removeProductBtn);
        controlPanel.add(processPaymentBtn);
        controlPanel.add(printReceiptBtn);
        controlPanel.add(returnBtn);

        receiptArea = new JTextArea(8, 40);
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("SimSun", Font.PLAIN, 12));
        JScrollPane receiptScrollPane = new JScrollPane(receiptArea);
        receiptScrollPane.setBorder(BorderFactory.createTitledBorder("Receipt Preview"));

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(productScrollPane, BorderLayout.CENTER);
        leftPanel.add(controlPanel, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(cartPanel, BorderLayout.CENTER);
        rightPanel.add(receiptScrollPane, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(650);

        mainFrame.add(titlePanel, BorderLayout.NORTH);
        mainFrame.add(splitPane, BorderLayout.CENTER);

        displayProducts();
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        return button;
    }

    private void displayProducts() {
        productPanel.removeAll();

        for (Product product : posSystem.getProducts().values()) {
            JPanel productCard = createProductCard(product);
            productPanel.add(productCard);
        }

        productPanel.revalidate();
        productPanel.repaint();
    }

    private JPanel createProductCard(Product product) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(150, 120));

        JLabel nameLabel = new JLabel(product.getName(), JLabel.CENTER);
        nameLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        nameLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel priceLabel = new JLabel("¥" + df.format(product.getPrice()), JLabel.CENTER);
        priceLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        priceLabel.setForeground(Color.RED);

        JLabel stockLabel = new JLabel("Stock: " + product.getStock(), JLabel.CENTER);
        stockLabel.setFont(new Font("SimSun", Font.PLAIN, 12));
        stockLabel.setForeground(product.getStock() > 0 ? Color.BLACK : Color.RED);

        JButton addButton = new JButton("Add to Cart");
        addButton.setEnabled(product.getStock() > 0);
        addButton.addActionListener(e -> addToCart(product));

        JPanel infoPanel = new JPanel(new GridLayout(3, 1));
        infoPanel.add(priceLabel);
        infoPanel.add(stockLabel);
        infoPanel.add(addButton);

        card.add(nameLabel, BorderLayout.NORTH);
        card.add(infoPanel, BorderLayout.CENTER);

        return card;
    }

    private void addToCart(Product product) {
        String input = JOptionPane.showInputDialog(mainFrame,
                "Enter quantity for " + product.getName() + ":", "1");

        if (input == null || input.trim().isEmpty()) return;

        try {
            int quantity = Integer.parseInt(input.trim());
            if (quantity <= 0) {
                JOptionPane.showMessageDialog(mainFrame, "Quantity must be greater than 0!");
                return;
            }

            if (quantity > product.getStock()) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Insufficient stock! Available: " + product.getStock());
                return;
            }

            SaleItem item = new SaleItem(product, quantity);
            currentCart.add(item);
            currentTotal += item.getSubtotal();

            product.setStock(product.getStock() - quantity);

            updateCartDisplay();
            displayProducts();

            JOptionPane.showMessageDialog(mainFrame,
                    "Added: " + product.getName() + " × " + quantity);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(mainFrame, "Please enter a valid number!");
        }
    }

    private void updateCartDisplay() {
        StringBuilder cartText = new StringBuilder();
        cartText.append("Shopping Cart Contents:\n");
        cartText.append("=".repeat(30)).append("\n");

        for (int i = 0; i < currentCart.size(); i++) {
            SaleItem item = currentCart.get(i);
            cartText.append(String.format("%d. %s × %d = ¥%.2f\n",
                    i + 1, item.getProduct().getName(),
                    item.getQuantity(), item.getSubtotal()));
        }

        cartText.append("=".repeat(30)).append("\n");
        cartArea.setText(cartText.toString());
        totalLabel.setText("Total: ¥" + df.format(currentTotal));
        updateReceiptPreview();
    }

    private void updateReceiptPreview() {
        StringBuilder receipt = new StringBuilder();
        receipt.append("          Supermarket Receipt\n");
        receipt.append("=".repeat(35)).append("\n");
        receipt.append("Product       Qty   Price   Subtotal\n");
        receipt.append("-".repeat(35)).append("\n");

        for (SaleItem item : currentCart) {
            receipt.append(String.format("%-6s %6d %8.1f %8.1f\n",
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getProduct().getPrice(),
                    item.getSubtotal()));
        }

        receipt.append("-".repeat(35)).append("\n");
        receipt.append(String.format("Total: ¥%.2f\n", currentTotal));
        receipt.append("=".repeat(35)).append("\n");

        receiptArea.setText(receipt.toString());
    }

    private void newSale() {
        if (currentCart.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "Shopping cart is already empty!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(mainFrame,
                "Are you sure you want to start a new sale? Current cart will be cleared.",
                "New Sale", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            for (SaleItem item : currentCart) {
                item.getProduct().setStock(item.getProduct().getStock() + item.getQuantity());
            }

            currentCart.clear();
            currentTotal = 0.0;
            updateCartDisplay();
            displayProducts();

            JOptionPane.showMessageDialog(mainFrame, "Started new sale transaction!");
        }
    }

    private void processPayment() {
        if (currentCart.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "Shopping cart is empty, cannot process payment!");
            return;
        }

        String[] options = {"Cash", "QR Code", "Card", "Cancel"};
        int choice = JOptionPane.showOptionDialog(mainFrame,
                "Select payment method\nAmount due: ¥" + df.format(currentTotal),
                "Payment Processing",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == 3) return;

        boolean paymentSuccess = simulatePayment(choice);

        if (paymentSuccess) {
            posSystem.recordSale(currentCart, currentTotal);

            JOptionPane.showMessageDialog(mainFrame,
                    "Payment successful! Transaction completed.\nPlease take your items and receipt.");

            currentCart.clear();
            currentTotal = 0.0;
            updateCartDisplay();
            displayProducts();

        } else {
            JOptionPane.showMessageDialog(mainFrame, "Payment failed, please try again!");
        }
    }

    private boolean simulatePayment(int paymentMethod) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return Math.random() > 0.1;
    }

    private void printReceipt() {
        if (currentCart.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "No receipt to print!");
            return;
        }

        JOptionPane.showMessageDialog(mainFrame,
                "Receipt sent to printer!\n\n" + receiptArea.getText());
    }

    private void removeFromCart() {
        if (currentCart.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "Shopping cart is empty!");
            return;
        }

        String[] cartItems = new String[currentCart.size()];
        for (int i = 0; i < currentCart.size(); i++) {
            SaleItem item = currentCart.get(i);
            cartItems[i] = String.format("%d. %s × %d = ¥%.2f",
                    i + 1, item.getProduct().getName(),
                    item.getQuantity(), item.getSubtotal());
        }

        String selected = (String) JOptionPane.showInputDialog(mainFrame,
                "Select item to remove:", "Remove Item",
                JOptionPane.QUESTION_MESSAGE, null, cartItems, cartItems[0]);

        if (selected != null) {
            int index = Integer.parseInt(selected.split("\\.")[0]) - 1;
            SaleItem removedItem = currentCart.remove(index);
            currentTotal -= removedItem.getSubtotal();

            removedItem.getProduct().setStock(
                    removedItem.getProduct().getStock() + removedItem.getQuantity());

            updateCartDisplay();
            displayProducts();

            JOptionPane.showMessageDialog(mainFrame, "Item removed from cart!");
        }
    }

    private void handleReturn() {
        // Clear current return items
        currentReturnItems.clear();
        currentReturnTotal = 0.0;

        // Create return dialog
        JDialog returnDialog = new JDialog(mainFrame, "Process Return", true);
        returnDialog.setLayout(new BorderLayout());
        returnDialog.setSize(500, 400);
        returnDialog.setLocationRelativeTo(mainFrame);

        // Return items list
        JTextArea returnItemsArea = new JTextArea(10, 30);
        returnItemsArea.setEditable(false);
        returnItemsArea.setText("Return Items List:\n" + "=".repeat(30) + "\n");
        JScrollPane scrollPane = new JScrollPane(returnItemsArea);

        // Refund amount display
        JLabel returnTotalLabel = new JLabel("Refund Amount: ¥0.00", JLabel.CENTER);
        returnTotalLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        returnTotalLabel.setForeground(Color.BLUE);

        // Control buttons panel
        JPanel controlPanel = new JPanel(new GridLayout(1, 4, 5, 5));

        JButton addReturnItemBtn = new JButton("Add Return Item");
        JButton removeReturnItemBtn = new JButton("Remove Return Item");
        JButton processReturnBtn = new JButton("Confirm Return");
        JButton cancelReturnBtn = new JButton("Cancel Return");

        addReturnItemBtn.addActionListener(e -> addReturnItem(returnItemsArea, returnTotalLabel));
        removeReturnItemBtn.addActionListener(e -> removeReturnItem(returnItemsArea, returnTotalLabel));
        processReturnBtn.addActionListener(e -> processReturn(returnDialog));
        cancelReturnBtn.addActionListener(e -> returnDialog.dispose());

        controlPanel.add(addReturnItemBtn);
        controlPanel.add(removeReturnItemBtn);
        controlPanel.add(processReturnBtn);
        controlPanel.add(cancelReturnBtn);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(returnTotalLabel, BorderLayout.NORTH);
        southPanel.add(controlPanel, BorderLayout.CENTER);

        returnDialog.add(scrollPane, BorderLayout.CENTER);
        returnDialog.add(southPanel, BorderLayout.SOUTH);

        returnDialog.setVisible(true);
    }

    private void addReturnItem(JTextArea returnItemsArea, JLabel returnTotalLabel) {
        // Display product list for selection
        StringBuilder productList = new StringBuilder();
        productList.append("=== Select Return Product ===\n");

        for (Product product : posSystem.getProducts().values()) {
            productList.append(String.format("%s - %s (Stock: %d)\n",
                    product.getProductId(), product.getName(), product.getStock()));
        }

        String productId = JOptionPane.showInputDialog(mainFrame,
                productList.toString() + "\nPlease enter Product ID:", "Select Return Product",
                JOptionPane.QUESTION_MESSAGE);

        if (productId != null && !productId.trim().isEmpty()) {
            Product product = posSystem.getProductById(productId.trim());
            if (product != null) {
                // Input return quantity
                String input = JOptionPane.showInputDialog(mainFrame,
                        "Please enter return quantity for " + product.getName() + ":", "1");

                if (input != null && !input.trim().isEmpty()) {
                    try {
                        int quantity = Integer.parseInt(input.trim());
                        if (quantity <= 0) {
                            JOptionPane.showMessageDialog(mainFrame, "Quantity must be greater than 0!");
                            return;
                        }

                        if (quantity > 100) { // Add a reasonable upper limit
                            JOptionPane.showMessageDialog(mainFrame, "Return quantity is too large!");
                            return;
                        }

                        // Create return item
                        SaleItem returnItem = new SaleItem(product, quantity);
                        currentReturnItems.add(returnItem);
                        currentReturnTotal += returnItem.getSubtotal();

                        // Update display
                        updateReturnDisplay(returnItemsArea, returnTotalLabel);

                        JOptionPane.showMessageDialog(mainFrame,
                                "Added return: " + product.getName() + " × " + quantity);

                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(mainFrame, "Please enter a valid number!");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Product ID does not exist!");
            }
        }
    }

    private void removeReturnItem(JTextArea returnItemsArea, JLabel returnTotalLabel) {
        if (currentReturnItems.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "No return items to remove!");
            return;
        }

        String[] returnItems = new String[currentReturnItems.size()];
        for (int i = 0; i < currentReturnItems.size(); i++) {
            SaleItem item = currentReturnItems.get(i);
            returnItems[i] = String.format("%d. %s × %d = ¥%.2f",
                    i + 1, item.getProduct().getName(), item.getQuantity(), item.getSubtotal());
        }

        String selected = (String) JOptionPane.showInputDialog(mainFrame,
                "Select return item to remove:", "Remove Return Item",
                JOptionPane.QUESTION_MESSAGE, null, returnItems, returnItems[0]);

        if (selected != null) {
            int index = Integer.parseInt(selected.split("\\.")[0]) - 1;
            SaleItem removedItem = currentReturnItems.remove(index);
            currentReturnTotal -= removedItem.getSubtotal();

            updateReturnDisplay(returnItemsArea, returnTotalLabel);

            JOptionPane.showMessageDialog(mainFrame, "Return item removed successfully!");
        }
    }

    private void updateReturnDisplay(JTextArea returnItemsArea, JLabel returnTotalLabel) {
        StringBuilder returnText = new StringBuilder();
        returnText.append("Return Items List:\n");
        returnText.append("=".repeat(30)).append("\n");

        for (int i = 0; i < currentReturnItems.size(); i++) {
            SaleItem item = currentReturnItems.get(i);
            returnText.append(String.format("%d. %s × %d = ¥%.2f\n",
                    i + 1, item.getProduct().getName(), item.getQuantity(), item.getSubtotal()));
        }

        returnText.append("=".repeat(30)).append("\n");
        returnItemsArea.setText(returnText.toString());
        returnTotalLabel.setText("Refund Amount: ¥" + df.format(currentReturnTotal));
    }

    private void processReturn(JDialog dialog) {
        if (currentReturnItems.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "No return items to process!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(mainFrame,
                "Are you sure to process this return?\nRefund Amount: ¥" + df.format(currentReturnTotal),
                "Confirm Return", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // Record return
            posSystem.recordReturn(currentReturnItems, currentReturnTotal);

            // Update inventory display
            displayProducts();

            JOptionPane.showMessageDialog(mainFrame,
                    "Return processed successfully!\nRefund Amount: ¥" + df.format(currentReturnTotal));

            dialog.dispose();

            // Clear return items
            currentReturnItems.clear();
            currentReturnTotal = 0.0;
        }
    }

    private void showProductSelectionDialog() {
        JOptionPane.showMessageDialog(mainFrame,
                "Please click the 'Add to Cart' button on product cards to select products.");
    }



    private void showStatistics() {
        StringBuilder stats = new StringBuilder();
        stats.append("=== Sales Statistics ===\n");
        stats.append("Total Sales: ¥").append(df.format(posSystem.getTotalSales())).append("\n");
        stats.append("Total Transactions: ").append(posSystem.getTotalTransactions()).append("\n");
        stats.append("Net Sales: ¥").append(df.format(posSystem.getNetSales())).append("\n");

        JOptionPane.showMessageDialog(mainFrame, stats.toString(), "Sales Statistics",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showSalesReport() {
        String report = posSystem.generateSalesReport();
        JTextArea reportArea = new JTextArea(report);
        reportArea.setEditable(false);
        reportArea.setFont(new Font("SimSun", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(mainFrame, scrollPane, "Sales Report",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void manageProducts() {
        String[] options = {"Add Product", "View Inventory", "Back"};
        int choice = JOptionPane.showOptionDialog(mainFrame,
                "Product Management", "Product Management",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);

        switch (choice) {
            case 0:
                addNewProduct();
                break;
            case 1:
                showInventory();
                break;
        }
    }

    private void addNewProduct() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField stockField = new JTextField();

        panel.add(new JLabel("Product ID:"));
        panel.add(idField);
        panel.add(new JLabel("Product Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Stock:"));
        panel.add(stockField);

        int result = JOptionPane.showConfirmDialog(mainFrame, panel,
                "Add New Product", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String productId = idField.getText().trim();
                String name = nameField.getText().trim();
                double price = Double.parseDouble(priceField.getText());
                int stock = Integer.parseInt(stockField.getText());

                if (!productId.isEmpty() && !name.isEmpty() && price > 0 && stock >= 0) {
                    posSystem.addNewProduct(productId, name, price, stock);
                    displayProducts(); // Refresh display
                    JOptionPane.showMessageDialog(mainFrame, "Product added successfully!");
                } else {
                    JOptionPane.showMessageDialog(mainFrame, "Please enter valid product information!");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(mainFrame, "Price and stock must be numbers!");
            }
        }
    }

    private void showInventory() {
        StringBuilder inventory = new StringBuilder();
        inventory.append("=== Current Inventory ===\n");

        for (Product product : posSystem.getProducts().values()) {
            inventory.append(String.format("%s: %d items\n", product.getName(), product.getStock()));
        }

        // Low stock warning
        List<Product> lowStock = posSystem.getLowStockProducts(10);
        if (!lowStock.isEmpty()) {
            inventory.append("\n=== Low Stock Alert ===\n");
            for (Product product : lowStock) {
                inventory.append(String.format("⚠️ %s: Only %d items left\n", product.getName(), product.getStock()));
            }
        }

        JTextArea inventoryArea = new JTextArea(inventory.toString());
        inventoryArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(inventoryArea);

        JOptionPane.showMessageDialog(mainFrame, scrollPane, "Inventory Management",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ex) {
                System.err.println("Look and feel setup failed: " + ex.getMessage());
            }
        }

        SwingUtilities.invokeLater(() -> new POSSystemGUI());
    }
}