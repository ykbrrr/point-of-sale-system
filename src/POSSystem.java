import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class POSSystem {
    private Map<String, Product> products;
    private List<Transaction> salesHistory;
    private List<Transaction> returnHistory;
    private static final String PRODUCTS_FILE = "products.dat";
    private static final String SALES_FILE = "sales_history.dat";
    private static final String RETURNS_FILE = "returns_history.dat";
    private static final String DATA_DIR = "pos_data";

    public POSSystem() {
        this.products = new HashMap<>();
        this.salesHistory = new ArrayList<>();
        this.returnHistory = new ArrayList<>();
        createDataDirectory();
        loadData();
        initializeProducts();
    }

    private void createDataDirectory() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Failed to create data directory: " + e.getMessage());
        }
    }

    private void loadData() {
        loadProducts();
        loadSalesHistory();
        loadReturnHistory();
    }

    @SuppressWarnings("unchecked")
    private void loadProducts() {
        File file = new File(DATA_DIR, PRODUCTS_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                products = (HashMap<String, Product>) ois.readObject();
                System.out.println("Loaded " + products.size() + " products from file");
            } catch (Exception e) {
                System.err.println("Error loading products: " + e.getMessage());
                products = new HashMap<>();
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void loadSalesHistory() {
        File file = new File(DATA_DIR, SALES_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                salesHistory = (ArrayList<Transaction>) ois.readObject();
                System.out.println("Loaded " + salesHistory.size() + " sales records");
            } catch (Exception e) {
                System.err.println("Error loading sales history: " + e.getMessage());
                salesHistory = new ArrayList<>();
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void loadReturnHistory() {
        File file = new File(DATA_DIR, RETURNS_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                returnHistory = (ArrayList<Transaction>) ois.readObject();
                System.out.println("Loaded " + returnHistory.size() + " return records");
            } catch (Exception e) {
                System.err.println("Error loading return history: " + e.getMessage());
                returnHistory = new ArrayList<>();
            }
        }
    }

    public void saveData() {
        saveProducts();
        saveSalesHistory();
        saveReturnHistory();
        System.out.println("All data saved successfully");
    }

    private void saveProducts() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(new File(DATA_DIR, PRODUCTS_FILE)))) {
            oos.writeObject(new HashMap<>(products));
            System.out.println("Products saved: " + products.size() + " items");
        } catch (IOException e) {
            System.err.println("Error saving products: " + e.getMessage());
        }
    }

    private void saveSalesHistory() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(new File(DATA_DIR, SALES_FILE)))) {
            oos.writeObject(new ArrayList<>(salesHistory));
            System.out.println("Sales history saved: " + salesHistory.size() + " records");
        } catch (IOException e) {
            System.err.println("Error saving sales history: " + e.getMessage());
        }
    }

    private void saveReturnHistory() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(new File(DATA_DIR, RETURNS_FILE)))) {
            oos.writeObject(new ArrayList<>(returnHistory));
            System.out.println("Return history saved: " + returnHistory.size() + " records");
        } catch (IOException e) {
            System.err.println("Error saving return history: " + e.getMessage());
        }
    }

    private void initializeProducts() {
        if (products.isEmpty()) {
            products.put("001", new Product("001", "Mineral Water", 2.0, 100));
            products.put("002", new Product("002", "Cola", 3.5, 50));
            products.put("003", new Product("003", "Potato Chips", 5.0, 30));
            products.put("004", new Product("004", "Chocolate", 8.0, 20));
            products.put("005", new Product("005", "Bread", 4.5, 40));
            products.put("006", new Product("006", "Fruit Juice", 6.0, 25));
            products.put("007", new Product("007", "Biscuits", 4.0, 35));
            products.put("008", new Product("008", "Milk", 5.5, 20));
            products.put("009", new Product("009", "Coffee", 12.0, 15));
            products.put("010", new Product("010", "Tea Drink", 4.5, 30));
            System.out.println("Initialized default products");
            saveProducts();
        }
    }

    public void recordSale(List<SaleItem> items, double totalAmount) {
        Transaction transaction = new Transaction("SALE", new ArrayList<>(items), totalAmount);
        salesHistory.add(transaction);

        for (SaleItem item : items) {
            updateProductStock(item.getProduct().getProductId(), -item.getQuantity());
        }

        System.out.println("Sale recorded: " + transaction.getTransactionId());
        saveData();
    }

    public boolean processReturn(String originalTransactionId, List<SaleItem> returnItems, double refundAmount, String refundMethod) {
        Transaction originalSale = findSaleTransaction(originalTransactionId);
        if (originalSale == null) {
            return false;
        }

        Map<String, Integer> originalQuantities = new HashMap<>();
        for (SaleItem originalItem : originalSale.getItems()) {
            originalQuantities.put(originalItem.getProduct().getProductId(), originalItem.getQuantity());
        }

        Map<String, Integer> alreadyReturned = new HashMap<>();
        for (Transaction returnTxn : returnHistory) {
            if (returnTxn.getOriginalTransactionId() != null && returnTxn.getOriginalTransactionId().equals(originalTransactionId)) {
                for (SaleItem returnedItem : returnTxn.getItems()) {
                    String pid = returnedItem.getProduct().getProductId();
                    alreadyReturned.put(pid, alreadyReturned.getOrDefault(pid, 0) + returnedItem.getQuantity());
                }
            }
        }

        for (SaleItem returnItem : returnItems) {
            String productId = returnItem.getProduct().getProductId();
            int originalQty = originalQuantities.getOrDefault(productId, 0);
            int alreadyReturnedQty = alreadyReturned.getOrDefault(productId, 0);
            int requestedReturnQty = returnItem.getQuantity();

            if (originalQty == 0) {
                return false;
            }

            if (alreadyReturnedQty + requestedReturnQty > originalQty) {
                return false;
            }
        }

        Transaction returnTransaction = new Transaction("RETURN", new ArrayList<>(returnItems), refundAmount);
        returnTransaction.setOriginalTransactionId(originalTransactionId);
        returnTransaction.setRefundMethod(refundMethod);
        returnHistory.add(returnTransaction);

        for (SaleItem item : returnItems) {
            updateProductStock(item.getProduct().getProductId(), item.getQuantity());
        }

        saveData();
        return true;
    }

    public int getAvailableReturnQuantity(String transactionId, String productId) {
        Transaction originalSale = findSaleTransaction(transactionId);
        if (originalSale == null) return 0;

        int originalQty = 0;
        for (SaleItem item : originalSale.getItems()) {
            if (item.getProduct().getProductId().equals(productId)) {
                originalQty = item.getQuantity();
                break;
            }
        }

        if (originalQty == 0) return 0;

        int alreadyReturned = 0;
        for (Transaction returnTxn : returnHistory) {
            if (returnTxn.getOriginalTransactionId() != null && returnTxn.getOriginalTransactionId().equals(transactionId)) {
                for (SaleItem returnedItem : returnTxn.getItems()) {
                    if (returnedItem.getProduct().getProductId().equals(productId)) {
                        alreadyReturned += returnedItem.getQuantity();
                    }
                }
            }
        }

        return originalQty - alreadyReturned;
    }

    public boolean isProductInOriginalOrder(String transactionId, String productId) {
        Transaction originalSale = findSaleTransaction(transactionId);
        if (originalSale == null) return false;

        for (SaleItem item : originalSale.getItems()) {
            if (item.getProduct().getProductId().equals(productId)) {
                return true;
            }
        }
        return false;
    }

    public Transaction findSaleTransaction(String transactionId) {
        for (Transaction transaction : salesHistory) {
            if (transaction.getTransactionId().equals(transactionId)) {
                return transaction;
            }
        }
        return null;
    }

    public void addNewProduct(String productId, String name, double price, int stock) {
        if (!products.containsKey(productId)) {
            products.put(productId, new Product(productId, name, price, stock));
            saveProducts();
            System.out.println("New product added and saved: " + name);
        } else {
            System.out.println("Product ID already exists: " + productId);
        }
    }

    public void updateProductStock(String productId, int quantityChange) {
        Product product = products.get(productId);
        if (product != null) {
            int newStock = product.getStock() + quantityChange;
            if (newStock >= 0) {
                product.setStock(newStock);
            }
        }
    }

    public void saveAllDataNow() {
        saveData();
    }

    public void exportDataToCSV() {
        exportProductsToCSV();
        exportSalesToCSV();
        exportReturnsToCSV();
    }

    private void exportProductsToCSV() {
        try (PrintWriter writer = new PrintWriter(new File(DATA_DIR, "products.csv"))) {
            writer.println("ProductID,Name,Price,Stock");
            for (Product product : products.values()) {
                writer.println(String.format("%s,%s,%.2f,%d",
                        product.getProductId(),
                        product.getName(),
                        product.getPrice(),
                        product.getStock()));
            }
            System.out.println("Products exported to CSV");
        } catch (IOException e) {
            System.err.println("Error exporting products to CSV: " + e.getMessage());
        }
    }

    private void exportSalesToCSV() {
        try (PrintWriter writer = new PrintWriter(new File(DATA_DIR, "sales.csv"))) {
            writer.println("TransactionID,Type,DateTime,TotalAmount,ItemCount");
            for (Transaction transaction : salesHistory) {
                writer.println(String.format("%s,%s,%s,%.2f,%d",
                        transaction.getTransactionId(),
                        transaction.getType(),
                        transaction.getTimestamp(),
                        transaction.getTotalAmount(),
                        transaction.getItems().size()));
            }
            System.out.println("Sales exported to CSV");
        } catch (IOException e) {
            System.err.println("Error exporting sales to CSV: " + e.getMessage());
        }
    }

    private void exportReturnsToCSV() {
        try (PrintWriter writer = new PrintWriter(new File(DATA_DIR, "returns.csv"))) {
            writer.println("TransactionID,OriginalTransactionID,DateTime,TotalAmount,ItemCount,RefundMethod");
            for (Transaction transaction : returnHistory) {
                writer.println(String.format("%s,%s,%s,%.2f,%d,%s",
                        transaction.getTransactionId(),
                        transaction.getOriginalTransactionId(),
                        transaction.getTimestamp(),
                        transaction.getTotalAmount(),
                        transaction.getItems().size(),
                        transaction.getRefundMethod()));
            }
            System.out.println("Returns exported to CSV");
        } catch (IOException e) {
            System.err.println("Error exporting returns to CSV: " + e.getMessage());
        }
    }

    public Map<String, Product> getProducts() {
        return new HashMap<>(products);
    }

    public Product getProductById(String productId) {
        return products.get(productId);
    }

    public List<Transaction> getSalesHistory() {
        return new ArrayList<>(salesHistory);
    }

    public List<Transaction> getReturnHistory() {
        return new ArrayList<>(returnHistory);
    }

    public int getProductCount() {
        return products.size();
    }

    public int getSaleCount() {
        return salesHistory.size();
    }

    public int getReturnCount() {
        return returnHistory.size();
    }

    public double getTotalSales() {
        return salesHistory.stream()
                .filter(t -> "SALE".equals(t.getType()))
                .mapToDouble(Transaction::getTotalAmount)
                .sum();
    }

    public int getTotalTransactions() {
        return salesHistory.size() + returnHistory.size();
    }

    public double getNetSales() {
        double sales = getTotalSales();
        double returns = returnHistory.stream()
                .filter(t -> "RETURN".equals(t.getType()))
                .mapToDouble(Transaction::getTotalAmount)
                .sum();
        return sales - returns;
    }

    public String generateSalesReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== Sales Report ===\n");
        report.append("Total Sales: ").append(salesHistory.size()).append("\n");
        report.append("Total Returns: ").append(returnHistory.size()).append("\n");
        report.append("Total Sales Amount: ¥").append(String.format("%.2f", getTotalSales())).append("\n");
        report.append("Net Sales: ¥").append(String.format("%.2f", getNetSales())).append("\n");
        return report.toString();
    }

    public List<Product> getLowStockProducts(int threshold) {
        List<Product> lowStock = new ArrayList<>();
        for (Product product : products.values()) {
            if (product.getStock() <= threshold) {
                lowStock.add(product);
            }
        }
        return lowStock;
    }
}