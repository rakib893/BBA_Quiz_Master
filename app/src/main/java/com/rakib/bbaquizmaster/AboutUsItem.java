package com.rakib.bbaquizmaster;

public class AboutUsItem {
    private String titleEn;
    private String titleBn;
    private String descEn;
    private String descBn;
    private int iconRes;
    private int colorRes;

    public AboutUsItem(String titleEn, String titleBn, String descEn, String descBn, int iconRes, int colorRes) {
        this.titleEn = titleEn;
        this.titleBn = titleBn;
        this.descEn = descEn;
        this.descBn = descBn;
        this.iconRes = iconRes;
        this.colorRes = colorRes;
    }

    public String getTitleEn() { return titleEn; }
    public String getTitleBn() { return titleBn; }
    public String getDescEn() { return descEn; }
    public String getDescBn() { return descBn; }
    public int getIconRes() { return iconRes; }
    public int getColorRes() { return colorRes; }
}
