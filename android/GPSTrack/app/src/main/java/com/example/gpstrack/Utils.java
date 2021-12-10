package com.example.gpstrack;

import android.app.Application;
import android.content.Intent;
import android.content.SharedPreferences;

import com.google.android.gms.maps.model.LatLng;

public class Utils extends Application {


    // Login Strings
    public final static String LOGIN = "LOGIN";
    public final static String ID = "ID";
    public final static String ID_LOGIN = "Pass";
    public final static String LOGIN_SUCCESSFUL = "LOGIN_SUCCESSFUL";

    // Permissions Code
    public static final int PERMISSION_FINE_LOCATION_CODE = 99;
    public static final int PERMISSION_COARSE_LOCATION_CODE = 100;
    public static final int PERMISSION_BACKGROUND_LOCATION = 101;
    public static final int PERMISSION_FORGEGROUND_SERVICE = 102;

    // LocationRequest Values
    public final static int DEFAULT_INTERVAL = 1000;
    public final static int DEFAULT_FAST_INTERVAL = 1000;


    // Geofence
    public static final LatLng GEOFENCE_LATLNG = new LatLng(50.5870, 8.6829);

    // Notifications
    public static final String NOTIFICATION_CHANNEL_ID_SERVICE = "Service Channel";
    public static final String NOTIFICATION_CHANNEL_ID_GEOFENCE = "Geofence Channel";
    public static final String NOTIFICATION_TITLE_SERVICE = "GPSTrack App is Running";
    public static final String NOTIFICATION_TEXT_SERVICE = "Location is being tracked";

    public static final String NOTIFICATION_CHANNEL_NAME_SERVICE = "Service Channel";
    public static final String NOTIFICATION_CHANNEL_NAME_GEOFENCE = "Geofence Channel";

    // Service
    public static final int FOREGROUND_SERVICE_ID = 1012;


    //
    public static boolean checkLoginMatch(SharedPreferences sharedPreferences, String id){
        String id_sharedPreferences = sharedPreferences.getString(ID, "");
        if(id.equals(id_sharedPreferences)){
            return true;
        }
        return false;
    }

    /*
     *
     * TO DO
     * ADD CODE HERE TO CHECK if ID is in Databse
     *
     */
    public static boolean checkIdInDB(String ID){
        if(ID.equals(ID_LOGIN)) return true;
        return false;
    }
    

}
