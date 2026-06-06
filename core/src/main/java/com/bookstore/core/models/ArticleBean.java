package com.bookstore.core.models;

public class ArticleBean {

    private String title;
    private String description;
    private String image;
    private String tag;

    public ArticleBean(String title,
                       String description,
                       String image,
                       String tag) {

        this.title = title;
        this.description = description;
        this.image = image;
        this.tag = tag;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getImage() {
        return image;
    }

    public String getTag() {
        return tag;
    }
}