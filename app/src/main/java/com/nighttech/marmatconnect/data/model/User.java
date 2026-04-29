package com.nighttech.marmatconnect.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

/**
 * User — Immutable Data Model
 * ─────────────────────────────────────────────────────────────────
 * Represents the authenticated user on Marmat-Connect.
 */
public final class User {

    @NonNull  private final String uid;
    @NonNull  private final String displayName;
    @NonNull  private final String phone;
    @Nullable private final String email;
    @Nullable private final String avatarUrl;
    @NonNull  private final String defaultAddress;

    private User(@NonNull Builder b) {
        this.uid            = b.uid;
        this.displayName    = b.displayName;
        this.phone          = b.phone;
        this.email          = b.email;
        this.avatarUrl      = b.avatarUrl;
        this.defaultAddress = b.defaultAddress;
    }

    @NonNull  public String  getUid()            { return uid; }
    @NonNull  public String  getDisplayName()    { return displayName; }
    @NonNull  public String  getPhone()          { return phone; }
    @Nullable public String  getEmail()          { return email; }
    @Nullable public String  getAvatarUrl()      { return avatarUrl; }
    @NonNull  public String  getDefaultAddress() { return defaultAddress; }

    /** Returns initials for avatar placeholder (e.g. "RS" for Ramesh Shrestha) */
    @NonNull
    public String getInitials() {
        String[] parts = displayName.trim().split("\\s+");
        if (parts.length >= 2) {
            return String.valueOf(parts[0].charAt(0)).toUpperCase()
                    + String.valueOf(parts[1].charAt(0)).toUpperCase();
        } else if (parts.length == 1 && !parts[0].isEmpty()) {
            return String.valueOf(parts[0].charAt(0)).toUpperCase();
        }
        return "?";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        return uid.equals(((User) o).uid);
    }

    @Override
    public int hashCode() { return Objects.hash(uid); }

    public static final class Builder {
        private String uid            = "";
        private String displayName    = "";
        private String phone          = "";
        private String email          = null;
        private String avatarUrl      = null;
        private String defaultAddress = "";

        public Builder uid(@NonNull String v)            { uid = v;            return this; }
        public Builder displayName(@NonNull String v)    { displayName = v;    return this; }
        public Builder phone(@NonNull String v)          { phone = v;          return this; }
        public Builder email(@Nullable String v)         { email = v;          return this; }
        public Builder avatarUrl(@Nullable String v)     { avatarUrl = v;      return this; }
        public Builder defaultAddress(@NonNull String v) { defaultAddress = v; return this; }

        @NonNull
        public User build() {
            if (uid.isEmpty()) throw new IllegalStateException("User.uid is required");
            return new User(this);
        }
    }
}