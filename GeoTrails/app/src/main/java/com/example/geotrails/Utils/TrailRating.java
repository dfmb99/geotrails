package com.example.geotrails.Utils;

public class TrailRating {
    final Long id, path;
    final String owner;
    final int rating;

    public TrailRating(Long id, Long path, String owner, int rating) {
        this.id = id;
        this.path = path;
        this.owner = owner;
        this.rating = rating;
    }

    public Long getId() {
        return id;
    }

    public Long getPath() {
        return path;
    }

    public String getOwner() {
        return owner;
    }

    public int getRating() {
        return rating;
    }
}
