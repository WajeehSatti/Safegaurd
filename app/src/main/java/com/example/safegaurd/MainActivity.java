package com.example.safegaurd;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button btnSOS, btnContacts, btnLocation;
    Button btnFakeCall, btnNotifications;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnSOS = findViewById(R.id.btnSOS);
        btnContacts = findViewById(R.id.btnContacts);
        btnLocation = findViewById(R.id.btnLocation);
        btnFakeCall = findViewById(R.id.btnFakeCall);
        btnNotifications = findViewById(R.id.btnNotifications);

        btnSOS.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Emergency SOS")
                    .setMessage("Are you sure you want to activate SOS?")
                    .setPositiveButton("Activate", (dialog, which) -> {

                        Toast.makeText(this,
                                "SOS Demo Activated",
                                Toast.LENGTH_SHORT).show();

                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        btnContacts.setOnClickListener(v ->
                openActivity(ContactsActivity.class));

        btnLocation.setOnClickListener(v ->
                openActivity(LocationActivity.class));

        btnFakeCall.setOnClickListener(v ->
                openActivity(FakeCallActivity.class));

        btnNotifications.setOnClickListener(v ->
                openActivity(NotificationsActivity.class));
    }

    private void openActivity(Class<?> activity) {
        startActivity(new Intent(this, activity));
    }
}
