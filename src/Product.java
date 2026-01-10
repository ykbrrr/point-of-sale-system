import java.io.Serializable;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;  // 添加序列化版本号

    private String productId;
    private String name;
    private double price;
    private int stock;

    // 构造函数
    public Product(String productId, String name, double price, int stock) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    // Getters 和 Setters
    public String getProductId() { return productId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }

    public void setStock(int stock) { this.stock = stock; }

    // 可选：添加setQuantity方法
    public void setQuantity(int quantity) {
        // 如果需要的话
    }
}