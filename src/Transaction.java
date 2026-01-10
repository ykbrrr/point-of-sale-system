import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Transaction {
    private String transactionId;
    private String type; // "SALE" 或 "RETURN"
    private List<SaleItem> items;
    private double totalAmount;
    private LocalDateTime timestamp;
    private String originalTransactionId;

    public Transaction(String type, List<SaleItem> items, double totalAmount) {
        this.transactionId = generateTransactionId();
        this.type = type;
        this.items = items;
        this.totalAmount = totalAmount;
        this.timestamp = LocalDateTime.now();
    }

    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis();
    }

    // Getters
    public String getTransactionId() { return transactionId; }
    public String getType() { return type; }
    public List<SaleItem> getItems() { return items; }
    public double getTotalAmount() { return totalAmount; }
    public LocalDateTime getTimestamp() { return timestamp; }

    public String getFormattedTimestamp() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return timestamp.format(formatter);
    }

    public String getOriginalTransactionId() {
        return originalTransactionId;
    }


}