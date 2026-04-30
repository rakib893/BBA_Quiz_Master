package com.rakib.bbaquizmaster;

public class User {
    private String name;
    private long points;
    private String profileImage;
    private String uid;
    private boolean online;

    public User() {
        // Required for Firebase
    }

    public User(String name, long points, String profileImage, String uid, boolean online) {
        this.name = name;
        this.points = points;
        this.profileImage = profileImage;
        this.uid = uid;
        this.online = online;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public long getPoints() { return points; }
    public void setPoints(long points) { this.points = points; }

    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }
}
