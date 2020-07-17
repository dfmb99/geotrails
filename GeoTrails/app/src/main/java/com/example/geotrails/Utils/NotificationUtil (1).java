package com.example.geotrails.Utils;

import java.util.List;

public class NotificationUtil {

    private Long id, eventTime;
    private int type;
    private String owner, target, targetName;
    private List<String> params;

    public Long getId() {
        return id;
    }

    public Long getEventTime() {
        return eventTime;
    }

    public int getType() {
        return type;
    }

    public String getOwner() {
        return owner;
    }

    public String getTarget() {
        return target;
    }

    public String getTargetName() {
        return targetName;
    }

    public List<String> getParams() {
        return params;
    }

}
