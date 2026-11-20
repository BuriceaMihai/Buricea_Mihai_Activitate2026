package com.example.lab04;

import android.graphics.Bitmap;

public class BikeGalleryItem {
    private String displayedText;
    private Bitmap image;
    private String link;

    public BikeGalleryItem(String displayedText, Bitmap image, String link) {
        this.displayedText = displayedText;
        this.image = image;
        this.link = link;
    }

    public String getDisplayedText() { return displayedText; }
    public Bitmap getImage() { return image; }
    public String getLink() { return link; }
}