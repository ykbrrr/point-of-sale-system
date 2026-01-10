public class SaleItem {
    private Product product;
    private int quantity;
    private double subtotal;

    public SaleItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        this.subtotal = product.getPrice() * quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }



    // Getters
    public Product getProduct() { return product; }

    public int getQuantity() {
        return quantity;
    }

    public double getSubtotal() {
        return product.getPrice() * quantity;
    }

    @Override
    public String toString() {
        return String.format("%s × %d = ¥%.2f",
                product.getName(), quantity, subtotal);
    }
}