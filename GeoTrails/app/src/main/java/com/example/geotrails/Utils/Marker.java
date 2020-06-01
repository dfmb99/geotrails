package com.example.geotrails.Utils;

import com.google.gson.annotations.SerializedName;

public class Marker {

    @SerializedName("lat")
    private Double lattitude;
    @SerializedName("lng")
    private Double longitude;
    private String title, text;

    public Marker() {
    }

    public Double getLat() {
        return lattitude;
    }

    public Double getLng() {
        return longitude;
    }

    public String getTitle() {
        return title;
    }

    public String getText() {
        return text;
    }

}
