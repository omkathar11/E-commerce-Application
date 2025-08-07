package Activity;

public class Product {
    private int product_id;
    private String product_name;
    private float product_rating;
    private double product_price;
    private int product_number;
    private String product_image;

    public void setProduct_id(int product_id) {
        this.product_id = product_id;
    }

    public void setProduct_name(String product_name) {
        this.product_name = product_name;
    }

    public void setProduct_rating(float product_rating) {
        this.product_rating = product_rating;
    }

    public void setProduct_price(double product_price) {
        this.product_price = product_price;
    }

    public void setProduct_number(int product_number) {
        this.product_number = product_number;
    }

    public void setProduct_image(String product_image) {
        this.product_image = product_image;
    }

    // Getters
    public int getProduct_id() { return product_id; }
    public String getProduct_name() { return product_name; }
    public float getProduct_rating() { return product_rating; }
    public double getProduct_price() { return product_price; }
    public int getProduct_number() { return product_number; }
    public String getProduct_image() {
        String baseUrl = "http://10.0.2.2/MadProject/admin/assets/products/";
        return baseUrl + product_image;
    }



}