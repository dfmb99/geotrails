package com.example.geotrails.Utils;

import com.google.gson.annotations.SerializedName;

public class LatitudeLongitude {

    @SerializedName("lat") private Double lattitude;
    @SerializedName("lng") private Double longitude;

    public LatitudeLongitude(){

    }

    public Double getLat() {
        return lattitude;
    }
    public Double getLng() {
        return longitude;
    }
}
