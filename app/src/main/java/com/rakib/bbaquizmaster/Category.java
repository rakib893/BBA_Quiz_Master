package com.rakib.bbaquizmaster;

import com.google.gson.annotations.SerializedName;

public class Category {
    @SerializedName("id")
    private long id;
    
    @SerializedName(value = "name", alternate = {"category_name", "title", "subject_name"})
    private String name;
    
    @SerializedName(value = "subject_code", alternate = {"code", "sub_code", "subject_id"})
    private String subjectCode;
    
    @SerializedName(value = "icon_url", alternate = {"image_url", "image", "icon", "thumb"})
    private String iconUrl;

    @SerializedName(value = "about", alternate = {"description", "details"})
    private String about;

    @SerializedName(value = "slogan", alternate = {"tagline", "subtitle"})
    private String slogan;

    public Category() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    
    public String getName() { return name != null ? name : "Unknown Subject"; }
    public void setName(String name) { this.name = name; }
    
    public String getSubjectCode() { return subjectCode != null ? subjectCode : "N/A"; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }
    
    public String getIconUrl() { return iconUrl; }
    public void setIconUrl(String iconUrl) { this.iconUrl = iconUrl; }
    
    public String getAbout() { return about != null ? about : "No description available."; }
    public void setAbout(String about) { this.about = about; }

    public String getSlogan() { return slogan != null ? slogan : ""; }
    public void setSlogan(String slogan) { this.slogan = slogan; }
}
