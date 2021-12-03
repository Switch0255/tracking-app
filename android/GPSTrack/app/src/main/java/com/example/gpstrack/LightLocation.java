package com.example.gpstrack;

import android.location.Location;

public class LightLocation {
    public double latitude;
    public double longitude;
    public long time;

    public LightLocation(Location location) {
        this.latitude = location.getLatitude();
        this.longitude = location.getLongitude();
        this.time = location.getTime();
    }
}
