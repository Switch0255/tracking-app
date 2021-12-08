package com.example.gpstrack;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.app.TaskStackBuilder;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.os.IBinder;
import android.os.Looper;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;

import java.util.ArrayList;
import java.util.List;
import com.example.gpstrack.FirebaseConnectivity;

public class AppService extends Service{

    protected final String TAG = getClass().getSimpleName();

    private FusedLocationProviderClient fusedLocationProviderClient;
    private LocationCallback locationCallback;

    private NotificationCompat.Builder notificationBuilder;
    // Notification ID for ForegroundService
    private final int FOREGROUND_SERVICE_ID = 1012;

    private List<LightLocation> locationList = new ArrayList<>();

    /*
     * Will be called when the Service is created. It will be created only once in it's life time
     */
    @Override
    public void onCreate() {
        super.onCreate();
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(getApplicationContext());
        notificationBuilder = new NotificationCompat.Builder(getApplicationContext(), MainActivity.NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_android_notification)
                .setContentText("Service is Running")
                .setContentTitle("ServiceApp is Running");

        // Use Looper.myLooper() so the app runs on the backgound thread.
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                super.onLocationResult(locationResult);
                if(locationResult == null) return;
                Location location = locationResult.getLastLocation();
                updateNotification(FOREGROUND_SERVICE_ID,"Latitude : " + location.getLatitude() + ", Longitude : " + location.getLongitude());

                locationList.add(new LightLocation(location));
                //FirebaseConnectivity.writeData(locationList, "rY1UNukx3sXl6rDYVz9V");


            }
        };
        System.out.println(TAG + " : OnCreate : Called");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        System.out.println(TAG + " : onStartCommand : Called");
        startForeground(FOREGROUND_SERVICE_ID,notificationBuilder.build());
        getLocationUpdates();
        return START_STICKY;
    }

    /*
     * Initialize a LocationRequest Object and start the location updates
     */
    private void getLocationUpdates(){
        LocationRequest locationRequest = LocationRequest.create();
        locationRequest
                .setInterval(10000)
                .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                .setFastestInterval(10000);
        // Use try catch block because fusedLocationProvider needs Permission to ACCESS_FINE_LOCATION to get current location
        try{
            fusedLocationProviderClient.requestLocationUpdates(locationRequest, locationCallback, Looper.myLooper());
        }
        catch (SecurityException e){
            System.out.println(TAG + " : " + e.getMessage());
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    /*
     * Called when the service is destroyed
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        stopForeground(true);
        fusedLocationProviderClient.removeLocationUpdates(locationCallback);
    }

    /*
     * Return the NotificationManger from the SystemService
     */
    private NotificationManager getNotificationManager(){
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        return manager;
    }

    /*
     * Update the content of the notification of a given id with given contentText
     */
    private void updateNotification(int id, String contentText){
        notificationBuilder.setContentText(contentText);
        getNotificationManager().notify(id, notificationBuilder.build());
    }

}
