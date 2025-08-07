package Activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.madproject.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    EditText emailET, passET;
    Button loginBtn;
    TextView registerLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login); // Make sure this layout is correct

        emailET = findViewById(R.id.email);
        passET = findViewById(R.id.pass);
        loginBtn = findViewById(R.id.loginbtn);
        registerLink = findViewById(R.id.registerlink);

        loginBtn.setOnClickListener(v -> {
            String email = emailET.getText().toString();
            String password = passET.getText().toString();

            if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailET.setError("Enter a valid email");
                return;
            }

            if (TextUtils.isEmpty(password)) {
                passET.setError("Password is required");
                return;
            }

            loginUser(email, password);
        });

        registerLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    // In LoginActivity.java, modify the loginUser method:
    private void loginUser(String email, String password) {
        String url = "http://10.0.2.2/ecommerce/login.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String status = jsonObject.getString("status");

                        if (status.equals("success")) {
                            JSONObject userObject = jsonObject.getJSONObject("user");

                            String userId = userObject.getString("user_id");
                            String userName = userObject.getString("user_name");
                            String userEmail = userObject.getString("user_email");

                            Toast.makeText(getApplicationContext(), "Welcome, " + userName, Toast.LENGTH_LONG).show();

                            // Store user data in SharedPreferences
                            SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(LoginActivity.this);
                            SharedPreferences.Editor editor = preferences.edit();
                            editor.putString("uid", userId);
                            editor.putString("uname", userName);
                            editor.putString("uemail", userEmail);
                            editor.putBoolean("isLoggedIn", true); // Add this flag
                            editor.apply();

                            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            String message = jsonObject.getString("message");
                            Toast.makeText(getApplicationContext(), message, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(getApplicationContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(getApplicationContext(), "Error: " + error.getMessage(), Toast.LENGTH_LONG).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("uemail", email);
                params.put("upass", password);
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());
        requestQueue.add(stringRequest);
    }


}
