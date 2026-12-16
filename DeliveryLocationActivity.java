package com.example.biztogether;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

public class DeliveryLocationActivity extends LifecycleActivity implements LocationListener {
    public static final String EXTRA_LATITUDE = "latitude";
    public static final String EXTRA_LONGITUDE = "longitude";
    private static final int REQUEST_LOCATION = 6201;

    private LocationManager locationManager;
    private TextView coordinatesLabel;
    private double latitude;
    private double longitude;
    private boolean hasLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delivery_location);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        coordinatesLabel = findViewById(R.id.coordinatesLabel);

        if (getIntent().hasExtra(EXTRA_LATITUDE) && getIntent().hasExtra(EXTRA_LONGITUDE)) {
            latitude = getIntent().getDoubleExtra(EXTRA_LATITUDE, 0);
            longitude = getIntent().getDoubleExtra(EXTRA_LONGITUDE, 0);
            hasLocation = latitude != 0;
            updateCoordinates();
        }
        findViewById(R.id.formHeader).setOnClickListener(view -> AnimationUtils.finishDrillDown(this));
        findViewById(R.id.fetchLocationButton).setOnClickListener(view -> fetchCurrentLocation());
        findViewById(R.id.previewMapsButton).setOnClickListener(view -> previewInMaps());
        findViewById(R.id.confirmLocationButton).setOnClickListener(view -> confirmLocation());
    }

    @Override
    protected void onPause() {
        if (locationManager != null) {
            locationManager.removeUpdates(this);
        }
        super.onPause();
    }

    private void fetchCurrentLocation() {
        boolean fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        if (!fine && !coarse) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, REQUEST_LOCATION);
            return;
        }
        if (locationManager == null) {
            Toast.makeText(this, "Location service is unavailable.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Location lastKnown = null;
            for (String provider : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER}) {
                if (!locationManager.isProviderEnabled(provider)) {
                    continue;
                }
                Location candidate = locationManager.getLastKnownLocation(provider);
                if (candidate != null && (lastKnown == null
                        || candidate.getTime() > lastKnown.getTime())) {
                    lastKnown = candidate;
                }
                locationManager.requestLocationUpdates(provider, 3000, 5, this);
            }
            if (lastKnown != null) {
                onLocationChanged(lastKnown);
            } else {
                Toast.makeText(this, "Waiting for a location fix. Keep this screen open.", Toast.LENGTH_LONG).show();
            }
        } catch (SecurityException exception) {
            Toast.makeText(this, "Location permission was not granted.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION) {
            boolean granted = false;
            for (int result : grantResults) {
                granted |= result == PackageManager.PERMISSION_GRANTED;
            }
            if (granted) {
                fetchCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission is needed to attach a delivery pin.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onLocationChanged(Location location) {
        latitude = location.getLatitude();
        longitude = location.getLongitude();
        hasLocation = true;
        updateCoordinates();
        if (locationManager != null) {
            locationManager.removeUpdates(this);
        }
    }

    @Override
    public void onProviderEnabled(String provider) {
    }

    @Override
    public void onProviderDisabled(String provider) {
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {
    }

    private void updateCoordinates() {
        coordinatesLabel.setText(hasLocation
                ? String.format(java.util.Locale.US, "Latitude: %.5f\nLongitude: %.5f", latitude, longitude)
                : "Location not fetched");
    }

    private void previewInMaps() {
        if (!hasLocation) {
            Toast.makeText(this, "Fetch a location first.", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:" + latitude + "," + longitude
                + "?q=" + latitude + "," + longitude));
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "No maps app is available on this device.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmLocation() {
        if (!hasLocation) {
            Toast.makeText(this, "Fetch a location before confirming.", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent result = new Intent();
        result.putExtra(EXTRA_LATITUDE, latitude);
        result.putExtra(EXTRA_LONGITUDE, longitude);
        setResult(RESULT_OK, result);
        AnimationUtils.finishDrillDown(this);
    }
}
