package com.nighttech.marmatconnect.data.model;

public class Service {
    private String name;
    private String description;
    private String basePrice;
    private float rating;
    private int iconResId;   // drawable resource ID (e.g. R.drawable.ic_plumbing)

    public Service(String name, String description, String basePrice, float rating, int iconResId) {
        this.name = name;
        this.description = description;
        this.basePrice = basePrice;
        this.rating = rating;
        this.iconResId = iconResId;
    }

    // Getters
    public String getName()        { return name; }
    public String getDescription() { return description; }
    public String getBasePrice()   { return basePrice; }
    public float  getRating()      { return rating; }
    public int    getIconResId()   { return iconResId; }
}