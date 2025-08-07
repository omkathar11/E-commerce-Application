package Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;
import androidx.preference.PreferenceManager;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.example.madproject.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ProductDetailsActivity extends AppCompatActivity {

    TextView titleTxt, priceTxt, ratingTxt, reviewTxt, descriptionTxt;
    ImageView itemPic;
    Button buyBtn, cartbtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_details);

        ImageButton backButton = findViewById(R.id.backbtn);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Finish the current activity and go back to the previous screen (e.g., HomeFragment)
                finish();
            }
        });

        titleTxt = findViewById(R.id.titleTxt);
        priceTxt = findViewById(R.id.priceTxt);
        ratingTxt = findViewById(R.id.ratingTxt);
        reviewTxt = findViewById(R.id.reviewTxt);
        descriptionTxt = findViewById(R.id.descriptionTxt);
        itemPic = findViewById(R.id.itemPic);
        buyBtn = findViewById(R.id.buyBtn);
        cartbtn = findViewById(R.id.cartbtn);

        // Get product data from intent
        String name = getIntent().getStringExtra("product_name");
        double price = getIntent().getDoubleExtra("product_price", 0);
        float rating = getIntent().getFloatExtra("product_rating", 0);
        int reviews = getIntent().getIntExtra("product_number", 0);
        String image = getIntent().getStringExtra("product_image");

        titleTxt.setText(name);
        priceTxt.setText("₹" + price);
        ratingTxt.setText(String.valueOf(rating));
        reviewTxt.setText(String.valueOf(reviews));
        descriptionTxt.setText("This is a great product called " + name + ". You'll love it!");

        Glide.with(this).load(image).into(itemPic);
        // In ProductDetailsActivity.java, modify the cartbtn onClickListener:
        cartbtn.setOnClickListener(v -> {
            // Get user ID from SharedPreferences
            SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
            String userId = sharedPreferences.getString("uid", "");

            if (userId.isEmpty()) {
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                return;
            }

            int productId = getIntent().getIntExtra("product_id", -1);
            if (productId == -1) {
                Toast.makeText(this, "Product error", Toast.LENGTH_SHORT).show();
                return;
            }

            String url = "http://10.0.2.2/ecommerce/add_to_cart.php";

            // Create request body
            JSONObject jsonBody = new JSONObject();
            try {
                jsonBody.put("product_id", productId);
                jsonBody.put("user_id", userId);
                jsonBody.put("quantity", 1);
            } catch (JSONException e) {
                e.printStackTrace();
            }

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    url,
                    jsonBody,
                    response -> {
                        try {
                            Log.d("CART_RESPONSE", response.toString());
                            if (response.getString("status").equals("success")) {
                                Toast.makeText(this, response.getString("message"), Toast.LENGTH_SHORT).show();

                                // Refresh cart by navigating to Home with cart open
                                Intent intent = new Intent(this, HomeActivity.class);
                                intent.putExtra("open_cart", true);
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(this, response.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            Log.e("CART_ERROR", "JSON parsing error", e);
                            Toast.makeText(this, "Error processing response", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        String errorMsg = "Network error";
                        if (error.networkResponse != null && error.networkResponse.data != null) {
                            errorMsg = new String(error.networkResponse.data);
                        }
                        Log.e("CART_ERROR", errorMsg, error);
                        Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show();
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            // Add to request queue
            request.setRetryPolicy(new DefaultRetryPolicy(
                    10000,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

            RequestQueue queue = Volley.newRequestQueue(this);
            queue.add(request);
        });

    }
}
