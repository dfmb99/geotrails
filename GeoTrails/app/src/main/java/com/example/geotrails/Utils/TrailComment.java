package com.example.geotrails.Utils;

public class TrailComment {
    final long id;
    final long path;
    final String owner;
    final String text;
    final String instant;

    public TrailComment(long id, long path, String owner, String text, String instant) {
        this.id = id;
        this.path = path;
        this.owner = owner;
        this.text = text;
        this.instant = instant;
    }

    public long getId() {
        return id;
    }

    public long getPath() {
        return path;
    }

    public String getOwner() {
        return owner;
    }

    public String getText() {
        return text;
    }

    public String getInstant() {
        return instant;
    }
}
