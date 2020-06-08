package com.example.geotrails.Utils.Game;

import java.util.List;
import java.util.Set;

public class GameDAO {

    private Long id;
    private String owner, name, gen;
    private int questions;
    private List<Long> question1, question2, question3, question4;
    private Set<String> users;

    public GameDAO() {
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

    public String getGen() {
        return gen;
    }

    public int getQuestions() {
        return questions;
    }

    public List<Long> getQuestion1() {
        return question1;
    }

    public List<Long> getQuestion2() {
        return question2;
    }

    public List<Long> getQuestion3() {
        return question3;
    }

    public List<Long> getQuestion4() {
        return question4;
    }

    public Set<String> getUsers() {
        return users;
    }
}
