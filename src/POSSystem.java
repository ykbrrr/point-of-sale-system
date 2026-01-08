import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class POSSystem {
    private Map<String, Product> products;
    private List<Transaction> salesHistory;
    private List<Transaction> returnHistory;

    public POSSystem() {
        this.products = new HashMap<>();
        this.salesHistory = new ArrayList<>();
        this.returnHistory = new ArrayList<>();
        initializeProducts();
    }

    private void initializeProducts() {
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
    }

    public Map<String, Product> getProducts() {
        return Collections.unmodifiableMap(products);
    }

    public Product getProductById(String productId) {
        return products.get(productId);
    }

    public boolean checkStock(String productId, int quantity) {
        Product product = products.get(productId);
        return product != null && product.getStock() >= quantity;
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

    public void recordSale(List<SaleItem> items, double totalAmount) {
        Transaction transaction = new Transaction("SALE", new ArrayList<>(items), totalAmount);
        salesHistory.add(transaction);

        for (SaleItem item : items) {
            updateProductStock(item.getProduct().getProductId(), -item.getQuantity());
        }

        System.out.println("Sale recorded: " + transaction.getTransactionId());
    }

    public void recordReturn(List<SaleItem> returnItems, double returnAmount) {
        Transaction returnTransaction = new Transaction("RETURN", new ArrayList<>(returnItems), returnAmount);
        returnHistory.add(returnTransaction);

        for (SaleItem item : returnItems) {
            updateProductStock(item.getProduct().getProductId(), item.getQuantity());
        }

        System.out.println("Return recorded: " + returnTransaction.getTransactionId());
    }

    public List<Transaction> getSalesHistory() {
        return Collections.unmodifiableList(salesHistory);
    }

    public List<Transaction> getReturnHistory() {
        return Collections.unmodifiableList(returnHistory);
    }

    public double getTotalSales() {
        return salesHistory.stream()
                .mapToDouble(Transaction::getTotalAmount)
                .sum();
    }

    public double getTotalReturns() {
        return returnHistory.stream()
                .mapToDouble(Transaction::getTotalAmount)
                .sum();
    }

    public double getNetSales() {
        return getTotalSales() - getTotalReturns();
    }

    public int getTotalTransactions() {
        return salesHistory.size() + returnHistory.size();
    }

    public List<Product> getLowStockProducts(int threshold) {
        List<Product> lowStockProducts = new ArrayList<>();
        for (Product product : products.values()) {
            if (product.getStock() <= threshold) {
                lowStockProducts.add(product);
            }
        }
        return lowStockProducts;
    }

    public String generateSalesReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== POS System Sales Report ===\n");
        report.append("Generated at: ").append(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        report.append("Total Sales Count: ").append(salesHistory.size()).append("\n");
        report.append("Total Returns Count: ").append(returnHistory.size()).append("\n");
        report.append("Total Sales Amount: ¥").append(String.format("%.2f", getTotalSales())).append("\n");
        report.append("Total Returns Amount: ¥").append(String.format("%.2f", getTotalReturns())).append("\n");
        report.append("Net Sales: ¥").append(String.format("%.2f", getNetSales())).append("\n");

        List<Product> lowStock = getLowStockProducts(10);
        if (!lowStock.isEmpty()) {
            report.append("\n=== Low Stock Alert ===\n");
            for (Product product : lowStock) {
                report.append(String.format("%s: Only %d items left\n", product.getName(), product.getStock()));
            }
        }

        return report.toString();
    }

    public void addNewProduct(String productId, String name, double price, int stock) {
        if (!products.containsKey(productId)) {
            products.put(productId, new Product(productId, name, price, stock));
            System.out.println("New product added: " + name);
        } else {
            System.out.println("Product ID already exists: " + productId);
        }
    }




    public boolean removeProduct(String productId) {
        if (products.containsKey(productId)) {
            Product removed = products.remove(productId);
            System.out.println("Product removed: " + removed.getName());
            return true;
        }
        return false;
    }
}