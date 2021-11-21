package com.example.serviceapp;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.location.LocationRequest;
import android.preference.Preference;
import android.preference.PreferenceManager;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.LocationResult;

import java.util.List;


public class LocationResultHelper {

    private static final String TAG = "LocationResultHelper";
    public static final String KEY_LOCATION_RESULTS = "key-location-results";
    private Context context;
    private Location location;

    public LocationResultHelper(Context context, Location location){
        this.context = context;
        this.location = location;
    }

    public Location getLocation() {
        return location;
    }

    public String getLocationString(){
        if(location == null){
            return "Unknown";
        }
        return "(" + location.getLongitude() + ", " + location.getLongitude() + ")";
    }

    public void showNotifications(){
        Intent notificationIntent = new Intent(context, MainActivity.class);

        TaskStackBuilder stackBuilder = TaskStackBuilder.create(context);
        stackBuilder.addParentStack(MainActivity.class);
        stackBuilder.addNextIntent(notificationIntent);

        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, notificationIntent, 0);

        Notification.Builder notificationBuilder = null;
        notificationBuilder = new Notification.Builder(context, MainActivity.NOTIFICATION_CHANNEL_ID)
                .setContentTitle("Locations")
                .setContentText(getSaveLocationResults(context))
                .setSmallIcon(R.drawable.ic_android_notification)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        getNotificationManager().notify(0, notificationBuilder.build());

    }

    private NotificationManager getNotificationManager(){
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        return manager;
    }


    public void saveLocationResults(){
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit()
                .putString(KEY_LOCATION_RESULTS, getLocationString())
                .apply();
        System.out.println(TAG + " : Location Saved");
    }

    public static String getSaveLocationResults(Context context){
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getString(KEY_LOCATION_RESULTS, "Default Value");
    }


}
