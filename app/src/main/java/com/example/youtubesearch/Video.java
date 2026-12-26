package com.example.youtubesearch;

public class Video {

    private String title;
    private String description;
    private String channel;
    private String time;
    private String image;

    public Video(String title, String description,
                 String channel, String time, String image) {

        this.title = title;
        this.description = description;
        this.channel = channel;
        this.time = time;
        this.image = image;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getChannel() {
        return channel;
    }

    public String getTime() {
        return time;
    }

    public String getImage() {
        return image;
    }
}