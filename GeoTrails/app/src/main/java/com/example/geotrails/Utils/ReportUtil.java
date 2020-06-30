package com.example.geotrails.Utils;

import java.util.List;

public class ReportUtil {

    private Long id;
    private String owner, type, desciption;
    private boolean feedback;
    private int status;
    private List<String> screenshots;
    private List<Long> related;

    public ReportUtil(Long id, String owner, String type, String desciption, boolean feedback, int status, List<String> screenshots, List<Long> related){
        this.id = id;
        this.owner = owner;
        this.type = type;
        this.desciption = desciption;
        this.feedback = feedback;
        this.status = status;
        this.screenshots = screenshots;
        this.related = related;
    }

}
