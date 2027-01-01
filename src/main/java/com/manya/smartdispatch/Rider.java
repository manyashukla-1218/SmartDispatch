package com.manya.smartdispatch;

import jakarta.persistence.*;

@Entity
@Table(name = "riders")
public class Rider {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private double latitude;
    private double longitude;
    private int batteryPercent;
    @Enumerated(EnumType.STRING)
    private RiderStatus status = RiderStatus.AVAILABLE;

    protected Rider() {}

    public Rider(String name, double latitude, double longitude, int batteryPercent) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.batteryPercent = batteryPercent;
    }

    public void markBusy() { status = RiderStatus.BUSY; }
    public void markAvailable() { status = RiderStatus.AVAILABLE; }
    public void moveTo(double lat, double lon) { latitude = lat; longitude = lon; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public int getBatteryPercent() { return batteryPercent; }
    public RiderStatus getStatus() { return status; }
}
