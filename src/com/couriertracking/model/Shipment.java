package com.couriertracking.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Shipment {
    private final String trackingId;
    private final String senderName;
    private final String receiverName;
    private final String origin;
    private final String destination;
    private ShipmentStatus currentStatus;
    private String currentLocation;
    private final List<TrackingEvent> trackingHistory;

    public Shipment(String trackingId, String senderName, String receiverName, String origin, String destination) {
        this.trackingId = trackingId;
        this.senderName = senderName;
        this.receiverName = receiverName;
        this.origin = origin;
        this.destination = destination;
        this.currentStatus = ShipmentStatus.BOOKED;
        this.currentLocation = origin;
        this.trackingHistory = new ArrayList<>();
        this.trackingHistory.add(new TrackingEvent(ShipmentStatus.BOOKED, origin));
    }

    public String getTrackingId() {
        return trackingId;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public ShipmentStatus getCurrentStatus() {
        return currentStatus;
    }

    public String getCurrentLocation() {
        return currentLocation;
    }

    public List<TrackingEvent> getTrackingHistory() {
        return Collections.unmodifiableList(trackingHistory);
    }

    public void updateStatus(ShipmentStatus newStatus, String location) {
        this.currentStatus = newStatus;
        this.currentLocation = location;
        this.trackingHistory.add(new TrackingEvent(newStatus, location));
    }

    public String getSummary() {
        return "Tracking ID: " + trackingId
                + " | Sender: " + senderName
                + " | Receiver: " + receiverName
                + " | Status: " + currentStatus.getDisplayName()
                + " | Current Location: " + currentLocation;
    }

    public String getDetailedInfo() {
        StringBuilder builder = new StringBuilder();
        builder.append("Tracking ID: ").append(trackingId).append(System.lineSeparator());
        builder.append("Sender Name: ").append(senderName).append(System.lineSeparator());
        builder.append("Receiver Name: ").append(receiverName).append(System.lineSeparator());
        builder.append("Origin: ").append(origin).append(System.lineSeparator());
        builder.append("Destination: ").append(destination).append(System.lineSeparator());
        builder.append("Current Status: ").append(currentStatus.getDisplayName()).append(System.lineSeparator());
        builder.append("Current Location: ").append(currentLocation).append(System.lineSeparator());
        builder.append("Tracking History:").append(System.lineSeparator());

        for (TrackingEvent event : trackingHistory) {
            builder.append(" - ").append(event).append(System.lineSeparator());
        }

        return builder.toString();
    }
}
