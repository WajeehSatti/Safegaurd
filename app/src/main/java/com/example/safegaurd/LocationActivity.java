package com.example.safegaurd;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class LocationActivity extends AppCompatActivity {

    private static final String TAG = "LocationActivity";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    TextView txtLocation;
    Button btnStartLocation, btnStopLocation;

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private FirebaseFirestore db;
    private boolean isSharing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location);

        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        txtLocation = findViewById(R.id.txtLocation);
        btnStartLocation = findViewById(R.id.btnStartLocation);
        btnStopLocation = findViewById(R.id.btnStopLocation);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (locationResult == null) return;
                for (Location location : locationResult.getLocations()) {
                    if (location != null) {
                        double lat = location.getLatitude();
                        double lng = location.getLongitude();
                        updateLocationUIAndFirebase(lat, lng);
                    }
                }
            }
        };

        btnStartLocation.setOnClickListener(v -> {
            if (!isSharing) {
                checkPermissionAndStartLocation();
            } else {
                Toast.makeText(this, "Live location sharing is already active", Toast.LENGTH_SHORT).show();
            }
        });

        btnStopLocation.setOnClickListener(v -> stopLocationSharing());
    }

    private void checkPermissionAndStartLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE
            );
        } else {
            startLocationUpdates();
        }
    }

    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
                .setMinUpdateIntervalMillis(2000)
                .build();

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());

        isSharing = true;
        txtLocation.setText("Connecting GPS location...");
        Toast.makeText(this, "Live location sharing started", Toast.LENGTH_SHORT).show();
    }

    private void updateLocationUIAndFirebase(double lat, double lng) {
        String locationText = String.format("🟢 Live Location Active\nLat: %.6f\nLng: %.6f", lat, lng);
        txtLocation.setText(locationText);

        Map<String, Object> locationData = new HashMap<>();
        locationData.put("latitude", lat);
        locationData.put("longitude", lng);
        locationData.put("timestamp", System.currentTimeMillis());

        db.collection("locations")
                .document("current_user")
                .set(locationData)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Live location updated on Firebase!"))
                .addOnFailureListener(e -> Log.e(TAG, "Failed updating live location on Firebase", e));
    }

    private void stopLocationSharing() {
        if (isSharing) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
            isSharing = false;
            txtLocation.setText("Location sharing is OFF");
            Toast.makeText(this, "Live location sharing stopped", Toast.LENGTH_SHORT).show();

            Map<String, Object> locationData = new HashMap<>();
            locationData.put("status", "OFF");
            locationData.put("timestamp", System.currentTimeMillis());
            db.collection("locations").document("current_user").set(locationData);
        } else {
            Toast.makeText(this, "Location sharing is not running", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startLocationUpdates();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isSharing) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }
}
