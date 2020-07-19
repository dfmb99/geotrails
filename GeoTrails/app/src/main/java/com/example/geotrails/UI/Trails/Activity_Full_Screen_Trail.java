package com.example.geotrails.UI.Trails;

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

public class Activity_Full_Screen_Trail extends AppCompatActivity implements OnMapReadyCallback, TaskLoadedCallback {

    private static final int MAX_DISTANCE = 50;
    private static final int MY_PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION = 1;
    private static final int QUIZZ_ACTIVITY = 1;

    private static final String SPOTIFY_CLIENT_ID = "42957e6dab3642e08730b862af63929d";
    private static final String REDIRECT_URI = "https://geotrails.oa.r.appspot.com/rest/user";

    private static final String ROCK = "ROCK";
    private static final String MINERAL = "MINERAL";
    private static final String CONSTRUCTION = "CONSTRUCTION";
    private static final String FOSSIL = "FOSSIL";
    private static final String DINOSAUR = "DINOSAUR";

    private SpotifyAppRemote mSpotifyAppRemote;
    private boolean spotifyFirstClick;
    private boolean spotifyIsPlaying;

    GoogleMap mMap;
    FusedLocationProviderClient mFusedLocationProviderClient;
    AlertDialog.Builder dialog;
    PolylineOptions polylineOptions;
    com.google.android.gms.maps.model.Marker[] markers;
    MarkerOptions[] markersOptions;
    boolean[] markersFound;
    int counter = 0;

    SharedPreferences sharedPref;
    String username = null;
    String retrievedToken = null;

    Trail trail;
    GeoElement[] geoElements;
    Gson g = new Gson();

    Map<String, GeoElement> geoElementMap;

