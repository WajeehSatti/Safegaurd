package com.example.safegaurd;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class FakeCallActivity extends AppCompatActivity {

    TextView txtCaller, txtNumber;
    Button btnAnswer, btnDecline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fake_call);

        txtCaller = findViewById(R.id.txtCaller);
        txtNumber = findViewById(R.id.txtNumber);

        btnAnswer = findViewById(R.id.btnAnswer);
        btnDecline = findViewById(R.id.btnDecline);

        btnAnswer.setOnClickListener(v -> {

            txtCaller.setText("Call Answered");

            txtNumber.setText(
                    "Simulated call - No real connection");

        });

        btnDecline.setOnClickListener(v -> finish());
    }
}
