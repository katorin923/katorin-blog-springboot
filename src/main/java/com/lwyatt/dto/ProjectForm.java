package com.lwyatt.dto;

public class ProjectForm {
    private Long id;
    private String title;
    private String summary;
    private String githubLink;
    private String currentImagePath;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getGithubLink() {
        return githubLink;
    }

    public void setGithubLink(String githubLink) {
        this.githubLink = githubLink;
    }

    public String getCurrentImagePath() {
        return currentImagePath;
    }

    public void setCurrentImagePath(String currentImagePath) {
        this.currentImagePath = currentImagePath;
    }
}
