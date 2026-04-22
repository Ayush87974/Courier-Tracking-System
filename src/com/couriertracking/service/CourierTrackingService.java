package com.couriertracking.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

import com.couriertracking.model.Shipment;
import com.couriertracking.model.ShipmentStatus;

public class CourierTrackingService {
    private final Map<String, Shipment> shipments = new LinkedHashMap<>();
    private int counter = 1001;

    public Shipment createShipment(String senderName, String receiverName, String origin, String destination) {
        String trackingId = buildTrackingId(origin);
        Shipment shipment = new Shipment(trackingId, senderName, receiverName, origin, destination);
        shipments.put(trackingId, shipment);
        return shipment;
    }

    public Shipment getShipmentByTrackingId(String trackingId) {
        return shipments.get(trackingId);
    }

    public List<Shipment> getAllShipments() {
        return new ArrayList<>(shipments.values());
    }

    public void updateShipmentStatus(String trackingId, ShipmentStatus newStatus, String currentLocation) {
        Shipment shipment = shipments.get(trackingId);
        if (shipment != null) {
            shipment.updateStatus(newStatus, currentLocation);
        }
    }

    private String buildTrackingId(String origin) {
        String normalizedOrigin = origin == null ? "" : origin.replaceAll("[^A-Za-z]", "").toUpperCase(Locale.ENGLISH);
        String originCode;
        if (normalizedOrigin.length() >= 3) {
            originCode = normalizedOrigin.substring(0, 3);
        } else if (normalizedOrigin.isEmpty()) {
            originCode = "GEN";
        } else {
            originCode = String.format("%-3s", normalizedOrigin).replace(' ', 'X');
        }

        return String.format("CTS-%s-%04d", originCode, counter++);
    }
}
