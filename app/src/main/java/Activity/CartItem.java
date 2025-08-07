package Activity;

public class CartItem {
    private int product_id;
    private String product_name;
    private String product_image;
    private double product_price;
    private int quantity;

    // Getters and Setters
    public int getProduct_id() { return product_id; }
    public void setProduct_id(int product_id) { this.product_id = product_id; }

    public String getProduct_name() { return product_name; }
    public void setProduct_name(String product_name) { this.product_name = product_name; }

    public String getProduct_image() {
        String baseUrl = "http://10.0.2.2/MadProject/admin/assets/products/";
        return baseUrl + product_image;
    }
    public void setProduct_image(String product_image) { this.product_image = product_image; }

    public double getProduct_price() { return product_price; }
    public void setProduct_price(double product_price) { this.product_price = product_price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
