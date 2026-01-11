package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class RegisterActivity extends AppCompatActivity {

    EditText Username, Password;
    Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        Username = findViewById(R.id.username);
        Password = findViewById(R.id.password);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String user = Username.getText().toString().trim();
        String pass = Password.getText().toString().trim();

        if (user.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        // Allow HTTP on main thread (for testing)
        android.os.StrictMode.setThreadPolicy(
                new android.os.StrictMode.ThreadPolicy.Builder().permitAll().build()
        );

        try {
            URL url = new URL("http://10.0.2.2/convertisseur/register.php");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);
            conn.setDoInput(true);

            // Create JSON data
            JSONObject json = new JSONObject();
            json.put("username", user);
            json.put("password", pass);

            // Send data
            OutputStream os = conn.getOutputStream();
            os.write(json.toString().getBytes("UTF-8"));
            os.flush();
            os.close();

            // Get response
            int responseCode = conn.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                // Read response
                InputStream inputStream = conn.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject responseJson = new JSONObject(response.toString());
                String status = responseJson.getString("status");

                if ("success".equals(status)) {
                    Toast.makeText(this, "Compte créé avec succès!", Toast.LENGTH_SHORT).show();
                    finish(); // Return to login
                } else {
                    String errorMessage = responseJson.optString("message", "Erreur inconnue");
                    Toast.makeText(this, "Erreur: " + errorMessage, Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(this, "Erreur HTTP: " + responseCode, Toast.LENGTH_LONG).show();
            }

            conn.disconnect();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}