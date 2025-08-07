package Activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.madproject.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;


public class ProfileFragment extends Fragment {

    EditText usernameEdit, emailEdit, passwordEdit;
    Button logoutBtn;// get from intent/sharedPref

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        usernameEdit = view.findViewById(R.id.username_edit);
        emailEdit = view.findViewById(R.id.email_edit);
        passwordEdit = view.findViewById(R.id.password_edit);
        logoutBtn = view.findViewById(R.id.loginbtn);

        // Replace with actual email from shared preference or intent
        SharedPreferences preferences = androidx.preference.PreferenceManager.getDefaultSharedPreferences(getContext());
        String userEmail = preferences.getString("uemail", null);

        fetchUserData(userEmail);

        logoutBtn.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivity(intent);
            getActivity().finish();
        });

        return view;
    }

    private void fetchUserData(String email) {
        String url = "http://10.0.2.2/ecommerce/get_user.php";
        Log.d("ProfileFragment", "Fetching user data for email: " + email);
        Log.d("ProfileFragment", "Request URL: " + url);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d("ProfileFragment", "Response: " + response);
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        if (jsonObject.getString("status").equals("success")) {
                            usernameEdit.setText(jsonObject.getString("name"));
                            emailEdit.setText(jsonObject.getString("email"));
                            passwordEdit.setText(jsonObject.getString("password"));
                        } else {
                            String errorMsg = jsonObject.optString("message", "Unknown error");
                            Toast.makeText(getContext(), "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "JSON Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    String errorMsg = error.getMessage() != null ? error.getMessage() : "Unknown error";
                    Log.e("ProfileFragment", "Volley Error: " + errorMsg);
                    if (error.networkResponse != null) {
                        Log.e("ProfileFragment", "Status code: " + error.networkResponse.statusCode);
                        try {
                            String responseBody = new String(error.networkResponse.data, "utf-8");
                            Log.e("ProfileFragment", "Response body: " + responseBody);
                        } catch (UnsupportedEncodingException e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(getContext(), "Network Error: " + errorMsg, Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("uemail", email);
                Log.d("ProfileFragment", "Params: " + params.toString());
                return params;
            }

            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/x-www-form-urlencoded");
                return headers;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(getContext());
        queue.add(stringRequest);
    }
}
