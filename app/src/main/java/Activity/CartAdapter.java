package Activity;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.madproject.R;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    Context context;
    List<CartItem> cartItems;
    OnCartChangeListener listener;

    public CartAdapter(Context context, List<CartItem> cartItems) {
        this.context = context;
        this.cartItems = cartItems;
    }

    // Setter for listener
    public void setOnCartChangeListener(OnCartChangeListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.cart_item, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItems.get(position);

        holder.title.setText(item.getProduct_name());
        holder.price.setText("₹" + item.getProduct_price());
        holder.numberItem.setText(String.valueOf(item.getQuantity()));
        holder.totalPrice.setText("₹" + (item.getProduct_price() * item.getQuantity()));
        Glide.with(context).load(item.getProduct_image()).into(holder.pic);

        holder.plus.setOnClickListener(v -> {
            item.setQuantity(item.getQuantity() + 1);
            notifyItemChanged(position);
            if (listener != null) listener.onCartChanged(); // Notify fragment
        });

        holder.minus.setOnClickListener(v -> {
            if (item.getQuantity() > 1) {
                item.setQuantity(item.getQuantity() - 1);
                notifyItemChanged(position);
                if (listener != null) listener.onCartChanged(); // Notify fragment
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView title, price, totalPrice, numberItem, plus, minus;
        ImageView pic;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            price = itemView.findViewById(R.id.price);
            totalPrice = itemView.findViewById(R.id.total_price);
            numberItem = itemView.findViewById(R.id.numberitem);
            plus = itemView.findViewById(R.id.plus);
            minus = itemView.findViewById(R.id.minus);
            pic = itemView.findViewById(R.id.pic);
        }
    }

    // Interface for notifying cart updates
    public interface OnCartChangeListener {
        void onCartChanged();
    }
}
