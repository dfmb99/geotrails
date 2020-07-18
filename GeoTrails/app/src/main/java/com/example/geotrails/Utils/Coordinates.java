package com.example.geotrails.Utils;

import com.google.android.gms.maps.model.LatLngBounds;

public class Coordinates {
    public LatLng southwest, northeast;

    public Coordinates(LatLngBounds latLngBounds) {
        this.southwest = new LatLng(latLngBounds.southwest.latitude, latLngBounds.southwest.longitude);
        this.northeast = new LatLng(latLngBounds.northeast.latitude, latLngBounds.northeast.longitude);
    }
}
