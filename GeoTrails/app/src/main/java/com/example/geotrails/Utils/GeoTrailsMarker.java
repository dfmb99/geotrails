package com.example.geotrails.Utils;

import com.google.gson.annotations.SerializedName;

public class GeoTrailsMarker {

    private LatLng point;

    private String title, text;

    public GeoTrailsMarker() {
    }

    public LatLng getPoint() {
        return point;
    }

    public String getTitle() {
        return title;
    }

    public String getText() {
        return text;
    }

}
