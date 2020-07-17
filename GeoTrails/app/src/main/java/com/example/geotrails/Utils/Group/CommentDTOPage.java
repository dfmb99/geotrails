package com.example.geotrails.Utils.Group;

import com.example.geotrails.Utils.Group.CommentDTO;

public class CommentDTOPage {
    private float pageSize;
    private float page;
    private float elements;
    private float totalPages;
    private float total;
    private CommentDTO[] content;

    public CommentDTOPage(float pageSize, float page, float elements, float totalPages, float total, CommentDTO[] content) {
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

    public CommentDTO[] getContents() {
        return content;
    }
}
