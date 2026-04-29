package com.nighttech.marmatconnect.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Date;
import java.util.Objects;
import java.util.UUID;

/**
 * Booking — Immutable Data Model
 * ─────────────────────────────────────────────────────────────────
 * Represents a service booking made by a User on Marmat-Connect.
 */
public final class Booking {

    /** All possible booking states */
    public enum Status {
        PENDING,
        CONFIRMED,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED
    }

    @NonNull  private final String  id;
    @NonNull  private final Service service;
    @NonNull  private final Date    scheduledAt;
    @NonNull  private final String  address;
    @NonNull  private final Status  status;
    @NonNull  private final String  totalPrice;
    @Nullable private final String  technicianName;
    @Nullable private final String  technicianPhone;

    private Booking(@NonNull Builder b) {
        this.id              = b.id;
        this.service         = b.service;
        this.scheduledAt     = b.scheduledAt;
        this.address         = b.address;
        this.status          = b.status;
        this.totalPrice      = b.totalPrice;
        this.technicianName  = b.technicianName;
        this.technicianPhone = b.technicianPhone;
    }

    @NonNull  public String  getId()              { return id; }
    @NonNull  public Service getService()         { return service; }
    @NonNull  public Date    getScheduledAt()     { return scheduledAt; }
    @NonNull  public String  getAddress()         { return address; }
    @NonNull  public Status  getStatus()          { return status; }
    @NonNull  public String  getTotalPrice()      { return totalPrice; }
    @Nullable public String  getTechnicianName()  { return technicianName; }
    @Nullable public String  getTechnicianPhone() { return technicianPhone; }

    public boolean isActive() {
        return status == Status.PENDING
                || status == Status.CONFIRMED
                || status == Status.IN_PROGRESS;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking)) return false;
        return id.equals(((Booking) o).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    public static final class Builder {
        private String  id              = UUID.randomUUID().toString();
        private Service service;
        private Date    scheduledAt     = new Date();
        private String  address         = "";
        private Status  status          = Status.PENDING;
        private String  totalPrice      = "";
        private String  technicianName  = null;
        private String  technicianPhone = null;

        public Builder service(@NonNull Service v)         { service = v;          return this; }
        public Builder scheduledAt(@NonNull Date v)        { scheduledAt = v;      return this; }
        public Builder address(@NonNull String v)          { address = v;          return this; }
        public Builder status(@NonNull Status v)           { status = v;           return this; }
        public Builder totalPrice(@NonNull String v)       { totalPrice = v;       return this; }
        public Builder technicianName(@Nullable String v)  { technicianName = v;  return this; }
        public Builder technicianPhone(@Nullable String v) { technicianPhone = v; return this; }

        @NonNull
        public Booking build() {
            if (service == null) throw new IllegalStateException("Booking.service is required");
            return new Booking(this);
        }
    }
}