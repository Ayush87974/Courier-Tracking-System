package com.couriertracking.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TrackingEvent {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final ShipmentStatus status;
    private final String location;
    private final LocalDateTime eventTime;

    public TrackingEvent(ShipmentStatus status, String location) {
        this.status = status;
        this.location = location;
        this.eventTime = LocalDateTime.now();
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public String getLocation() {
        return location;
    }

    public String getFormattedEventTime() {
        return eventTime.format(FORMATTER);
    }

    public LocalDateTime getEventTime() {
        return eventTime;
    }

    @Override
    public String toString() {
        return getFormattedEventTime() + " - " + status.getDisplayName() + " at " + location;
    }
}
