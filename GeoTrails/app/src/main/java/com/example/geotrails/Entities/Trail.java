package com.example.geotrails.Entities;

import com.google.android.gms.maps.model.LatLng;

import java.util.List;

public class Trail {

    private Long id;
    private String owner, title, description;
    private Double euclidean;
    private Integer diff;
    private List<String> topics;
    private List<LatLng> points;

    public Trail(Long id, String owner, String title, String description, Double euclidean, int diff, List<String> topics, List<LatLng> points) {
        this.id = id;
        this.owner = owner;
        this.title = title;
        this.description = description;
        this.euclidean = euclidean;
        this.diff = diff;
        this.topics = topics;
        this.points = points;
    }

    public String getOwner() {
        return this.owner;
    }

    public String getTitle() {
        return this.title;
    }

    public String getDescriptiom() {
        return this.description;
    }

    public List<LatLng> getPoints() {
        return this.points;
    }

}
