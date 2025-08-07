package Activity;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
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

import java.util.List;

public class WishlistAdapter extends RecyclerView.Adapter<WishlistAdapter.WishlistViewHolder> {

    public interface OnWishlistChangeListener {
        void onWishlistChanged();
    }

    private Context context;
    private List<Product> wishlistItems;
    private RequestQueue requestQueue;
    private OnWishlistChangeListener listener;
    private SharedPreferences sharedPreferences;

    public WishlistAdapter(Context context, List<Product> wishlistItems) {
        this.context = context;
        this.wishlistItems = wishlistItems;
        this.requestQueue = Volley.newRequestQueue(context);
        this.sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
    }

    public void setOnWishlistChangeListener(OnWishlistChangeListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public WishlistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.wishlist_item, parent, false);
        return new WishlistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WishlistViewHolder holder, int position) {
        Product product = wishlistItems.get(position);

        holder.title.setText(product.getProduct_name());
        holder.price.setText("Price: ₹" + product.getProduct_price());
        Glide.with(context).load(product.getProduct_image()).into(holder.pic);

        // Set click listener for remove button
        holder.removeButton.setOnClickListener(v -> {
            String uid = sharedPreferences.getString("uid", "");
            if (uid.isEmpty()) {
                Toast.makeText(context, "Please login to modify wishlist", Toast.LENGTH_SHORT).show();
                return;
            }
            removeFromWishlist(uid, product.getProduct_id(), position);
        });
    }

    private void removeFromWishlist(String userId, int productId, int position) {
        String url = "http://10.0.2.2/ecommerce/wishlist_operations.php?action=remove&user_id=" + userId + "&product_id=" + productId;

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    wishlistItems.remove(position);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, wishlistItems.size());
                    if (listener != null) {
                        listener.onWishlistChanged();
                    }
                    Toast.makeText(context, "Removed from wishlist", Toast.LENGTH_SHORT).show();
                },
                error -> Toast.makeText(context, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        );

        requestQueue.add(request);
    }

    @Override
    public int getItemCount() {
        return wishlistItems.size();
    }

    public static class WishlistViewHolder extends RecyclerView.ViewHolder {
        TextView title, price;
        ImageView pic;
        ImageButton removeButton;

        public WishlistViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            price = itemView.findViewById(R.id.price);
            pic = itemView.findViewById(R.id.pic);
            removeButton = itemView.findViewById(R.id.removeButton);
        }
    }
}