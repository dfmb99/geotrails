package com.example.geotrails.UI;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.example.geotrails.R;
import com.example.geotrails.Utils.Marker;
import com.example.geotrails.Utils.Trail;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;

public class Activity_Full_Screen_Trail extends AppCompatActivity implements OnMapReadyCallback {

    private static final int DEFAULT_ZOOM = 10;

    GoogleMap mMap;
    Trail trail;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        this.trail = (Trail) getIntent().getSerializableExtra("trail");

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapView);
        mapFragment.getMapAsync(this);

        super.onCreate(savedInstanceState);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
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
}