    Location mLastKnownLocation;
    boolean mLocationPermissionGranted = false;
    com.example.geotrails.Utils.LatLng endCoord = null;
    com.example.geotrails.Utils.LatLng startCoord = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trail);

        geoElementMap = new HashMap<String, GeoElement>();

        sharedPref = Activity_Full_Screen_Trail.this.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        retrievedToken = sharedPref.getString("TOKEN", "");
        username = sharedPref.getString("USER", "");

        spotifyFirstClick = true;
        spotifyIsPlaying = false;
        dialog = new AlertDialog.Builder(this);
        mFusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        if (getIntent().hasExtra("trail"))
            trail = g.fromJson(getIntent().getStringExtra("trail"), Trail.class);
        else
            Toast.makeText(this, "No data", Toast.LENGTH_SHORT).show();

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapView2);
        mapFragment.getMapAsync(this);

        TextView help_text = findViewById(R.id.help_trail_text);
        ImageView help_image = findViewById(R.id.help_trail);
        ImageView spotifyPlayer = findViewById(R.id.spotifyIcon);

        help_text.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                helpGuide();
            }
        });
        help_image.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                helpGuide();
            }
        });
        spotifyPlayer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                spotifyMethod();
            }
        });

        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                getLocationData();
            }
        }, 0, 1000); // Updates position data on map every second
    }

    private void helpGuide() {
        dialog.setTitle("Guia para seguir trilhos!");
        View mView = getLayoutInflater().inflate(R.layout.trail_help_guide, null);
        dialog.setPositiveButton(getString(R.string.confirm), new DialogInterface.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(DialogInterface dialog, int which) {
            }
        });
        dialog.setView(mView);
        dialog.show();
    }

    private void getLocationData() {
        try {
            if (mLocationPermissionGranted) {
                Task locationResult = mFusedLocationProviderClient.getLastLocation();
                locationResult.addOnCompleteListener(this, new OnCompleteListener() {
                    @Override
                    public void onComplete(@NonNull Task task) {
                        if (task.isSuccessful() && task.getResult() != null) {
                            mLastKnownLocation = (Location) task.getResult();
                            double mLastLatitude = mLastKnownLocation.getLatitude();
                            double mLastLongitude = mLastKnownLocation.getLongitude();
                            for (int i = 0; i < counter; i++) {
                                if (!markersFound[i]) {
                                    float[] distance = new float[1];
                                    Location.distanceBetween(
                                            mLastLatitude,
                                            mLastLongitude,
                                            markersOptions[i].getPosition().latitude,
                                            markersOptions[i].getPosition().longitude,
                                            distance);

                                    // only updates market if prior point is already found or this is the first point of the trail
                                    if (distance[0] < MAX_DISTANCE && (i == 0 || markersFound[i - 1])) {
                                        markers[i].remove();
                                        MarkerOptions marker = new MarkerOptions()
                                                .position(markersOptions[i].getPosition())
                                                .title(markersOptions[i].getTitle())
                                                .snippet(markersOptions[i].getSnippet())
                                                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
                                        markersOptions[i] = marker;
                                        markers[i] = mMap.addMarker(marker);
                                        markersFound[i] = true;
                                    }
                                }
                            }
                            float[] distanceToEnd = new float[1];
                            TextView distance = findViewById(R.id.distanceEnd);
                            Location.distanceBetween(
                                    mLastLatitude,
                                    mLastLongitude,
                                    endCoord.lat,
                                    endCoord.lng,
                                    distanceToEnd);
                            distance.setText(String.format(getString(R.string.distanceToEnd), distanceToEnd[0] / 1000));
                            if (areAllTrue(markersFound))
                                finishTrail();
                        } else
                            mMap.getUiSettings().setMyLocationButtonEnabled(false);
                    }
                });
            }
        } catch (SecurityException e) {
            Log.e("Exception: %s", e.getMessage());
        }
    }

    private static boolean areAllTrue(boolean[] array) {
        for (boolean b : array) if (!b) return false;
        return true;
    }

    private void finishTrail() {
        ImageView finishFlag = findViewById(R.id.imageView8);
        finishFlag.setVisibility(View.VISIBLE);
        finishFlag.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                double mLastLatitude = mLastKnownLocation.getLatitude();
                double mLastLongitude = mLastKnownLocation.getLongitude();
                float[] distanceToEnd = new float[1];
                Location.distanceBetween(
                        mLastLatitude,
                        mLastLongitude,
                        endCoord.lat,
                        endCoord.lng,
                        distanceToEnd);
                if (distanceToEnd[0] <= MAX_DISTANCE) {
                    dialog.setTitle(getString(R.string.trailDone));
                    View mView = getLayoutInflater().inflate(R.layout.dialog_rating, null);
                    final RatingBar bar = mView.findViewById(R.id.ratingBar);
                    dialog.setPositiveButton(getString(R.string.confirm), new DialogInterface.OnClickListener() {
                        @RequiresApi(api = Build.VERSION_CODES.O)
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            setTrailRating((int) bar.getRating());
                        }
                    });
                    dialog.setNegativeButton(getString(R.string.cancel), new DialogInterface.OnClickListener() {
                        @RequiresApi(api = Build.VERSION_CODES.O)
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            setTrailRating(-1);
                        }
                    });
                    dialog.setView(mView);
                    dialog.show();
                } else {
                    dialog.setTitle(getString(R.string.cantEndTrail));
                    View mView = getLayoutInflater().inflate(R.layout.dialog_end_trail_err, null);
                    dialog.setPositiveButton(getString(R.string.confirm), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                        }
                    });
                    dialog.setView(mView);
                    dialog.show();
                }
            }
        });
    }

    private long getTrailQuiz() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);
        int pageNum = 0;
        int totalPages = 0;

        do {
            MyTaskParams params = new MyTaskParams("/rest/quizz/all", HttpMethod.GET, String.format("?page=%d", pageNum++), headers, QuizList.class);
            try {
                ResponseEntity<QuizList> r = new RestTask<QuizList>().execute(params).get();

                if (r.getStatusCode().value() == 200) {

                    QuizList quizzes = r.getBody();
                    totalPages = (int) quizzes.getTotalPages();

                    for (QuizzDTO q : quizzes.getContents()) {
                        if (trail.getId().equals(q.getPath()))
                            return q.getId();
                    }

                } else {
                    JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                    if (!obj.isJsonNull())
                        Toast.makeText(Activity_Full_Screen_Trail.this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Log.e("Exception", e.toString());
            }
        } while (pageNum < totalPages);
        return -1l;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void setTrailRating(int numStars) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        TrailRating rating = new TrailRating(-1L, trail.getId(), username, numStars);

        MyTaskParams params = new MyTaskParams("/rest/path/rating", HttpMethod.POST, "", rating, headers, Void.class);

        try {
            ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                if (numStars != -1)
                    Toast.makeText(this, "Trail rating added with success!", Toast.LENGTH_SHORT).show();
                long quizID = getTrailQuiz();
                if (quizID > 0) {
                    dialog.setTitle(getString(R.string.quizzFromTrail));
                    View mView = getLayoutInflater().inflate(R.layout.dialog_end_trail_quiz, null);
                    dialog.setPositiveButton(getString(R.string.yes), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            Intent quizIntent = new Intent(Activity_Full_Screen_Trail.this, Activity_Quiz.class);
                            quizIntent.putExtra("QUIZZ_ID", quizID);
                            startActivityForResult(quizIntent, QUIZZ_ACTIVITY);
                            Activity_Full_Screen_Trail.this.finish();
                        }
                    });
                    dialog.setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            Activity_Full_Screen_Trail.this.finish();
                        }
                    });
                    dialog.setView(mView);
                    dialog.show();
                } else
                    Activity_Full_Screen_Trail.this.finish();
            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                if (!obj.isJsonNull())
                    Toast.makeText(this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
            System.exit(1);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        this.mMap = googleMap;
        updateLocationUI();
        getDeviceLocation();

        mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(Marker marker) {
                if (geoElementMap.containsKey(marker.getId())) {
                    Intent intent = new Intent(Activity_Full_Screen_Trail.this, Activity_Geologic_Element.class);
                    GeoElement element = geoElementMap.get(marker.getId());
                    intent.putExtra("element", g.toJson(element));
                    startActivityForResult(intent, 0);
                }
                return true;
            }
        });

        MarkerOptions last = null;
        polylineOptions = new PolylineOptions();
        polylineOptions.color(ResourcesCompat.getColor(getResources(), R.color.geoTrailsColor, null))
                .width(5f)
                .clickable(true);

        LatLngBounds.Builder builder = new LatLngBounds.Builder();

        counter = 0;
        int pointsSize = trail.getPoints().size();
        markers = new com.google.android.gms.maps.model.Marker[pointsSize];
        markersOptions = new MarkerOptions[pointsSize];
        markersFound = new boolean[pointsSize];
        for (GeoTrailsMarker i : trail.getPoints()) {
            MarkerOptions marker = new MarkerOptions()
                    .position(new LatLng(i.getPoint().lat, i.getPoint().lng))
                    .title(i.getTitle())
                    .snippet(i.getText())
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
            markers[counter] = mMap.addMarker(marker);
            markersOptions[counter] = marker;
            markersFound[counter] = false;
            counter++;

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
        int padding = (int) (width * 0.1);
        CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, width, height, padding);

        startCoord = trail.getPoints().get(0).getPoint();
        endCoord = trail.getPoints().get(trail.getPoints().size() - 1).getPoint();

        for (GeoTrailsMarker i : trail.getRiskZones()) {
            mMap.addMarker(new MarkerOptions()
                    .position(new LatLng(i.getPoint().lat, i.getPoint().lng))
                    .title(i.getTitle())
                    .snippet(i.getText())
                    .icon(getBitmapDescriptor(R.drawable.logo_danger)));
        }

        mMap.animateCamera(cu);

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
                    , coordinates.southwest.lat - 0.1
                    , coordinates.southwest.lng - 0.1
                    , coordinates.northeast.lat + 0.1
                    , coordinates.northeast.lng + 0.1)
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
                        if (task.isSuccessful() && task.getResult() != null) {
                            mMap.setMyLocationEnabled(true);
                            mMap.getUiSettings().setMyLocationButtonEnabled(true);// Set the map's camera position to the current location of the device.
                            mLastKnownLocation = (Location) task.getResult();
                            double mLastLatitude = mLastKnownLocation.getLatitude();
                            double mLastLongitude = mLastKnownLocation.getLongitude();
                            float[] distanceToEnd = new float[1];
                            float[] distanceToStart = new float[1];
                            TextView distance = findViewById(R.id.distanceEnd);
                            Location.distanceBetween(
                                    mLastLatitude,
                                    mLastLongitude,
                                    startCoord.lat,
                                    startCoord.lng,
                                    distanceToStart);
                            Location.distanceBetween(
                                    mLastLatitude,
                                    mLastLongitude,
                                    endCoord.lat,
                                    endCoord.lng,
                                    distanceToEnd);
                            distance.setText(String.format(getString(R.string.distanceToEnd), distanceToEnd[0] / 1000));
                            if (distanceToStart[0] > MAX_DISTANCE) {
                                dialog.setTitle(getString(R.string.cantStartTrail));
                                View mView = getLayoutInflater().inflate(R.layout.dialog_start_trail_err, null);
                                dialog.setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        Activity_Full_Screen_Trail.this.finish();
                                    }
                                });
                                dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                                    @Override
                                    public void onDismiss(DialogInterface dialog) {
                                        Activity_Full_Screen_Trail.this.finish();
                                    }
                                });
                                dialog.setView(mView);
                                dialog.show();
                            }
                        } else if (task.getResult() == null) {
                            for (int i = 0; i < 2; i++)
                                Toast.makeText(Activity_Full_Screen_Trail.this, getString(R.string.cantGetYourLocation), Toast.LENGTH_LONG).show();
                            startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));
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

    private void spotifyMethod() {
        ConnectionParams connectionParams =
                new ConnectionParams.Builder(SPOTIFY_CLIENT_ID)
                        .setRedirectUri(REDIRECT_URI)
                        .showAuthView(true)
                        .build();

        SpotifyAppRemote.connect(this, connectionParams, new Connector.ConnectionListener() {
            @Override
            public void onConnected(SpotifyAppRemote spotifyAppRemote) {
                mSpotifyAppRemote = spotifyAppRemote;
                connected();
            }

            @Override
            public void onFailure(Throwable throwable) {
                Toast.makeText(Activity_Full_Screen_Trail.this, getString(R.string.somethingWentBadTryingToConnect), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void connected() {
        AlertDialog.Builder builder = new AlertDialog.Builder(Activity_Full_Screen_Trail.this, AlertDialog.THEME_HOLO_DARK);
        final View spotifyLayout = getLayoutInflater().inflate(R.layout.dialog_spotify_player, null);
        builder.setView(spotifyLayout);
        AlertDialog dialog = builder.create();
        dialog.show();
        dialog.getWindow().setGravity(Gravity.TOP);
        spotifyPlayerController(spotifyLayout);
    }

    public void spotifyPlayerController(View spotifyLayout) {
        final TextView spotifyTitle = spotifyLayout.findViewById(R.id.title);
        final TextView spotifyArtist = spotifyLayout.findViewById(R.id.artist);
        final ImageView spotifyAlbum = spotifyLayout.findViewById(R.id.album);
        final ImageView spotifyPlayButton = spotifyLayout.findViewById(R.id.play);
        final ImageView spotifyPauseButton = spotifyLayout.findViewById(R.id.pause);
        ImageView spotifySkipButton = spotifyLayout.findViewById(R.id.skip);
        ImageView spotifyBackButton = spotifyLayout.findViewById(R.id.back);

        if (spotifyFirstClick) {
            spotifyFirstClick = false;
            mSpotifyAppRemote.getPlayerApi().play("spotify:playlist:37i9dQZF1DX1adpUbAHocs");
            spotifyPlayButton.setVisibility(View.INVISIBLE);
            spotifyPauseButton.setVisibility(View.VISIBLE);
        } else if (spotifyIsPlaying) {
            spotifyPlayButton.setVisibility(View.INVISIBLE);
            spotifyPauseButton.setVisibility(View.VISIBLE);
        } else {
            spotifyPlayButton.setVisibility(View.VISIBLE);
            spotifyPauseButton.setVisibility(View.INVISIBLE);
        }

        mSpotifyAppRemote.getPlayerApi()
                .subscribeToPlayerState()
                .setEventCallback(new Subscription.EventCallback<PlayerState>() {
                    @Override
                    public void onEvent(PlayerState playerState) {
                        Track track = playerState.track;
                        spotifyTitle.setText(track.name);
                        spotifyArtist.setText(track.artist.name);

                        ImagesApi imagesApi = mSpotifyAppRemote.getImagesApi();
                        imagesApi.getImage(track.imageUri)
                                .setResultCallback(new CallResult.ResultCallback<Bitmap>() {
                                    @Override
                                    public void onResult(Bitmap bitmap) {
                                        spotifyAlbum.setImageBitmap(bitmap);
                                    }
                                });
                    }
                });

        spotifyPlayButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                spotifyIsPlaying = true;
                spotifyPlayButton.setVisibility(View.INVISIBLE);
                spotifyPauseButton.setVisibility(View.VISIBLE);

                mSpotifyAppRemote.getPlayerApi().resume();
            }
        });
        spotifyPauseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                spotifyIsPlaying = false;
                spotifyPlayButton.setVisibility(View.VISIBLE);
                spotifyPauseButton.setVisibility(View.INVISIBLE);

                mSpotifyAppRemote.getPlayerApi().pause();
            }
        });
        spotifySkipButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                spotifyIsPlaying = true;
                spotifyPlayButton.setVisibility(View.INVISIBLE);
                spotifyPauseButton.setVisibility(View.VISIBLE);

                mSpotifyAppRemote.getPlayerApi().skipNext();
            }
        });
        spotifyBackButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                spotifyIsPlaying = true;
                spotifyPlayButton.setVisibility(View.INVISIBLE);
                spotifyPauseButton.setVisibility(View.VISIBLE);

                mSpotifyAppRemote.getPlayerApi().skipPrevious();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == QUIZZ_ACTIVITY)
            Activity_Full_Screen_Trail.this.finish();
    }
}