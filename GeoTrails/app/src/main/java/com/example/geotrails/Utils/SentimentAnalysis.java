package com.example.geotrails.Utils;

import java.util.List;

public class SentimentAnalysis {

    Long id;
    String owner, cause, decision;
    boolean warningOrBan;
    List<BadSentiment> occurrences;

    public String getOwner() {
        return owner;
    }

    public Long getId() {
        return id;
    }

    public List<BadSentiment> getOccurrences() {
        return occurrences;
    }

    public String getCause() {
        return cause;
    }

    public String getDecision() {
        return decision;
    }
}
