package com.example.safegaurd;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LocationActivity extends AppCompatActivity {

    TextView txtLocation;
    Button btnStartLocation, btnStopLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location);

        txtLocation = findViewById(R.id.txtLocation);
        btnStartLocation = findViewById(R.id.btnStartLocation);
        btnStopLocation = findViewById(R.id.btnStopLocation);

        btnStartLocation.setOnClickListener(v -> {
            txtLocation.setText("Location sharing is ON");
            Toast.makeText(this, "Live location sharing started", Toast.LENGTH_SHORT).show();
        });

        btnStopLocation.setOnClickListener(v -> {
            txtLocation.setText("Location sharing is OFF");
            Toast.makeText(this, "Live location sharing stopped", Toast.LENGTH_SHORT).show();
        });
    }
}
