package com.example.geotrails.Utils.Group;

public class CommentDTO {
    final Long id;
    final Long path;
    final String owner;
    final String text;
    final String instant;
    final String profilePic;
    final Long group;
    final String title;

    public CommentDTO(Long id, Long path, String owner, String text, String instant, String profilePic, Long group, String title) {
        this.id = id;
        this.path = path;
        this.owner = owner;
        this.text = text;
        this.instant = instant;
        this.profilePic = profilePic;
        this.group = group;
        this.title = title;
    }

    public CommentDTO(Long id, Long path, String owner, String text, String instant, String profilePic) {
        this.id = id;
        this.path = path;
        this.owner = owner;
        this.text = text;
        this.instant = instant;
        this.profilePic = profilePic;
        this.group = null;
        this.title = null;
    }

    public CommentDTO(Long id, String title, String owner, String text, String instant, String profilePic, Long group) {
        this.id = id;
        this.title = title;
        this.owner = owner;
        this.text = text;
        this.instant = instant;
        this.profilePic = profilePic;
        this.group = group;
        this.path = null;
    }

    public Long getId() {
        return id;
    }

    public Long getPath() {
        return path;
    }

    public String getOwner() {
        return owner;
    }

    public String getText() {
        return text;
    }

    public String getInstant() {
        return instant;
    }

    public String getProfilePic() {
        return profilePic;
    }

    public Long getGroup() {
        return group;
    }

    public String getTitle() {
        return title;
    }
}
