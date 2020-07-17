package com.example.geotrails.Utils;

public class BadSentiment {

    Long timestamp;
    String text, type;
    Double score;

    public String getType() {
        return type;
    }

    public Double getScore() {
        return score;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public String getText() {
        return text;
    }
}
