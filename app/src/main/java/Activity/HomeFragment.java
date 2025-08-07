package Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.example.madproject.R;

import org.json.JSONObject;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    RecyclerView recyclerView;
    List<Product> productList;
    ProductAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerView = view.findViewById(R.id.Popularview);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        productList = new ArrayList<>();

        // Adapter with click listener
        adapter = new ProductAdapter(getContext(), productList, product -> {
            Intent intent = new Intent(getContext(), ProductDetailsActivity.class);
            intent.putExtra("product_id", product.getProduct_id());
            intent.putExtra("product_name", product.getProduct_name());
            intent.putExtra("product_price", product.getProduct_price());
            intent.putExtra("product_rating", product.getProduct_rating());
            intent.putExtra("product_number", product.getProduct_number());
            intent.putExtra("product_image", product.getProduct_image());
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        fetchProducts();

        return view;
    }

    private void fetchProducts() {
        String url = "http://10.0.2.2/ecommerce/get_product.php"; // Change this if you're using a real device

        RequestQueue queue = Volley.newRequestQueue(getContext());

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    productList.clear(); // Clear old data if re-fetching

                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);
                            Product product = new Product();
                            Field[] fields = Product.class.getDeclaredFields();
                            for (Field field : fields) {
                                field.setAccessible(true);
                                String name = field.getName();
                                if (field.getType() == int.class)
                                    field.set(product, obj.getInt(name));
                                else if (field.getType() == float.class)
                                    field.set(product, (float) obj.getDouble(name));
                                else if (field.getType() == double.class)
                                    field.set(product, obj.getDouble(name));
                                else
                                    field.set(product, obj.getString(name));
                            }
                            productList.add(product);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    adapter.notifyDataSetChanged();
                },
                error -> Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        );

        queue.add(request);
    }
}
