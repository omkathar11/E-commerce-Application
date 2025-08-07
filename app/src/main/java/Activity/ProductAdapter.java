package Activity;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.example.madproject.R;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface RecyclerViewClickListener {
        void onItemClick(Product product);
    }

    private RecyclerViewClickListener listener;
    private Context context;
    private List<Product> productList;
    private RequestQueue requestQueue;
    private int userId = 1; // Replace with actual user ID from session

    public ProductAdapter(Context context, List<Product> productList, RecyclerViewClickListener listener) {
        this.context = context;
        this.productList = productList;
        this.listener = listener;
        this.requestQueue = Volley.newRequestQueue(context);
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.products, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        holder.title.setText(product.getProduct_name());
        holder.price.setText("₹" + product.getProduct_price());
        holder.rating.setText(String.valueOf(product.getProduct_rating()));
        holder.cartNumber.setText(String.valueOf(product.getProduct_number()));

        Glide.with(context).load(product.getProduct_image()).into(holder.pic);

        // Set click listener for the entire item
        holder.itemView.setOnClickListener(v -> listener.onItemClick(product));

        // Set click listener for wishlist button
        holder.wishlist.setOnClickListener(v -> toggleWishlist(product, holder.wishlist));

        // Check initial wishlist status (you might want to implement this)
        // checkWishlistStatus(product, holder.wishlist);
    }

    private void toggleWishlist(Product product, ImageView wishlistButton) {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        String uid = sharedPreferences.getString("uid", "");

        if (uid.isEmpty()) {
            Toast.makeText(context, "Please login to add to wishlist", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "http://10.0.2.2/ecommerce/wishlist_operations.php?action=add&user_id=" + uid + "&product_id=" + product.getProduct_id();

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if (jsonResponse.getBoolean("success")) {
                            wishlistButton.setBackgroundResource(R.drawable.heart);
                            Toast.makeText(context, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();

                            // Debug: Log the successful addition
                            Log.d("Wishlist", "Added to wishlist: " + jsonResponse.toString());
                        } else {
                            Toast.makeText(context, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(context, "Error parsing response", Toast.LENGTH_SHORT).show();
                        Log.e("Wishlist", "Error parsing response", e);
                    }
                },
                error -> {
                    Toast.makeText(context, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("Wishlist", "Network error", error);
                }
        );

        requestQueue.add(request);
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView title, price, rating, cartNumber;
        ImageView pic, wishlist;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            price = itemView.findViewById(R.id.price);
            rating = itemView.findViewById(R.id.rating);
            cartNumber = itemView.findViewById(R.id.cartnumber);
            pic = itemView.findViewById(R.id.pic);
            wishlist = itemView.findViewById(R.id.wishlist);
        }
    }
}