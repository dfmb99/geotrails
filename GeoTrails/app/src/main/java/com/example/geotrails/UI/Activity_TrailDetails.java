package com.example.geotrails.UI;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.example.geotrails.Network.FetchURL;
import com.example.geotrails.Network.TaskLoadedCallback;
import com.example.geotrails.R;
import com.example.geotrails.Utils.GeoTrailsMarker;
import com.example.geotrails.Utils.Trail;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.gson.Gson;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;

public class Activity_TrailDetails extends AppCompatActivity implements OnMapReadyCallback, Serializable, TaskLoadedCallback {

    private static final String LOG_TAG = "MAP";
    private static final int MY_PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION = 1;

    GoogleMap mMap;
    FusedLocationProviderClient mFusedLocationProviderClient;
    Location mLastKnownLocation;
    PolylineOptions polylineOptions;
    boolean mLocationPermissionGranted = false;

    Trail trail;
    Gson g;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trail_description);
        this.g = new Gson();

        // Construct a FusedLocationProviderClient.
        mFusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        if (getIntent().hasExtra("trail"))
            trail = g.fromJson(getIntent().getStringExtra("trail"), Trail.class);
        else
            Toast.makeText(this, "No data", Toast.LENGTH_SHORT).show();

        ImageView backgroud = findViewById(R.id.backgroud);
        switch (trail.getDiff()) {
            case 2:
                backgroud.setImageResource(R.drawable.background_trail_medium);
                break;
            case 3:
                backgroud.setImageResource(R.drawable.background_trail_hard);
                break;
            default:
                backgroud.setImageResource(R.drawable.background_trail_easy);
                break;
        }

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapView);
        mapFragment.getMapAsync(this);

        TextView tv = findViewById(R.id.viewComments);
        tv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(Activity_TrailDetails.this, Activity_TrailComments.class);
                myIntent.putExtra("trail", g.toJson(trail));
                startActivityForResult(myIntent, 0);
            }
        });

        ImageView startButton = findViewById(R.id.startButton);
        startButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent myIntent = new Intent(Activity_TrailDetails.this, Activity_Full_Screen_Trail.class);
                myIntent.putExtra("trail", g.toJson(trail));
                startActivityForResult(myIntent, 0);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.trail_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        InputMethodManager imm = (InputMethodManager) this.getSystemService(Context.INPUT_METHOD_SERVICE);
        switch (item.getItemId()) {
            case R.id.trail_photos:
                List<String> imageUrls = new LinkedList<String>();

                if (trail.getPhotos() == null) {
                    imageUrls.add("https://i.ibb.co/Srp8Rgw/no-image.jpg");
                } else {
                    imageUrls = trail.getPhotos();
                }

                Intent myIntent = new Intent(Activity_TrailDetails.this, Activity_TrailPhotos.class);
                myIntent.putExtra("trailPhotos", (Serializable) imageUrls);
                myIntent.putExtra("trailId", trail.getId());
                startActivity(myIntent);
                break;
            default:
                return super.onOptionsItemSelected(item);
        }
        return false;
    }

    @Override
    public void onMapReady(GoogleMap mMap) {
        // Do other setup activities here too, as described elsewhere in this tutorial.
        this.mMap = mMap;

        // Turn on the My Location layer and the related control on the map.
        updateLocationUI();

        // Get the current location of the device and set the position of the map.
        getDeviceLocation();

        TextView title = findViewById(R.id.trailTitle);
        TextView followers = findViewById(R.id.followersValue);
        TextView distance = findViewById(R.id.distanceValue);
        TextView rating = findViewById(R.id.ratingValue);

        title.setText(trail.getTitle());
        followers.setText(String.format("%d", trail.getFollowers()));
        followers.setText(String.format("%d", 0));
        distance.setText(String.format("%.2f", trail.getDistance()) + " Km");
        if (trail.getRating() != null)
            rating.setText(trail.getRating().toString() + " ★");
        else
            rating.setText(R.string.trail_not_rated);

        MarkerOptions last = null;
        polylineOptions = new PolylineOptions();
        polylineOptions.color(ResourcesCompat.getColor(getResources(), R.color.geoTrailsColor, null))
                .width(5f)
                .clickable(true);

        LatLngBounds.Builder builder = new LatLngBounds.Builder();

        for (GeoTrailsMarker i : trail.getPoints()) {
            MarkerOptions marker = new MarkerOptions()
                    .position(new LatLng(i.getPoint().lat, i.getPoint().lng))
                    .title(i.getTitle())
                    .snippet(i.getText())
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
            mMap.addMarker(marker);
            if (last != null) {
                String url = getUrl(last.getPosition(), marker.getPosition(), "walking");
                new FetchURL(this).execute(url, "walking");
            }
            last = marker;

            LatLng latLng = new LatLng(i.getPoint().lat, i.getPoint().lng);
            builder.include(latLng);
        }

        LatLngBounds bounds = builder.build();
        int width = getResources().getDisplayMetrics().widthPixels;
        int height = getResources().getDisplayMetrics().heightPixels;
        int padding = (int) (height * 0.2);
        CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, width, height, padding);

        BitmapDrawable bitmapdraw = (BitmapDrawable) getDrawable(R.drawable.logo_danger);
        Bitmap b = bitmapdraw.getBitmap();
        Bitmap smallMarker = Bitmap.createScaledBitmap(b, 75, 75, false);

        for (GeoTrailsMarker i : trail.getRiskZones()) {
            mMap.addMarker(new MarkerOptions()
                    .position(new LatLng(i.getPoint().lat, i.getPoint().lng))
                    .title(i.getTitle())
                    .snippet(i.getText())
                    .icon(BitmapDescriptorFactory.fromBitmap(smallMarker)));
        }

        mMap.moveCamera(cu);
    }

    private String getUrl(LatLng origin, LatLng dest, String directionMode) {

        // Origin of route
        String str_origin = "origin=" + origin.latitude + "," + origin.longitude;
        // Destination of route
        String str_dest = "destination=" + dest.latitude + "," + dest.longitude;
        // Mode
        String mode = "mode=" + directionMode;
        // Building the parameters to the web service
        String parameters = str_origin + "&" + str_dest + "&" + mode;
        // Output format
        String output = "json";
        // Building the url to the web service
        String url = "https://maps.googleapis.com/maps/api/directions/" + output + "?" + parameters + "&key=" + getResources().getText(R.string.map_key);
        return url;
    }

    @Override
    public void onTaskDone(Object... values) {
        PolylineOptions p = (PolylineOptions) values[0];
        for (int i = 0; i < p.getPoints().size(); i++)
            polylineOptions.add(p.getPoints().get(i));
        mMap.addPolyline(polylineOptions);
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
                        } else {
                            Log.d(LOG_TAG, "Current location is null. Using defaults.");
                            Log.e(LOG_TAG, "Exception: %s", task.getException());
                            mMap.getUiSettings().setMyLocationButtonEnabled(false);
                        }
                    }
                });
            }
        } catch (SecurityException e) {
            Log.e("Exception: %s", e.getMessage());
        }
    }
}