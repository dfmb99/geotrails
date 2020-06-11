package com.example.geotrails.Utils.Game;

import java.util.List;

public class QuizzDTO {

    private Long id;
    private String owner, name, gen;
    private List<Long> questions;

    public Long getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public String getName() {
        return name;
    }

    public String getGen() {
        return gen;
    }

    public List<Long> getQuestions() {
        return questions;
    }
}
