package com.example.biplayjv;

public class OnlineSong {

    private String id;
    private String title;
    private String artist;
    private String audioUrl;
    private String downloadUrl;
    private String imageUrl;
    private boolean downloadAllowed;
    private String licenseUrl;

    public OnlineSong(String id, String title, String artist,
                      String audioUrl, String downloadUrl,
                      String imageUrl, boolean downloadAllowed,
                      String licenseUrl) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.audioUrl = audioUrl;
        this.downloadUrl = downloadUrl;
        this.imageUrl = imageUrl;
        this.downloadAllowed = downloadAllowed;
        this.licenseUrl = licenseUrl;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public boolean isDownloadAllowed() {
        return downloadAllowed;
    }

    public String getLicenseUrl() {
        return licenseUrl;
    }

    @Override
    public String toString() {
        return title + " - " + artist;
    }
}