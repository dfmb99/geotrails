package com.example.geotrails.Utils;

public class UserUtilList {
    private float pageSize;
    private float page;
    private float elements;
    private float totalPages;
    private float total;
    private UserUtil[] content;

    public UserUtilList(float pageSize, float page, float elements, float totalPages, float total, UserUtil[] content) {
        this.pageSize = pageSize;
        this.page = page;
        this.elements = elements;
        this.totalPages = totalPages;
        this.total = total;
        this.content = content;
    }

    public float getPageSize() {
        return pageSize;
    }

    public float getPage() {
        return page;
    }

    public float getElements() {
        return elements;
    }

    public float getTotalPages() {
        return totalPages;
    }

    public float getTotal() {
        return total;
    }

    public UserUtil[] getContents() {
        return content;
    }
}
