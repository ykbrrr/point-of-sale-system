import java.time.LocalDateTime;
import java.util.List;

// 新增退货记录类
public class ReturnTransaction {
    private String returnId;
    private String originalSaleId; // 关联原始销售记录
    private LocalDateTime returnTime;
    private List<SaleItem> returnItems;
    private double refundAmount;
    private String returnReason;
    private String refundMethod; // CASH, CREDIT_CARD, ORIGINAL


    public String getReturnId() {
        return returnId;
    }

    public void setReturnId(String returnId) {
        this.returnId = returnId;
    }

    public String getOriginalSaleId() {
        return originalSaleId;
    }

    public void setOriginalSaleId(String originalSaleId) {
        this.originalSaleId = originalSaleId;
    }

    public LocalDateTime getReturnTime() {
        return returnTime;
    }

    public void setReturnTime(LocalDateTime returnTime) {
        this.returnTime = returnTime;
    }

    public List<SaleItem> getReturnItems() {
        return returnItems;
    }

    public void setReturnItems(List<SaleItem> returnItems) {
        this.returnItems = returnItems;
    }

    public double getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(double refundAmount) {
        this.refundAmount = refundAmount;
    }

    public String getReturnReason() {
        return returnReason;
    }

    public void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
    }

    public String getRefundMethod() {
        return refundMethod;
    }

    public void setRefundMethod(String refundMethod) {
        this.refundMethod = refundMethod;
    }
}

