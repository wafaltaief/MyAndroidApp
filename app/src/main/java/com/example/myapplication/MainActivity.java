package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Toast;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Button;
import android.widget.TextView;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText inputMontant;
    private RadioButton radioDinarEuro, radioEuroDinar;
    private Button btnConvertir;
    private TextView resultat;
    private final double taux = 2.4711;
    private NotificationHelper notificationHelper;
    private String username;

    // Permission code for notifications
    private static final int PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        showToast("onCreate()");

        // Get username from LoginActivity
        username = getIntent().getStringExtra("USERNAME");
        if (username == null) {
            username = "User"; // Default if no username
        }

        // Initialize Notification Helper
        notificationHelper = new NotificationHelper(this);

        // Check and request notification permission for Android 13+
        checkNotificationPermission();

        // ---------------------------
        // 1. Conversion Dinar <-> Euro
        // ---------------------------
        inputMontant = findViewById(R.id.inputMontant);
        radioDinarEuro = findViewById(R.id.radioDinarEuro);
        radioEuroDinar = findViewById(R.id.radioEuroDinar);
        btnConvertir = findViewById(R.id.btnConvertir);
        resultat = findViewById(R.id.resultat);

        btnConvertir.setOnClickListener(view -> {
            try {
                double montant = Double.parseDouble(inputMontant.getText().toString());
                double res;

                if (radioDinarEuro.isChecked()) {
                    res = montant / taux;
                } else {
                    res = montant * taux;
                }

                String resultText = String.format("Résultat : %.2f", res);

                // 🔔 SHOW NOTIFICATION HERE 🔔
                showConversionNotification();

                // ADD DEBUG TOAST
                Toast.makeText(this, "Notification triggered for: " + username, Toast.LENGTH_LONG).show();

                Intent intent = new Intent(MainActivity.this, ResultActivity.class);
                intent.putExtra("resultat", resultText);
                startActivity(intent);

            } catch (Exception e) {
                Toast.makeText(this, "Entrée invalide", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkNotificationPermission() {
        // Only need to request permission for Android 13 (API 33) and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                // Request the permission
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        PERMISSION_REQUEST_CODE);
            }
        }
    }

    private void showConversionNotification() {
        // Check if we have permission (only for Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission required", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Show the notification
        notificationHelper.showConversionNotification(username);
    }

    // Handle permission request result
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showToast(String message) {
        Toast toast = Toast.makeText(this, message, Toast.LENGTH_LONG);
        toast.setGravity(Gravity.CENTER, 0, 0);
        toast.show();
    }
}