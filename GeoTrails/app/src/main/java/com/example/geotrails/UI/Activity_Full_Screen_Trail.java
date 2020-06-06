package com.example.geotrails.UI;

import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.example.geotrails.R;
import com.example.geotrails.Utils.Marker;
import com.example.geotrails.Utils.Trail;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.gson.Gson;

public class Activity_Full_Screen_Trail extends AppCompatActivity implements OnMapReadyCallback {

    private static final int DEFAULT_ZOOM = 10;
    private static final int MY_PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION = 1;

    GoogleMap mMap;
    FusedLocationProviderClient mFusedLocationProviderClient;

    Trail trail;
    Gson g;

    Location mLastKnownLocation;
    boolean mLocationPermissionGranted = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trail);
        this.g = new Gson();

        mFusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        if (getIntent().hasExtra("trail"))
            trail = g.fromJson(getIntent().getStringExtra("trail"), Trail.class);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapView2);
        mapFragment.getMapAsync(this);

    }

    @Override
    public void onMapReady(GoogleMap googleMap) {

        this.mMap = googleMap;

        getDeviceLocation();
        getDeviceLocation();

        Double avgX = 0.0;
        Double avgY = 0.0;
        int ciclo = 0;
        PolylineOptions polylineOptions = new PolylineOptions();

        for (Marker i : trail.getPoints()) {
            mMap.addMarker(new MarkerOptions()
                    .position(new LatLng(i.getPoint().lat, i.getPoint().lng))
                    .title(i.getTitle())
                    .snippet(i.getText())
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));
            polylineOptions.add(new LatLng(i.getPoint().lat, i.getPoint().lng));

            avgX += i.getPoint().lat;
            avgY += i.getPoint().lng;
            ciclo++;
        }

        polylineOptions.color(ResourcesCompat.getColor(getResources(), R.color.geoTrailsColor, null))
                .width(5f)
                .clickable(true);
        mMap.addPolyline(polylineOptions);

        BitmapDrawable bitmapdraw = (BitmapDrawable) getDrawable(R.drawable.logo_danger);
        Bitmap b = bitmapdraw.getBitmap();
        Bitmap smallMarker = Bitmap.createScaledBitmap(b, 75, 75, false);


        for (Marker i : trail.getRiskZones()) {
            mMap.addMarker(new MarkerOptions()
                    .position(new LatLng(i.getPoint().lat, i.getPoint().lng))
                    .title(i.getTitle())
                    .snippet(i.getText())
                    .icon(BitmapDescriptorFactory.fromBitmap(smallMarker)));
        }

        avgX /= ciclo;
        avgY /= ciclo;

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(avgX, avgY), DEFAULT_ZOOM));
    }

    private void getDeviceLocation() {
        /*
         * Get the best and most recent location of the device, which may be null in rare
         * cases when a location is not available.
         */
        try {
            if (mLocationPermissionGranted) {
                Task locationResult = mFusedLocationProviderClient.getLastLocation();
                locationResult.addOnCompleteListener(this, new OnCompleteListener() {
                    @Override
                    public void onComplete(@NonNull Task task) {
                        if (task.isSuccessful()) {
                            mMap.setMyLocationEnabled(true);
                            mMap.getUiSettings().setMyLocationButtonEnabled(true);
                            // Set the map's camera position to the current location of the device.
                            mLastKnownLocation = (Location) task.getResult();
                            double mLastLatitude = mLastKnownLocation.getLatitude();
                            double mLastLongitude = mLastKnownLocation.getLongitude();
                            LatLng coords = new LatLng(mLastLatitude, mLastLongitude);
                        } else
                            mMap.getUiSettings().setMyLocationButtonEnabled(false);
                    }
                });
            }
        } catch (SecurityException e) {
            Log.e("Exception: %s", e.getMessage());
        }
    }

    private void updateLocationUI() {
        if (mMap == null) {
            return;
        }
        try {
            if (mLocationPermissionGranted) {
                mMap.setMyLocationEnabled(true);
                mMap.getUiSettings().setMyLocationButtonEnabled(true);
            } else {
                mMap.setMyLocationEnabled(false);
                mMap.getUiSettings().setMyLocationButtonEnabled(false);
                mLastKnownLocation = null;
                getLocationPermission();
            }
        } catch (SecurityException e) {
            Log.e("Exception: %s", e.getMessage());
        }
    }

    private void getLocationPermission() {
        /*
         * Request location permission, so that we can get the location of the
         * device. The result of the permission request is handled by a callback,
         * onRequestPermissionsResult.
         */
        if (ContextCompat.checkSelfPermission(this,
                android.Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mLocationPermissionGranted = true;
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION},
                    MY_PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        mLocationPermissionGranted = false;
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    mLocationPermissionGranted = true;
                }
            }
        }
        updateLocationUI();
    }
}
