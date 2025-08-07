package Activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.example.madproject.R;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class WishlistFragment extends Fragment implements WishlistAdapter.OnWishlistChangeListener {

    private RecyclerView recyclerView;
    private List<Product> wishlistItems;
    private WishlistAdapter adapter;
    private RequestQueue requestQueue;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wishlist, container, false);

        // Back button handling
        ImageButton backButton = view.findViewById(R.id.imagebtn);
        backButton.setOnClickListener(v -> {
            FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
            transaction.replace(R.id.framelayout, new HomeFragment());
            transaction.commit();
        });

        recyclerView = view.findViewById(R.id.cartRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        wishlistItems = new ArrayList<>();
        requestQueue = Volley.newRequestQueue(getContext());

        // Initialize adapter
        adapter = new WishlistAdapter(getContext(), wishlistItems);
        adapter.setOnWishlistChangeListener(this); // Set listener
        recyclerView.setAdapter(adapter);

        fetchWishlist();

        return view;
    }

    private void fetchWishlist() {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(requireContext());
        String uid = sharedPreferences.getString("uid", "");

        if (uid.isEmpty()) {
            Toast.makeText(getContext(), "Please login to view wishlist", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "http://10.0.2.2/ecommerce/wishlist_operations.php?action=get&user_id=" + uid;

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d("Wishlist", "Response: " + response.toString());
                    wishlistItems.clear();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            Product product = new Product();

                            product.setProduct_id(obj.getInt("product_id"));
                            product.setProduct_name(obj.getString("product_name"));
                            product.setProduct_price(obj.getDouble("product_price"));
                            product.setProduct_image(obj.getString("product_image"));

                            wishlistItems.add(product);
                            Log.d("Wishlist", "Added product: " + product.getProduct_name());
                        }
                        adapter.notifyDataSetChanged();

                        if (wishlistItems.isEmpty()) {
                            Toast.makeText(getContext(), "Your wishlist is empty", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(getContext(), "Error parsing wishlist items", Toast.LENGTH_SHORT).show();
                        Log.e("Wishlist", "Parsing error", e);
                    }
                },
                error -> {
                    Toast.makeText(getContext(), "Error loading wishlist: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("Wishlist", "Network error", error);
                }
        );

        requestQueue.add(request);
    }

    @Override
    public void onWishlistChanged() {
        fetchWishlist(); // Refresh when an item is removed
    }

    @Override
    public void onResume() {
        super.onResume();
        fetchWishlist(); // Refresh when fragment becomes visible again
    }
}