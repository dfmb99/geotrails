package com.example.geotrails.Utils;

import java.util.List;

public class GeoElement {

    String type, title, text;
    List<String> photos;
    LatLng point;
    Long id;


    public List<String> getPhotos() {
        return photos;
    }

    public String getText() {
        return text;
    }

    public String getTitle() {
        return title;
    }

    public String getType() {
        return type;
    }

    public LatLng getPoint() {
        return point;
    }

    public Long getId() {
        return id;
    }
}
