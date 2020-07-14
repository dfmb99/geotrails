package com.example.geotrails.Utils;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;

public class Trail implements Serializable {

    private Long id;
    private String owner, title, description;
    private Double euclidean;
    private Integer diff;
    private Double rating;
    private List<String> topics;
    private List<GeoTrailsMarker> points;
    private List<GeoTrailsMarker> riskZones;
    private List<String> photos;
    private List<String> completed;
    private boolean favourite, isDownloaded;

    public Trail() {
        completed = new LinkedList<>();
        points = new LinkedList<>();
        riskZones = new LinkedList<>();
    }

    public boolean isFavourite() {
        return favourite;
    }

    public void setFavourite(boolean favourite) {
        this.favourite = favourite;
    }

    public boolean isDownloaded() {
        return isDownloaded;
    }

    public void setDownloaded(boolean downloaded) {
        isDownloaded = downloaded;
    }

    public Integer getDiff() {
        return diff;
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

    public Double getRating() {
        return rating;
    }

    public List<GeoTrailsMarker> getPoints() {
        return this.points;
    }

    public List<GeoTrailsMarker> getRiskZones() {
        return this.riskZones;
    }

    public int getCompleted() {
        return this.completed.size();
    }

    public List<String> getPhotos() {
        return this.photos;
    }

    public double getDistance() {
        double dist = 0;
        for (int i = 0; i < points.size() - 1; i++) {

            GeoTrailsMarker p1 = points.get(i);
            GeoTrailsMarker p2 = points.get(i + 1);

            dist += distance(p1.getPoint().lat,
                    p1.getPoint().lng,
                    p2.getPoint().lat,
                    p2.getPoint().lng);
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
