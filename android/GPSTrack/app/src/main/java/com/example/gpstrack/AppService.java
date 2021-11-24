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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;

public class AppService extends Service{

    protected final String TAG = getClass().getSimpleName();

    private FusedLocationProviderClient fusedLocationProviderClient;
    private LocationCallback locationCallback;
    private final String  APP_NAME = "GPS_Track App";
    private NotificationCompat.Builder notificationBuilder;


    /*
     * Will be called when the Service is created. It will be created only once in it's life time
     */
    @Override
    public void onCreate() {
        super.onCreate();
//        createNotification(MainActivity.NOTIFICATION_CHANNEL_ID);
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(getApplicationContext());
        notificationBuilder = new NotificationCompat.Builder(getApplicationContext(), MainActivity.NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_android_notification)
                .setContentText("Service is Running")
                .setContentTitle( APP_NAME + " is Running");


        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                super.onLocationResult(locationResult);
                if(locationResult == null) return;
                Location location = locationResult.getLastLocation();
                System.out.println(TAG + " : New Location Found");

                //showNotifications("Latitude : " + location.getLatitude() + ", Longitude : " + location.getLongitude());
                updateNotification("Latitude : " + location.getLatitude() + ", Longitude : " + location.getLongitude());
                /*
                #################### TO DO #############################
                Here : Upload GPS Data to the database
                ########################################################
                */



            }
        };
        System.out.println(TAG + " : OnCreate : Called");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        System.out.println(TAG + " : onStartCommand : Called");
        startForeground(1012,notificationBuilder.build());
        getLocationUpdates();
        return START_STICKY;
    }

    private void createNotification(String notification_id){
        Intent notificationIntent = new Intent(this, AppService.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, 0);
        Notification.Builder notification = new Notification
                .Builder(this, notification_id)
                .setSmallIcon(R.drawable.ic_android_notification)
                .setContentText("Service is Running")
                .setContentIntent(pendingIntent);

        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        manager.notify(0, notification.build());
    }

    private void getLocationUpdates(){
        LocationRequest locationRequest = LocationRequest.create();
        locationRequest
                .setInterval(1000)
                .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                .setFastestInterval(1000);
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

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopForeground(true);
        fusedLocationProviderClient.removeLocationUpdates(locationCallback);
        System.out.println(TAG + " : onDestroy : Called");
    }

    public void showNotifications(String locationString){
        Intent notificationIntent = new Intent(getApplicationContext(), MainActivity.class);

        TaskStackBuilder stackBuilder = TaskStackBuilder.create(getApplicationContext());
        stackBuilder.addParentStack(MainActivity.class);
        stackBuilder.addNextIntent(notificationIntent);

        PendingIntent pendingIntent = PendingIntent.getActivity(getApplicationContext(), 0, notificationIntent, 0);

        Notification.Builder notificationBuilder = null;
        notificationBuilder = new Notification.Builder(getApplicationContext(), MainActivity.NOTIFICATION_CHANNEL_ID)
                .setContentTitle("Locations")
                .setContentText(locationString)
                .setSmallIcon(R.drawable.ic_android_notification)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        getNotificationManager().notify(0, notificationBuilder.build());

    }

    private NotificationManager getNotificationManager(){
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        return manager;
    }

    private void updateNotification(String contentText){
        notificationBuilder.setContentText(contentText);
        getNotificationManager().notify(1012, notificationBuilder.build());
    }

}
