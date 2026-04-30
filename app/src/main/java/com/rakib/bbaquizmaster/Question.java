package com.rakib.bbaquizmaster;

import com.google.gson.annotations.SerializedName;

public class Question {
    @SerializedName("id")
    private long id;
    
    @SerializedName("category_id")
    private long categoryId;
    
    @SerializedName("question_text")
    private String questionText;
    
    @SerializedName("option_a")
    private String optionA;
    
    @SerializedName("option_b")
    private String optionB;
    
    @SerializedName("option_c")
    private String optionC;
    
    @SerializedName("option_d")
    private String optionD;
    
    @SerializedName("correct_option")
    private String correctOption;
    
    @SerializedName("image_url")
    private String imageUrl;

    public long getId() { return id; }
    public long getCategoryId() { return categoryId; }
    public String getQuestionText() { return questionText; }
    public String getOptionA() { return optionA; }
    public String getOptionB() { return optionB; }
    public String getOptionC() { return optionC; }
    public String getOptionD() { return optionD; }
    public String getCorrectOption() { return correctOption; }
    public String getImageUrl() { return imageUrl; }
}
