package com.example.geotrails.Utils.Group;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GroupDTO {

    private Long id;
    private String owner, name;
    private List<String> users, titles;
    private Map<Long, String> paths, quizzes;

    public GroupDTO(String name, String owner) {
        this.id = -1L;
        this.name = name;
        this.owner = owner;
        this.users = new ArrayList<>();
        this.users.add(owner);
        this.titles = new ArrayList<>();
        this.paths = new HashMap<>();
        this.quizzes = new HashMap<>();
    }

    public Long getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public String getName() {
        return name;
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
