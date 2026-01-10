import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private String transactionId;
    private String type;
    private String originalTransactionId;
    private String refundMethod;
    private List<SaleItem> items;
    private double totalAmount;
    private LocalDateTime timestamp;

    public Transaction(String type, List<SaleItem> items, double totalAmount) {
        this.transactionId = "TXN" + System.currentTimeMillis() + (int)(Math.random() * 1000);
        this.type = type;
        this.items = items;
        this.totalAmount = totalAmount;
        this.timestamp = LocalDateTime.now();
    }

    public String getTransactionId() { return transactionId; }
    public String getType() { return type; }
    public String getOriginalTransactionId() { return originalTransactionId; }
    public String getRefundMethod() { return refundMethod; }
    public List<SaleItem> getItems() { return items; }
    public double getTotalAmount() { return totalAmount; }
    public LocalDateTime getTimestamp() { return timestamp; }

    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public void setType(String type) { this.type = type; }
    public void setOriginalTransactionId(String originalTransactionId) { this.originalTransactionId = originalTransactionId; }
    public void setRefundMethod(String refundMethod) { this.refundMethod = refundMethod; }
    public void setItems(List<SaleItem> items) { this.items = items; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}