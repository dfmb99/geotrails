package com.example.geotrails.Utils.Group;

import java.util.List;
import java.util.Map;

public class GroupDTO {

    private Long id;
    private String owner, name, photo;
    private List<String> users, titles;
    private Map<Long, String> paths, quizzes;

    public Long getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public String getName() {
        return name;
    }

    public String getPhoto() {
        return photo;
    }

    public List<String> getUsers() {
        return users;
    }

    public Map<Long, String> getPaths() {
        return paths;
    }

    public Map<Long, String> getQuizzes() {
        return quizzes;
    }

    public List<String> getTitles() {
        return titles;
    }
}
