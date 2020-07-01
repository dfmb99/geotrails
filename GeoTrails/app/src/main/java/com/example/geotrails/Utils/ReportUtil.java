package com.example.geotrails.Utils;

import java.util.List;

public class ReportUtil {

    private Long id;
    private String owner, type, description;
    private boolean feedback;
    private int status;
    private List<String> screenshots;
    private List<Long> related;

    public ReportUtil(String owner, String type, String description, boolean feedback, List<String> screenshots, List<Long> related){
        this.id = id;
        this.owner = owner;
        this.type = type;
        this.description = description;
        this.feedback = feedback;
        this.status = status;
        this.screenshots = screenshots;
        this.related = related;
    }

}
