package com.example.geotrails.Utils.Game;

import java.util.List;

public class QuestionDAO {

    private Long id;
    private int diff, random;
    private String question;
    private List<String> answers;

    public QuestionDAO() {
    }

    public Long getId() {
        return id;
    }

    public int getDiff() {
        return diff;
    }

    public int getRandom() {
        return random;
    }

    public String getQuestion() {
        return question;
    }

    public List<String> getAnswers() {
        return answers;
    }
}
