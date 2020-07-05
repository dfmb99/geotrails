package com.example.geotrails.Utils;

public class TrailComment {
    final long id;
    final long path;
    final String owner;
    final String text;
    final String instant;
    final String profilePic;

    public TrailComment(long id, long path, String owner, String text, String instant, String profilePic) {
        this.id = id;
        this.path = path;
        this.owner = owner;
        this.text = text;
        this.instant = instant;
        this.profilePic = profilePic;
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

    public String getProfilePic(){return profilePic;}
}
