package com.example.geotrails.Utils;

public class GeoElement {

    String type, name, description, photo;

    LatLng point;

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getPhoto() {
        return photo;
    }

    public String getType() {
        return type;
    }

    public LatLng getPoint() {
        return point;
    }
}
