# Courier Tracking System

## Project Overview

This project is a **Courier Tracking System** developed for the **Logistics** domain.  
It helps track shipment status in real time using a Java desktop application built with Swing.

## Given Topic Details

| Field | Details |
|---|---|
| Title of Project | Courier Tracking System |
| Domain | Logistics |
| Description | Track shipment status |
| Hardware / Software Requirement | PC, Server |
| Technology | Java |
| Objective | Real-time tracking |
| Targeted Outcome | Working tracking system |

## Features

- Professional multi-page UI with Welcome, Add Courier, Track Order, and Operations Hub sections
- Automatically generate clear, unique tracking IDs like `CTS-DEL-1001`
- Create courier shipments with sender/receiver/route details
- Search shipment by tracking ID and view live route + status timeline
- Update shipment status from a dedicated operations workflow
- Real-time KPI cards for total shipments, in-transit, delivered, and delayed parcels
- Shipment dashboard with delayed rows highlighted for faster operations monitoring

## Project Structure

```text
src/
  com/couriertracking/
    CourierTrackingApp.java
    model/
      Shipment.java
      ShipmentStatus.java
      TrackingEvent.java
    service/
      CourierTrackingService.java
```

## App Screens

- Welcome home screen with guided actions
- Add Courier page for shipment registration
- Track Order page with details, history, and visual journey timeline
- Operations Hub page with KPI analytics, quick updates, and live shipment board

## How to Compile

Open the terminal in this folder and run:

```powershell
mkdir out
javac -d out src\com\couriertracking\CourierTrackingApp.java src\com\couriertracking\model\Shipment.java src\com\couriertracking\model\ShipmentStatus.java src\com\couriertracking\model\TrackingEvent.java src\com\couriertracking\service\CourierTrackingService.java
```

## How to Run

```powershell
java -cp out com.couriertracking.CourierTrackingApp
```

The app window will open on your desktop.

## Sample Use Cases

1. Create a shipment for a customer
2. Update status from `Booked` to `In Transit`
3. Change location as the package moves
4. Track the shipment using the generated tracking ID
5. Mark the shipment as `Delivered`

## Outcome

This project demonstrates how a logistics company can maintain shipment records and provide real-time courier tracking through a modernized Java Swing interface with operational analytics and cleaner user workflows.
