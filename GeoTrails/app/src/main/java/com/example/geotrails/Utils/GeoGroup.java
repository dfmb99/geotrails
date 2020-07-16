package com.example.geotrails.Utils;

import java.util.List;
import java.util.Map;

public class GeoGroup {

    String name, descr, photo;
    List<String> users;
    Map<Long, String> trails, quizs;
    List<TrailComment> comments;

    public String getPhoto() {
        return photo;
    }

    public String getName() {
        return name;
    }

    public Map<Long, String> getQuizs() {
        return quizs;
    }

    public Map<Long, String> getTrails() {
        return trails;
    }

    public List<String> getUsers() {
        return users;
    }

    public List<TrailComment> getComments() {
        return comments;
    }

    public String getDescr() {
        return descr;
    }
}
