import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private String transactionId;
    private String type;  // "SALE" 或 "RETURN"
    private List<SaleItem> items;
    private double totalAmount;
    private LocalDateTime timestamp;

    // 构造函数
    public Transaction(String type, List<SaleItem> items, double totalAmount) {
        this.transactionId = generateTransactionId();
        this.type = type;
        this.items = items;
        this.totalAmount = totalAmount;
        this.timestamp = LocalDateTime.now();
    }

    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }

    // Getters
    public String getTransactionId() { return transactionId; }
    public String getType() { return type; }
    public List<SaleItem> getItems() { return items; }
    public double getTotalAmount() { return totalAmount; }
    public LocalDateTime getTimestamp() { return timestamp; }

    // Setters
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public void setType(String type) { this.type = type; }
    public void setItems(List<SaleItem> items) { this.items = items; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}