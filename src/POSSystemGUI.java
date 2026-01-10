import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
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
    private JTextArea cartArea;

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
        mainFrame = new JFrame("Smart POS System - Supermarket Checkout");
        mainFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        mainFrame.setLayout(new BorderLayout());
        mainFrame.setSize(1000, 700);
        mainFrame.setLocationRelativeTo(null);

        setupWindowCloseListener();

        createMenuBar();

        createMainInterface();

        mainFrame.setVisible(true);
    }

    private void setupWindowCloseListener() {
        mainFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(mainFrame,
                        "Save all data before closing?",
                        "Confirm Exit",
                        JOptionPane.YES_NO_CANCEL_OPTION);

                if (option == JOptionPane.YES_OPTION) {
                    posSystem.saveAllDataNow();
                    JOptionPane.showMessageDialog(mainFrame, "Data saved successfully!");
                    mainFrame.dispose();
                    System.exit(0);
                } else if (option == JOptionPane.NO_OPTION) {
                    mainFrame.dispose();
                    System.exit(0);
                }
            }
        });
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem reportItem = new JMenuItem("Generate Sales Report");
        JMenuItem exitItem = new JMenuItem("Exit");

        reportItem.addActionListener(e -> showSalesReport());
        exitItem.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(mainFrame,
                    "Are you sure you want to exit the system?", "Exit Confirmation", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                posSystem.saveAllDataNow();
                JOptionPane.showMessageDialog(mainFrame, "Data saved. Goodbye!");
                System.exit(0);
            }
        });

        fileMenu.add(reportItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu operationsMenu = new JMenu("Operations");
        JMenuItem saveDataItem = new JMenuItem("Save Data");
        JMenuItem exportCSVItem = new JMenuItem("Export to CSV");
        JMenuItem newSaleItem = new JMenuItem("New Sale");
        JMenuItem returnItem = new JMenuItem("Process Return");

        saveDataItem.addActionListener(e -> {
            posSystem.saveAllDataNow();
            JOptionPane.showMessageDialog(mainFrame,
                    "All data saved successfully!\n" +
                            "Products: " + posSystem.getProductCount() + " items\n" +
                            "Sales: " + posSystem.getSaleCount() + " records\n" +
                            "Returns: " + posSystem.getReturnCount() + " records");
        });

        exportCSVItem.addActionListener(e -> {
            posSystem.exportDataToCSV();
            JOptionPane.showMessageDialog(mainFrame,
                    "Data exported to CSV files!\n" +
                            "Check the 'pos_data' folder in your project directory.");
        });

        newSaleItem.addActionListener(e -> newSale());
        returnItem.addActionListener(e -> handleReturn());

        operationsMenu.add(saveDataItem);
        operationsMenu.add(exportCSVItem);
        operationsMenu.addSeparator();
        operationsMenu.add(newSaleItem);
        operationsMenu.add(returnItem);

        JMenu manageMenu = new JMenu("Management");
        JMenuItem productManageItem = new JMenuItem("Product Management");
        JMenuItem statsItem = new JMenuItem("View Statistics");

        productManageItem.addActionListener(e -> manageProducts());
        statsItem.addActionListener(e -> showStatistics());

        manageMenu.add(productManageItem);
        manageMenu.addSeparator();
        manageMenu.add(statsItem);

        menuBar.add(fileMenu);
        menuBar.add(operationsMenu);
        menuBar.add(manageMenu);

        mainFrame.setJMenuBar(menuBar);
    }

    private void createMainInterface() {
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(70, 130, 180));
        titlePanel.setPreferredSize(new Dimension(1000, 60));

        JLabel titleLabel = new JLabel("Smart POS Checkout System", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.BLACK);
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

        cartArea = new JTextArea(10, 25);
        cartArea.setEditable(false);
        cartArea.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane cartScrollPane = new JScrollPane(cartArea);

        totalLabel = new JLabel("Total: ¥0.00", JLabel.RIGHT);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setForeground(Color.RED);

        cartPanel.add(cartScrollPane, BorderLayout.CENTER);
        cartPanel.add(totalLabel, BorderLayout.SOUTH);

        controlPanel = new JPanel(new GridLayout(2, 3, 5, 5));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Operation Controls"));

        JButton newSaleBtn = createStyledButton("New Sale", new Color(70, 130, 180));
        JButton cancelTransactionBtn = createStyledButton("Cancel Transaction", new Color(169, 169, 169));
        JButton removeProductBtn = createStyledButton("Remove Item", new Color(205, 92, 92));

        JButton processPaymentBtn = createStyledButton("Process Payment", new Color(255, 165, 0));
        JButton printReceiptBtn = createStyledButton("Print Receipt", new Color(106, 90, 205));
        JButton returnBtn = createStyledButton("Handle Return", new Color(135, 206, 250));

        newSaleBtn.addActionListener(e -> newSale());
        cancelTransactionBtn.addActionListener(e -> cancelTransaction());
        removeProductBtn.addActionListener(e -> removeFromCart());
        processPaymentBtn.addActionListener(e -> processPayment());
        printReceiptBtn.addActionListener(e -> printReceipt());
        returnBtn.addActionListener(e -> handleReturn());

        controlPanel.add(newSaleBtn);
        controlPanel.add(cancelTransactionBtn);
        controlPanel.add(removeProductBtn);
        controlPanel.add(processPaymentBtn);
        controlPanel.add(printReceiptBtn);
        controlPanel.add(returnBtn);

        receiptArea = new JTextArea(8, 40);
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Courier", Font.PLAIN, 12));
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
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setPreferredSize(new Dimension(120, 35));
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
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        nameLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel priceLabel = new JLabel("¥" + df.format(product.getPrice()), JLabel.CENTER);
        priceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        priceLabel.setForeground(Color.RED);

        JLabel stockLabel = new JLabel("Stock: " + product.getStock(), JLabel.CENTER);
        stockLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        stockLabel.setForeground(product.getStock() > 0 ? Color.BLACK : Color.RED);

        JButton addButton = new JButton("Add to Cart");
        addButton.setBackground(new Color(60, 179, 113));
        addButton.setForeground(Color.BLACK);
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

            SaleItem existingItem = null;
            for (SaleItem item : currentCart) {
                if (item.getProduct().getProductId().equals(product.getProductId())) {
                    existingItem = item;
                    break;
                }
            }

            if (existingItem != null) {
                existingItem.setQuantity(existingItem.getQuantity() + quantity);
                currentTotal += product.getPrice() * quantity;
            } else {
                SaleItem item = new SaleItem(product, quantity);
                currentCart.add(item);
                currentTotal += item.getSubtotal();
            }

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

    private void cancelTransaction() {
        if (currentCart.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "No active transaction to cancel!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(mainFrame,
                "Are you sure you want to cancel the current transaction? All items will be returned to stock.",
                "Cancel Transaction", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            for (SaleItem item : currentCart) {
                item.getProduct().setStock(item.getProduct().getStock() + item.getQuantity());
            }

            currentCart.clear();
            currentTotal = 0.0;
            updateCartDisplay();
            displayProducts();

            JOptionPane.showMessageDialog(mainFrame, "Transaction cancelled successfully!");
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
        JDialog returnDialog = new JDialog(mainFrame, "Process Return", true);
        returnDialog.setLayout(new BorderLayout());
        returnDialog.setSize(650, 500);
        returnDialog.setLocationRelativeTo(mainFrame);

        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        JTextField transactionIdField = new JTextField();

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JButton browseOrdersBtn = new JButton("Browse Orders");
        buttonPanel.add(browseOrdersBtn);

        JTextArea originalSaleInfo = new JTextArea(5, 40);
        originalSaleInfo.setEditable(false);
        originalSaleInfo.setLineWrap(true);
        originalSaleInfo.setWrapStyleWord(true);

        inputPanel.add(new JLabel("Original Transaction ID:"));
        inputPanel.add(transactionIdField);
        inputPanel.add(new JLabel("Transaction Actions:"));
        inputPanel.add(buttonPanel);
        inputPanel.add(new JLabel("Transaction Details:"));

        JPanel saleInfoPanel = new JPanel(new BorderLayout());
        saleInfoPanel.add(new JScrollPane(originalSaleInfo), BorderLayout.CENTER);

        JTextArea returnItemsArea = new JTextArea(8, 30);
        returnItemsArea.setEditable(false);
        returnItemsArea.setText("Return Items List:\n" + "=".repeat(40) + "\n");

        JPanel controlPanel = new JPanel(new GridLayout(1, 4, 5, 5));
        JButton addReturnItemBtn = new JButton("Add Item");
        JButton removeReturnItemBtn = new JButton("Remove");
        JButton processReturnBtn = new JButton("Confirm");
        JButton cancelBtn = new JButton("Cancel");

        JPanel refundPanel = new JPanel(new FlowLayout());
        JLabel refundAmountLabel = new JLabel("Refund Amount: ¥0.00");
        JComboBox<String> refundMethodCombo = new JComboBox<>(new String[]{"Cash Refund", "Original Payment", "Store Credit"});

        refundPanel.add(refundAmountLabel);
        refundPanel.add(new JLabel("Refund Method:"));
        refundPanel.add(refundMethodCombo);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(inputPanel, BorderLayout.NORTH);
        northPanel.add(saleInfoPanel, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(new JLabel("Return Items:"), BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(returnItemsArea), BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(refundPanel, BorderLayout.NORTH);
        southPanel.add(controlPanel, BorderLayout.SOUTH);

        mainPanel.add(northPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        browseOrdersBtn.addActionListener(e -> {
            showSimpleOrderBrowser(returnDialog, transactionIdField, originalSaleInfo);
        });

        addReturnItemBtn.addActionListener(e -> addReturnItemWithValidation(returnDialog, returnItemsArea, refundAmountLabel, transactionIdField));
        removeReturnItemBtn.addActionListener(e -> removeReturnItem(returnItemsArea, refundAmountLabel));

        processReturnBtn.addActionListener(e -> {
            if (currentReturnItems.isEmpty()) {
                JOptionPane.showMessageDialog(returnDialog, "Please add return items");
                return;
            }

            String transactionId = transactionIdField.getText().trim();
            if (transactionId.isEmpty()) {
                JOptionPane.showMessageDialog(returnDialog, "Please enter transaction ID first");
                return;
            }

            try {
                String refundMethod = (String) refundMethodCombo.getSelectedItem();
                boolean success = posSystem.processReturn(transactionId, currentReturnItems, currentReturnTotal, refundMethod);

                if (success) {
                    JOptionPane.showMessageDialog(returnDialog,
                            "Return processed successfully!\nRefund Amount: ¥" + df.format(currentReturnTotal) +
                                    "\nRefund Method: " + refundMethod);

                    returnDialog.dispose();
                    currentReturnItems.clear();
                    currentReturnTotal = 0.0;
                    displayProducts();
                } else {
                    JOptionPane.showMessageDialog(returnDialog, "Return failed: Invalid return quantity or transaction");
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(returnDialog, "Return failed: " + ex.getMessage());
            }
        });

        cancelBtn.addActionListener(e -> {
            returnDialog.dispose();
            currentReturnItems.clear();
            currentReturnTotal = 0.0;
        });

        controlPanel.add(addReturnItemBtn);
        controlPanel.add(removeReturnItemBtn);
        controlPanel.add(processReturnBtn);
        controlPanel.add(cancelBtn);

        returnDialog.add(mainPanel);
        returnDialog.setVisible(true);
    }

    private void addReturnItemWithValidation(JDialog parent, JTextArea returnItemsArea, JLabel refundAmountLabel, JTextField transactionIdField) {
        String transactionId = transactionIdField.getText().trim();
        if (transactionId.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Please enter transaction ID first");
            return;
        }

        String productId = JOptionPane.showInputDialog(parent,
                "Please enter product ID for return:", "Add Return Item", JOptionPane.QUESTION_MESSAGE);

        if (productId != null && !productId.trim().isEmpty()) {
            Product product = posSystem.getProductById(productId.trim());
            if (product != null) {
                if (!posSystem.isProductInOriginalOrder(transactionId, productId.trim())) {
                    JOptionPane.showMessageDialog(parent, "This product is not in the original order");
                    return;
                }

                int availableQty = posSystem.getAvailableReturnQuantity(transactionId, productId.trim());
                if (availableQty <= 0) {
                    JOptionPane.showMessageDialog(parent, "No quantity available for return of " + product.getName());
                    return;
                }

                String input = JOptionPane.showInputDialog(parent,
                        "Please enter return quantity for " + product.getName() + "\n(Remaining: " + availableQty + "):", "1");

                if (input != null && !input.trim().isEmpty()) {
                    try {
                        int quantity = Integer.parseInt(input.trim());
                        if (quantity <= 0) {
                            JOptionPane.showMessageDialog(parent, "Quantity must be greater than 0");
                            return;
                        }

                        if (quantity > availableQty) {
                            JOptionPane.showMessageDialog(parent, "Cannot return " + quantity + " items. Available: " + availableQty);
                            return;
                        }

                        SaleItem returnItem = new SaleItem(product, quantity);
                        currentReturnItems.add(returnItem);
                        currentReturnTotal += returnItem.getSubtotal();

                        StringBuilder returnText = new StringBuilder();
                        returnText.append("Return Items List:\n");
                        returnText.append("=".repeat(40)).append("\n");

                        for (int i = 0; i < currentReturnItems.size(); i++) {
                            SaleItem item = currentReturnItems.get(i);
                            returnText.append(String.format("%d. %s × %d = ¥%.2f\n",
                                    i + 1, item.getProduct().getName(), item.getQuantity(), item.getSubtotal()));
                        }

                        returnText.append("=".repeat(40)).append("\n");
                        returnItemsArea.setText(returnText.toString());
                        refundAmountLabel.setText("Refund Amount: ¥" + df.format(currentReturnTotal));

                        JOptionPane.showMessageDialog(parent,
                                "Added return item: " + product.getName() + " × " + quantity + "\nRemaining: " + (availableQty - quantity));

                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(parent, "Please enter a valid number");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(parent, "Product ID does not exist");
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

            StringBuilder returnText = new StringBuilder();
            returnText.append("Return Items List:\n");
            returnText.append("=".repeat(40)).append("\n");

            for (int i = 0; i < currentReturnItems.size(); i++) {
                SaleItem item = currentReturnItems.get(i);
                returnText.append(String.format("%d. %s × %d = ¥%.2f\n",
                        i + 1, item.getProduct().getName(), item.getQuantity(), item.getSubtotal()));
            }

            returnText.append("=".repeat(40)).append("\n");
            returnItemsArea.setText(returnText.toString());
            returnTotalLabel.setText("Refund Amount: ¥" + df.format(currentReturnTotal));

            JOptionPane.showMessageDialog(mainFrame, "Return item removed successfully!");
        }
    }

    private void showSimpleOrderBrowser(JDialog parentDialog, JTextField transactionIdField, JTextArea saleInfoArea) {
        JDialog browserDialog = new JDialog(parentDialog, "Browse Orders", true);
        browserDialog.setSize(600, 400);
        browserDialog.setLocationRelativeTo(parentDialog);

        JPanel mainPanel = new JPanel(new BorderLayout());

        List<Transaction> allSales = posSystem.getSalesHistory();

        if (allSales.isEmpty()) {
            JOptionPane.showMessageDialog(browserDialog, "No sales history available.");
            browserDialog.dispose();
            return;
        }

        DefaultListModel<String> orderListModel = new DefaultListModel<>();
        for (Transaction sale : allSales) {
            orderListModel.addElement(String.format("ID: %s | Total: ¥%.2f | Time: %s",
                    sale.getTransactionId(),
                    sale.getTotalAmount(),
                    sale.getTimestamp().toString().substring(0, 16)));
        }

        JList<String> orderList = new JList<>(orderListModel);
        orderList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScrollPane = new JScrollPane(orderList);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton selectBtn = new JButton("Select Order");
        JButton viewDetailsBtn = new JButton("View Details");
        JButton closeBtn = new JButton("Close");

        JTextArea detailsArea = new JTextArea(8, 40);
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        JScrollPane detailsScrollPane = new JScrollPane(detailsArea);

        selectBtn.addActionListener(e -> {
            int selectedIndex = orderList.getSelectedIndex();
            if (selectedIndex >= 0) {
                Transaction selectedSale = allSales.get(selectedIndex);
                transactionIdField.setText(selectedSale.getTransactionId());
                displayTransactionDetails(selectedSale, saleInfoArea);
                browserDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(browserDialog, "Please select an order first.");
            }
        });

        viewDetailsBtn.addActionListener(e -> {
            int selectedIndex = orderList.getSelectedIndex();
            if (selectedIndex >= 0) {
                Transaction selectedSale = allSales.get(selectedIndex);
                displayTransactionDetails(selectedSale, detailsArea);
            } else {
                JOptionPane.showMessageDialog(browserDialog, "Please select an order first.");
            }
        });

        closeBtn.addActionListener(e -> browserDialog.dispose());

        orderList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int selectedIndex = orderList.getSelectedIndex();
                    if (selectedIndex >= 0) {
                        Transaction selectedSale = allSales.get(selectedIndex);
                        transactionIdField.setText(selectedSale.getTransactionId());
                        displayTransactionDetails(selectedSale, saleInfoArea);
                        browserDialog.dispose();
                    }
                }
            }
        });

        buttonPanel.add(selectBtn);
        buttonPanel.add(viewDetailsBtn);
        buttonPanel.add(closeBtn);

        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.add(new JLabel("Select an order:"), BorderLayout.NORTH);
        listPanel.add(listScrollPane, BorderLayout.CENTER);

        JPanel detailsPanel = new JPanel(new BorderLayout());
        detailsPanel.add(new JLabel("Order Details:"), BorderLayout.NORTH);
        detailsPanel.add(detailsScrollPane, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listPanel, detailsPanel);
        splitPane.setDividerLocation(300);

        mainPanel.add(splitPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        browserDialog.add(mainPanel);
        browserDialog.setVisible(true);
    }

    private void displayTransactionDetails(Transaction transaction, JTextArea textArea) {
        if (transaction == null) {
            textArea.setText("Transaction not found.");
            return;
        }

        StringBuilder details = new StringBuilder();
        details.append("Transaction ID: ").append(transaction.getTransactionId()).append("\n");
        details.append("Date & Time: ").append(transaction.getTimestamp()).append("\n");
        details.append("Total Amount: ¥").append(df.format(transaction.getTotalAmount())).append("\n");
        details.append("Items:\n");
        details.append("=".repeat(50)).append("\n");

        for (SaleItem item : transaction.getItems()) {
            details.append(String.format("• %s\n", item.getProduct().getName()));
            details.append(String.format("  Product ID: %s\n", item.getProduct().getProductId()));
            details.append(String.format("  Quantity: %d × ¥%.2f = ¥%.2f\n",
                    item.getQuantity(), item.getProduct().getPrice(), item.getSubtotal()));
            details.append("\n");
        }

        details.append("=".repeat(50)).append("\n");
        details.append("Total: ¥").append(df.format(transaction.getTotalAmount())).append("\n");

        textArea.setText(details.toString());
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
        reportArea.setFont(new Font("Arial", Font.PLAIN, 14));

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
                    displayProducts();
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

        List<Product> lowStock = posSystem.getLowStockProducts(10);
        if (!lowStock.isEmpty()) {
            inventory.append("\n=== Low Stock Alert ===\n");
            for (Product product : lowStock) {
                inventory.append(String.format("⚠ %s: Only %d items left\n", product.getName(), product.getStock()));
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