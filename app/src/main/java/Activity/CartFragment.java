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

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class CartFragment extends Fragment implements CartAdapter.OnCartChangeListener {

    RecyclerView recyclerView;
    CartAdapter adapter;
    List<CartItem> cartItems;

    TextView subtotalTV, deliveryTV, totalTaxTV, totalTV;

    final double DELIVERY_CHARGE = 40.0;
    final double TAX_PERCENT = 0.05;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        ImageButton backButton = view.findViewById(R.id.imagebtn);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Replace CartFragment with HomeFragment
                FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
                transaction.replace(R.id.framelayout, new HomeFragment());
                transaction.commit();
            }
        });


        recyclerView = view.findViewById(R.id.cartRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        cartItems = new ArrayList<>();
        adapter = new CartAdapter(getContext(), cartItems);
        adapter.setOnCartChangeListener(this); // Set listener
        recyclerView.setAdapter(adapter);

        subtotalTV = view.findViewById(R.id.subtotal);
        deliveryTV = view.findViewById(R.id.delivery);
        totalTaxTV = view.findViewById(R.id.totaltax);
        totalTV = view.findViewById(R.id.total);

        fetchCartItems();

        return view;
    }

    // In CartFragment.java, ensure fetchCartItems is correct:
    private void fetchCartItems() {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(requireContext());
        String uid = sharedPreferences.getString("uid", "");

        if (uid.isEmpty()) {
            Toast.makeText(getContext(), "Please login to view cart", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "http://10.0.2.2/ecommerce/get_cart_products.php?user_id=" + uid;

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    cartItems.clear();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            CartItem item = new CartItem();
                            item.setProduct_id(obj.getInt("product_id"));
                            item.setProduct_name(obj.getString("product_name"));
                            item.setProduct_price(obj.getDouble("product_price"));
                            item.setProduct_image(obj.getString("product_image"));
                            item.setQuantity(obj.getInt("quantity"));
                            cartItems.add(item);
                        }
                        adapter.notifyDataSetChanged();
                        calculateTotal();
                    } catch (Exception e) {
                        Toast.makeText(getContext(), "Error parsing cart items", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(getContext(), "Error loading cart: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        );

        Volley.newRequestQueue(getContext()).add(request);
    }
    @Override
    public void onCartChanged() {
        calculateTotal();
    }

    private void calculateTotal() {
        double subtotal = 0.0;
        for (CartItem item : cartItems) {
            subtotal += item.getProduct_price() * item.getQuantity();
        }

        double tax = subtotal * TAX_PERCENT;
        double total = subtotal + DELIVERY_CHARGE + tax;

        subtotalTV.setText("₹" + String.format("%.2f", subtotal));
        deliveryTV.setText("₹" + String.format("%.2f", DELIVERY_CHARGE));
        totalTaxTV.setText("₹" + String.format("%.2f", tax));
        totalTV.setText("₹" + String.format("%.2f", total));
    }
}
