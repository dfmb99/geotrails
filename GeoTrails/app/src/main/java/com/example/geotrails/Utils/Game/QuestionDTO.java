package com.example.geotrails.Utils.Game;

import java.util.List;

public class QuestionDTO {

    private Long id;
    private int diff, right;
    private String question;
    private List<String> answers;

    public QuestionDTO() {
    }

    public Long getId() {
        return id;
    }

    public int getDiff() {
        return diff;
    }

    public int getRight() {
        return right;
    }

    public String getQuestion() {
        return question;
    }

    public List<String> getAnswers() {
        return answers;
    }
}
