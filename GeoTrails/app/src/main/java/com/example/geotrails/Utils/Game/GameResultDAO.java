package com.example.geotrails.Utils.Game;

import java.util.List;

import javax.xml.transform.Result;

public class GameResultDAO {

    private Long id;
    private String owner;
    private List<String> access;
    private Long game;
    private List<Result> results;

    public GameResultDAO() {
    }

    public Long getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public List<String> getAccess() {
        return access;
    }

    public Long getGame() {
        return game;
    }

    public List<Result> getResults() {
        return results;
    }
}
