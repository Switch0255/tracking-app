package com.example.gpstrack;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import com.google.android.gms.maps.model.LatLng;

import java.net.NetworkInterface;
import java.util.HashMap;

/*
 * Class for utilities/ immutable variables that can be used by any class
 */
public class Utils extends Application {

    public static final String DATABASE_NAME = "fahrzeuge";
    public static final String DATABSE_FIELD = "coords";
    // Login Strings
    public final static String LOGIN = "LOGIN";
    public final static String ID = "ID";
    public final static String LOGIN_SUCCESSFUL = "LOGIN_SUCCESSFUL";

    // Permissions Code
    public static final int GOOGLE_PLAY_SERVICES = 100;
    public static final int PERMISSION_FINE_LOCATION_CODE = 101;
    public static final int PERMISSION_COARSE_LOCATION_CODE = 102;
    public static final int PERMISSION_BACKGROUND_LOCATION = 103;
    public static final int PERMISSION_FORGEGROUND_SERVICE = 104;
    public static final int PERMISSION_INTERNET = 105;
    public static final int GPS_ERROR_CODE = 106;
    public static final int LOGIN_ERROR_CODE = 107;
    public static final int LOCATION_NOT_FOUND = 108;
    public static final int INTERNET_NOT_AVAILABLE = 109;
    public static final int DOUBLE_LOGIN_DENIED = 110;

    // LocationRequest Values
    public final static int DEFAULT_INTERVAL = 1000;
    public final static int DEFAULT_FAST_INTERVAL = 1000;

    // Geofence
    public static final LatLng GEOFENCE_LATLNG = new LatLng(50.5870, 8.6829);
    public static final float GEOFENCE_RADIUS = 1000;
    public static final String GEOFENCE_ID = "GEOFENCE_ID";

    // Notifications
    public static final String NOTIFICATION_CHANNEL_ID_SERVICE = "Service Channel";
    public static final String NOTIFICATION_CHANNEL_ID_GEOFENCE = "Geofence Channel";
    public static final String NOTIFICATION_TITLE_SERVICE = "GPSTrack App is Running";
    public static final String NOTIFICATION_TEXT_SERVICE = "Location is being tracked";

    public static final String NOTIFICATION_CHANNEL_NAME_SERVICE = "Service Channel";
    public static final String NOTIFICATION_CHANNEL_NAME_GEOFENCE = "Geofence Channel";

    // Service
    public static final int FOREGROUND_SERVICE_ID = 1012;

    // Others
    public static final String GRANTED = "GRANTED";
    public static final String DENIED = "DENIED";
    public static final String COARSE = "COARSE";
    public static final String FINE = "FINE";
    private static int INTERVAL = 5000;

    /*
     * Codes and their Meanings for different circumstances
     */
    public static final HashMap <Integer, String> ERROR_CODE = new HashMap<Integer, String>(){{
        put(GOOGLE_PLAY_SERVICES, "GOOGLE_PLAY_SERVICE NOT AVAILABLE");
        put(PERMISSION_FINE_LOCATION_CODE, "PRECICE LOCATION PERMISSION DENIED");
        put(PERMISSION_COARSE_LOCATION_CODE, "LOCATION PERMISSION ACCESS DENIED");
        put(PERMISSION_BACKGROUND_LOCATION, "BACKGROUND LOCATION PERMISSION DENIED");
        put(PERMISSION_INTERNET, "INTERNET NOT CONNECTED");
        put(GPS_ERROR_CODE, "GPS NOT AVAILABLE");
        put(LOGIN_ERROR_CODE, "FAILED TO LOGIN");
        put(LOCATION_NOT_FOUND, "LOCATION NOT AVAILABLE");
        put(INTERNET_NOT_AVAILABLE, "INTERNET NOT AVAILABLE");
        put(DOUBLE_LOGIN_DENIED, "ID ALREADY IN SERVICE");
    }};

    public static int getInterval(){
        return INTERVAL;
    }

    public static void setInterval(int interval){
        INTERVAL = interval;
    }


}
