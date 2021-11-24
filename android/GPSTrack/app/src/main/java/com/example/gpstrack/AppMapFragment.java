package com.example.gpstrack;

import android.Manifest;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingClient;
import com.google.android.gms.location.GeofencingEvent;
import com.google.android.gms.location.GeofencingRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import java.util.List;
import java.util.Random;

public class AppMapFragment extends Fragment implements OnMapReadyCallback {
    protected SupportMapFragment supportMapFragment;
    protected GoogleMap mMap;

    private static final int PERMISSION_FINE_LOCATION_CODE = 99;
    private static final int PERMISSION_COARSE_LOCATION_CODE = 100;
    private static final int PERMISSION_BACKGROUND_LOCATION = 101;
    private static final float GEOFENCE_RADIUS = 100;
    private GeofencingClient geofencingClient;

    private static final String geofenceID = "BERLINER_PLATZ_ID";
    private static final String GEOFENCE_ID = "GEFENCE_FIXED_ID";
    private static final LatLng GEOFENCE_LATLNG = new LatLng(50.5870, 8.6829);
    private PendingIntent pendingIntent;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);
        supportMapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.frg_map);
        supportMapFragment.getMapAsync(this);
        geofencingClient = LocationServices.getGeofencingClient(getContext());

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        //LatLng berlinerPlatz = new LatLng(50.5837, 8.6792);
        mMap.addMarker(new MarkerOptions().position(GEOFENCE_LATLNG).title("THM"));
        //mMap.moveCamera(CameraUpdateFactory.newLatLng(GEOFENCE_LATLNG));
        addCircle(GEOFENCE_LATLNG, GEOFENCE_RADIUS);
        //addGeofence(GEOFENCE_LATLNG, GEOFENCE_RADIUS);
        enableUserLocation();
    }

    public GeofencingClient getGeofencingClient(){
        return geofencingClient;
    }

    private void enableUserLocation() {
        if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        } else {
            // Ask For Permission
            if (ActivityCompat.shouldShowRequestPermissionRationale(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION)) {
                ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSION_FINE_LOCATION_CODE);
            } else {
                ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSION_FINE_LOCATION_CODE);
            }
        }
    }

    private void addCircle(LatLng latlng, float radius) {
        CircleOptions circleOptions = new CircleOptions();
        circleOptions.center(latlng);
        circleOptions.radius(radius);
        circleOptions.strokeColor(Color.argb(255, 255, 0, 0));
        circleOptions.strokeWidth(4);
        mMap.addCircle(circleOptions);
    }

    public void addGeofence(LatLng latLng, float radius) {
        try{
            Geofence geofence = getGeofence(GEOFENCE_ID, latLng, radius, Geofence.GEOFENCE_TRANSITION_ENTER | Geofence.GEOFENCE_TRANSITION_EXIT);
            GeofencingRequest geofencingRequest = getGeofencingRequest(geofence);
            PendingIntent pendingIntent = getPendingIntent();
            if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return;
            }

            geofencingClient
                    .addGeofences(geofencingRequest, pendingIntent)
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            System.out.println("Geofence Added");
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {

                        }
                    });

        }
        catch (Exception e){
            Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_LONG).show();
            System.out.println("Exception Geofence : " + e.getMessage());
        }


    }

    public GeofencingRequest getGeofencingRequest(Geofence geofence){
        return new GeofencingRequest.Builder()
                .addGeofence(geofence)
                .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
                .build();
    }

    public Geofence getGeofence(String ID, LatLng latlng, float radius, int transitiontype ){

        return new Geofence.Builder()
                .setCircularRegion(latlng.latitude, latlng.longitude,radius )
                .setRequestId(ID)
                .setTransitionTypes(transitiontype)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .build();
    }

    public PendingIntent getPendingIntent(){
        if(pendingIntent != null) return pendingIntent;
        Intent intent = new Intent(getContext(), GeofenceBroadcastReceiver.class);
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S){
            pendingIntent = PendingIntent.getBroadcast(getContext(), 524, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE);

        }else{
            pendingIntent = PendingIntent.getBroadcast(getContext(), 524, intent, PendingIntent.FLAG_UPDATE_CURRENT);
        }
        return pendingIntent;
    }
    public static class GeofenceBroadcastReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {

            GeofencingEvent geofencingEvent = GeofencingEvent.fromIntent(intent);

            List<Geofence> geofenceList = geofencingEvent.getTriggeringGeofences();

            int transitionType = geofencingEvent.getGeofenceTransition();

            PendingIntent pendingIntent = null;
            Intent intent1 = new Intent(context, MainActivity.class);
            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S){
                pendingIntent = PendingIntent.getBroadcast(context, 524, intent1, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            }else{
                pendingIntent = PendingIntent.getBroadcast(context, 524, intent1, PendingIntent.FLAG_UPDATE_CURRENT);
            }
            System.out.println("Broadcast Received + Transition Type : " + transitionType);
            System.out.println("Has Error : " + (geofencingEvent.hasError()));
            switch(transitionType){
                case Geofence.GEOFENCE_TRANSITION_ENTER:


                    NotificationCompat.Builder enter_notification = new NotificationCompat.Builder(context, MainActivity.NOTIFICATION_CHANNEL_ID_2)
                            .setSmallIcon(R.drawable.ic_android_notification)
                            .setContentText("You have entered the Service Zone")
                            .setContentTitle("In the Service Zone")
                            .setContentIntent(pendingIntent);
                    NotificationManagerCompat.from(context).notify(new Random().nextInt(), enter_notification.build());
                    System.out.println("Notification Created");


                    Toast.makeText(context, "ENTER", Toast.LENGTH_SHORT).show();
                    break;

                case Geofence.GEOFENCE_TRANSITION_EXIT:

                    NotificationCompat.Builder exit_notification = new NotificationCompat.Builder(context, MainActivity.NOTIFICATION_CHANNEL_ID)
                            .setSmallIcon(R.drawable.ic_android_notification)
                            .setContentText("You have exited the Service Zone, Please return ASAP")
                            .setContentTitle("Out of Service Zone")
                            .setContentIntent(pendingIntent);
                    NotificationManagerCompat.from(context).notify(new Random().nextInt(), exit_notification.build());


                    Toast.makeText(context, "EXIT", Toast.LENGTH_SHORT).show();

                    break;
            }

        }
    }
}