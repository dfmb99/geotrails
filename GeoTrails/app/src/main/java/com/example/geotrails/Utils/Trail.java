package com.example.geotrails.Utils;

import com.google.android.gms.maps.model.LatLng;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class Trail implements Serializable {

    private Long id;
    private String owner, title, description;
    private Double euclidean;
    private Integer diff;
    private List<String> topics;
    private List<LatitudeLongitude> points;
    private List<String> photos;
    private List<String> followers;

    public Trail() {
    }

    public Trail(Long id, String owner, String title, String description, Double euclidean, int diff, List<String> topics, List<LatitudeLongitude> points, List<String> followers) {
        this.id = id;
        this.owner = owner;
        this.title = title;
        this.description = description;
        this.euclidean = euclidean;
        this.diff = diff;
        this.topics = topics;
        this.points = points;
        this.followers = followers;
    }

    public Long getId() {
        return id;
    }

    public String getOwner() {
        return this.owner;
    }

    public String getTitle() {
        return this.title;
    }

    public String getDescription() {
        return this.description;
    }

    public List<LatitudeLongitude> getPoints() {
        return this.points;
    }

    public int getFollowers() {
        return this.followers.size();
    }

    public List<String> getPhotos() {
        return this.photos;
    }

    public double getDistance() {
        double dist = 0;
        for (int i = 0; i < points.size() - 1; i++) {
            LatitudeLongitude p1 = points.get(i);
            LatitudeLongitude p2 = points.get(i + 1);
            dist += distance(p1.getLat(), p1.getLng(), p2.getLat(), p2.getLng());
        }
        return dist;
    }

    private double distance(double lat1, double lon1, double lat2, double lon2) {
        double theta = lon1 - lon2;
        double dist = Math.sin(deg2rad(lat1))
                * Math.sin(deg2rad(lat2))
                + Math.cos(deg2rad(lat1))
                * Math.cos(deg2rad(lat2))
                * Math.cos(deg2rad(theta));
        dist = Math.acos(dist);
        dist = rad2deg(dist);
        dist = dist * 60 * 1.1515;
        return (dist);
    }

    private double deg2rad(double deg) {
        return (deg * Math.PI / 180.0);
    }

    private double rad2deg(double rad) {
        return (rad * 180.0 / Math.PI);
    }
}
