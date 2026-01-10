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
        loadData();  // 先加载数据
        initializeProducts();  // 如果加载失败才初始化默认产品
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
        // 只有在没有加载到产品时才初始化默认产品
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
            saveProducts(); // 保存初始化的产品
        }
    }

    // 修改recordSale方法，自动保存
    public void recordSale(List<SaleItem> items, double totalAmount) {
        Transaction transaction = new Transaction("SALE", new ArrayList<>(items), totalAmount);
        salesHistory.add(transaction);

        for (SaleItem item : items) {
            updateProductStock(item.getProduct().getProductId(), -item.getQuantity());
        }

        System.out.println("Sale recorded: " + transaction.getTransactionId());
        saveData(); // 自动保存
    }

    // 修改recordReturn方法，自动保存
    public void recordReturn(List<SaleItem> returnItems, double returnAmount) {
        Transaction returnTransaction = new Transaction("RETURN", new ArrayList<>(returnItems), returnAmount);
        returnHistory.add(returnTransaction);

        for (SaleItem item : returnItems) {
            updateProductStock(item.getProduct().getProductId(), item.getQuantity());
        }

        System.out.println("Return recorded: " + returnTransaction.getTransactionId());
        saveData(); // 自动保存
    }

    // 修改addNewProduct方法，自动保存
    public void addNewProduct(String productId, String name, double price, int stock) {
        if (!products.containsKey(productId)) {
            products.put(productId, new Product(productId, name, price, stock));
            saveProducts(); // 保存新产品
            System.out.println("New product added and saved: " + name);
        } else {
            System.out.println("Product ID already exists: " + productId);
        }
    }

    // 修改updateProductStock方法
    public void updateProductStock(String productId, int quantityChange) {
        Product product = products.get(productId);
        if (product != null) {
            int newStock = product.getStock() + quantityChange;
            if (newStock >= 0) {
                product.setStock(newStock);
                // 不自动保存，避免频繁IO操作
            }
        }
    }

    // 添加手动保存方法
    public void saveAllDataNow() {
        saveData();
    }

    // 添加导出数据为CSV的方法（可选功能）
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

    // 添加窗口关闭监听器
    public static void setupAutoSaveOnExit(JFrame frame, POSSystem posSystem) {
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(frame,
                        "Save all data before closing?",
                        "Confirm Exit",
                        JOptionPane.YES_NO_CANCEL_OPTION);

                if (option == JOptionPane.YES_OPTION) {
                    posSystem.saveAllDataNow();
                    JOptionPane.showMessageDialog(frame, "Data saved successfully!");
                    frame.dispose();
                    System.exit(0);
                } else if (option == JOptionPane.NO_OPTION) {
                    frame.dispose();
                    System.exit(0);
                }
                // CANCEL选项不做任何操作
            }

            @Override
            public void windowOpened(WindowEvent e) {
                // 程序启动时显示加载信息
                System.out.println("POS System started. Data loaded from storage.");
            }
        });
    }

    // 添加获取数据统计的方法
    public int getProductCount() {
        return products.size();
    }

    public int getSaleCount() {
        return salesHistory.size();
    }

    public int getReturnCount() {
        return returnHistory.size();
    }

    // 在POSSystem类的末尾添加以下方法
    public List<Transaction> getSalesHistory() {
        return new ArrayList<>(salesHistory);
    }

    public List<Transaction> getReturnHistory() {
        return new ArrayList<>(returnHistory);
    }

    private void exportReturnsToCSV() {
        try (PrintWriter writer = new PrintWriter(new File(DATA_DIR, "returns.csv"))) {
            writer.println("TransactionID,Type,DateTime,TotalAmount,ItemCount");
            for (Transaction transaction : returnHistory) {
                writer.println(String.format("%s,%s,%s,%.2f,%d",
                        transaction.getTransactionId(),
                        transaction.getType(),
                        transaction.getTimestamp(),
                        transaction.getTotalAmount(),
                        transaction.getItems().size()));
            }
            System.out.println("Returns exported to CSV");
        } catch (IOException e) {
            System.err.println("Error exporting returns to CSV: " + e.getMessage());
        }
    }


    // 1. 获取所有产品
    public Map<String, Product> getProducts() {
        return Collections.unmodifiableMap(products);
    }

    // 2. 根据ID获取产品
    public Product getProductById(String productId) {
        return products.get(productId);
    }

    // 3. 获取总销售额
    public double getTotalSales() {
        return salesHistory.stream()
                .filter(t -> "SALE".equals(t.getType()))
                .mapToDouble(Transaction::getTotalAmount)
                .sum();
    }

    // 4. 获取总交易数
    public int getTotalTransactions() {
        return salesHistory.size() + returnHistory.size();
    }

    // 5. 获取净销售额
    public double getNetSales() {
        double totalSales = salesHistory.stream()
                .filter(t -> "SALE".equals(t.getType()))
                .mapToDouble(Transaction::getTotalAmount)
                .sum();

        double totalReturns = returnHistory.stream()
                .filter(t -> "RETURN".equals(t.getType()))
                .mapToDouble(Transaction::getTotalAmount)
                .sum();

        return totalSales - totalReturns;
    }

    // 6. 生成销售报告
    public String generateSalesReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== POS System Sales Report ===\n");
        report.append("Generated at: ").append(java.time.LocalDateTime.now()).append("\n");
        report.append("Total Sales Count: ").append(salesHistory.size()).append("\n");
        report.append("Total Returns Count: ").append(returnHistory.size()).append("\n");
        report.append("Total Sales Amount: ¥").append(String.format("%.2f", getTotalSales())).append("\n");
        report.append("Total Returns Amount: ¥").append(String.format("%.2f",
                returnHistory.stream()
                        .filter(t -> "RETURN".equals(t.getType()))
                        .mapToDouble(Transaction::getTotalAmount)
                        .sum())).append("\n");
        report.append("Net Sales: ¥").append(String.format("%.2f", getNetSales())).append("\n");

        // 添加低库存警告
        List<Product> lowStock = getLowStockProducts(10);
        if (!lowStock.isEmpty()) {
            report.append("\n=== Low Stock Alert ===\n");
            for (Product product : lowStock) {
                report.append(String.format("%s: Only %d items left\n",
                        product.getName(), product.getStock()));
            }
        }

        return report.toString();
    }

    // 7. 获取低库存产品
    public List<Product> getLowStockProducts(int threshold) {
        List<Product> lowStockProducts = new ArrayList<>();
        for (Product product : products.values()) {
            if (product.getStock() <= threshold) {
                lowStockProducts.add(product);
            }
        }
        return lowStockProducts;
    }

}