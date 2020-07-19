package com.example.geotrails.UI;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.example.geotrails.Network.FetchURL;
import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.Network.TaskLoadedCallback;
import com.example.geotrails.R;
import com.example.geotrails.UI.Activity_Geologic_Element;
import com.example.geotrails.UI.Activity_Quiz;
import com.example.geotrails.Utils.Coordinates;
import com.example.geotrails.Utils.Game.QuizList;
import com.example.geotrails.Utils.Game.QuizzDTO;
import com.example.geotrails.Utils.GeoElement;
import com.example.geotrails.Utils.GeoTrailsMarker;
import com.example.geotrails.Utils.Trail;
import com.example.geotrails.Utils.TrailRating;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.spotify.android.appremote.api.ConnectionParams;
import com.spotify.android.appremote.api.Connector;
import com.spotify.android.appremote.api.ImagesApi;
import com.spotify.android.appremote.api.SpotifyAppRemote;
import com.spotify.protocol.client.CallResult;
import com.spotify.protocol.client.Subscription;
import com.spotify.protocol.types.PlayerState;
import com.spotify.protocol.types.Track;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

public class Activity_GeoPointsMap extends AppCompatActivity implements OnMapReadyCallback {

    private static final int MY_PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION = 1;

    private static final String ROCK = "ROCK";
    private static final String MINERAL = "MINERAL";
    private static final String CONSTRUCTION = "CONSTRUCTION";
    private static final String FOSSIL = "FOSSIL";
    private static final String DINOSAUR = "DINOSAUR";


    GoogleMap mMap;
    FusedLocationProviderClient fusedLocationClient;

    SharedPreferences sharedPref;
    String username = null;
    String retrievedToken = null;

    GeoElement[] geoElements;
    Gson g = new Gson();

    Map<String, GeoElement> geoElementMap;

    Location mLastKnownLocation;
    boolean mLocationPermissionGranted = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.geo_points_layout);

        sharedPref = getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        retrievedToken = sharedPref.getString("TOKEN", "");
        username = sharedPref.getString("USER", "");

        if (isInternetConnected()) {
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
            getLocationData();
            geoElementMap = new HashMap<String, GeoElement>();
        } else
            recursoIndisponivel();
    }

    private void getLocationData() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            getLocationPermission();
        }
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        mLastKnownLocation = location;
                        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapView2);
                        mapFragment.getMapAsync(Activity_GeoPointsMap.this::onMapReady);
                    }
                });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        this.mMap = googleMap;

        mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(Marker marker) {
                if (geoElementMap.containsKey(marker.getId())) {
                    Intent intent = new Intent(Activity_GeoPointsMap.this, Activity_Geologic_Element.class);
                    GeoElement element = geoElementMap.get(marker.getId());
                    intent.putExtra("element", g.toJson(element));
                    startActivityForResult(intent, 0);
                }
                return true;
            }
        });

        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        LatLng location = new LatLng(mLastKnownLocation.getLatitude(), mLastKnownLocation.getLongitude());
        builder.include(location);
        LatLngBounds bounds = builder.build();

        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 10));

        geoElements = getGeoElements(bounds);

        if (geoElements != null)
            for (GeoElement geoElement : geoElements) {
                MarkerOptions marker = new MarkerOptions()
                        .position(new LatLng(geoElement.getPoint().lat, geoElement.getPoint().lng));
                switch (geoElement.getType()) {
                    case ROCK:
                        marker.icon(getBitmapDescriptor(R.drawable.ic_element_rock));
                        break;
                    case MINERAL:
                        marker.icon(getBitmapDescriptor(R.drawable.ic_element_mineral));
                        break;
                    case CONSTRUCTION:
                        marker.icon(getBitmapDescriptor(R.drawable.ic_element_construction));
                        break;
                    case FOSSIL:
                        marker.icon(getBitmapDescriptor(R.drawable.ic_element_fossil));
                        break;
                    case DINOSAUR:
                        marker.icon(getBitmapDescriptor(R.drawable.ic_element_dinossauro));
                        break;
                }
                Marker mapMarker = mMap.addMarker(marker);
                geoElementMap.put(mapMarker.getId(), geoElement);
            }
    }

    private BitmapDescriptor getBitmapDescriptor(int id) {
        Drawable vectorDrawable = getDrawable(id);
        int h = 60;
        int w = 60;
        vectorDrawable.setBounds(0, 0, w, h);
        Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bm);
        vectorDrawable.draw(canvas);
        return BitmapDescriptorFactory.fromBitmap(bm);
    }

    private GeoElement[] getGeoElements(LatLngBounds latLngBounds) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        try {
            Coordinates coordinates = new Coordinates(latLngBounds);

            MyTaskParams params = new MyTaskParams(String.format("/rest/geopoint/all/closeby/%s/%s/%s/%s"
                    , coordinates.southwest.lat - 0.05
                    , coordinates.southwest.lng - 0.05
                    , coordinates.northeast.lat + 0.05
                    , coordinates.northeast.lng + 0.05)
                    , HttpMethod.GET, "", headers, GeoElement[].class);

            ResponseEntity<GeoElement[]> r = new RestTask<GeoElement[]>().execute(params).get();

            if (r.getStatusCode().value() == 200)
                return r.getBody();
            else
                Toast.makeText(this, String.format(getString(R.string.errorOccurred), r.getStatusCode()), Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void getLocationPermission() {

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

    public boolean isInternetConnected() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).getState() == NetworkInfo.State.CONNECTED ||
                connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).getState() == NetworkInfo.State.CONNECTED)
            return true;
        return false;
    }

    private void recursoIndisponivel() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.recursoIndisponivel))
                .setMessage(getString(R.string.mensagemRecursoIndisponivel))
                .setPositiveButton(getString(R.string.understand), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Activity_GeoPointsMap.this.finish();
                    }
                })
                .create().show();
    }
}