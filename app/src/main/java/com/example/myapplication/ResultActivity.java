package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class ResultActivity extends AppCompatActivity {

    private TextView resultView;
    private Button btnRetour;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        resultView = findViewById(R.id.resultView);
        btnRetour = findViewById(R.id.btnRetour);

        String res = getIntent().getStringExtra("resultat");
        resultView.setText(res);

        btnRetour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ResultActivity.this, "Retour à la première activité", Toast.LENGTH_SHORT).show();
                finish(); // ferme l'activité et revient à la précédente
            }
        });
    }
}
