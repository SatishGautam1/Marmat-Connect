package com.nighttech.marmatconnect.data.model;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

/**
 * Service — Immutable Data Model
 * ─────────────────────────────────────────────────────────────────
 * Represents a bookable home-service offered on the Marmat-Connect
 * marketplace. Uses a Builder pattern for safe, readable construction.
 *
 * All String fields are guaranteed non-null.
 * Equality and hashCode are based on the stable categoryTag.
 */
public final class Service {

    // ── Fields ───────────────────────────────────────────────────────

    @NonNull  private final String name;
    @NonNull  private final String description;
    @NonNull  private final String basePrice;
    @NonNull  private final String categoryTag;   // e.g. "plumbing", "electrical"
    @Nullable private final String promoLabel;    // e.g. "10% OFF" — nullable

    private final float rating;
    private final int   reviewCount;
    private final int   durationMinutes;           // estimated service duration
    @DrawableRes
    private final int   iconResId;

    // ── Private constructor (use Builder) ────────────────────────────

    private Service(@NonNull Builder b) {
        this.name            = b.name;
        this.description     = b.description;
        this.basePrice       = b.basePrice;
        this.categoryTag     = b.categoryTag;
        this.promoLabel      = b.promoLabel;
        this.rating          = b.rating;
        this.reviewCount     = b.reviewCount;
        this.durationMinutes = b.durationMinutes;
        this.iconResId       = b.iconResId;
    }

    // ── Accessors ────────────────────────────────────────────────────

    @NonNull  public String getName()            { return name; }
    @NonNull  public String getDescription()     { return description; }
    @NonNull  public String getBasePrice()       { return basePrice; }
    @NonNull  public String getCategoryTag()     { return categoryTag; }
    @Nullable public String getPromoLabel()      { return promoLabel; }
    public float            getRating()          { return rating; }
    public int              getReviewCount()     { return reviewCount; }
    public int              getDurationMinutes() { return durationMinutes; }
    @DrawableRes
    public int              getIconResId()       { return iconResId; }

    /** Returns "★ 4.5 (243 reviews)" */
    @NonNull
    public String getFormattedRating() {
        if (reviewCount == 0) return String.format("★ %.1f", rating);
        return String.format("★ %.1f (%d)", rating, reviewCount);
    }

    /** Returns "~45 min" or empty string if unknown */
    @NonNull
    public String getFormattedDuration() {
        if (durationMinutes <= 0) return "";
        return "~" + durationMinutes + " min";
    }

    public boolean hasPromo() {
        return promoLabel != null && !promoLabel.isEmpty();
    }

    // ── Equality ─────────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Service)) return false;
        return categoryTag.equals(((Service) o).categoryTag);
    }

    @Override
    public int hashCode() {
        return Objects.hash(categoryTag);
    }

    @NonNull
    @Override
    public String toString() {
        return "Service{name=" + name + ", price=" + basePrice + ", rating=" + rating + "}";
    }

    // ── Builder ──────────────────────────────────────────────────────

    public static final class Builder {
        private String name            = "";
        private String description     = "";
        private String basePrice       = "";
        private String categoryTag     = "";
        private String promoLabel      = null;
        private float  rating          = 0f;
        private int    reviewCount     = 0;
        private int    durationMinutes = 0;
        private int    iconResId       = 0;

        public Builder name(@NonNull String v)            { name = v;            return this; }
        public Builder description(@NonNull String v)     { description = v;     return this; }
        public Builder basePrice(@NonNull String v)       { basePrice = v;       return this; }
        public Builder categoryTag(@NonNull String v)     { categoryTag = v;     return this; }
        public Builder promoLabel(@Nullable String v)     { promoLabel = v;      return this; }
        public Builder rating(float v)                    { rating = v;          return this; }
        public Builder reviewCount(int v)                 { reviewCount = v;     return this; }
        public Builder durationMinutes(int v)             { durationMinutes = v; return this; }
        public Builder iconResId(@DrawableRes int v)      { iconResId = v;       return this; }

        @NonNull
        public Service build() {
            if (name.isEmpty())        throw new IllegalStateException("Service.name is required");
            if (categoryTag.isEmpty()) throw new IllegalStateException("Service.categoryTag is required");
            return new Service(this);
        }
    }
}