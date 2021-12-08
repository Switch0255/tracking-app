package com.example.gpstrack;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailabilityLight;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.OnSuccessListener;


public class MainActivity extends AppCompatActivity {

    public static final String TAG = "MainActivity";

    // TEXT VIEWS
    private TextView tv_latitide, tv_longitude, tv_connectionStatus, tv_id;
    // BUTTONS
    private Button btn_start, btn_stop;
    // PERMISSION CODES
    private static final int PERMISSION_FINE_LOCATION_CODE = 99;
    private static final int PERMISSION_COARSE_LOCATION_CODE = 100;
    private static final int PERMISSION_BACKGROUND_LOCATION = 101;
    private static final int PERMISSION_FORGEGROUND_SERVICE = 102;

    private final int DEFAULT_INTERVAL = 1000;
    private final int DEFAULT_FAST_INTERVAL = 1000;

    private FusedLocationProviderClient fusedLocationProviderClient;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;
    protected Location mlocation;

    public static String INTENT_NAME = "EXTRA_INTENT";

    public static final String NOTIFICATION_CHANNEL_ID = "Service Channel";
    public static final String NOTIFICATION_CHANNEL_ID_2 = "Geofence Channel";

    private static final String NOTIFICATION_CHANNEL_NAME = "Service Channel";
    private static final String NOTIFICATION_CHANNEL_NAME_2 = "Geofence Channel";
    private static final String GEOFENCE_ID = "GEFENCE_FIXED_ID";
    private static final LatLng GEOFENCE_LATLNG = new LatLng(50.5870, 8.6829);
    private static final float GEOFENCE_RADIUS = 100;

    private AppMapFragment fragment;
    private String[] app_permissions = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_BACKGROUND_LOCATION};

    /*
     * Create the App
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        // Check if Google Play Services are available . Return if not
        if(!checkGooglePlayService()){
            Toast.makeText(this,"Google Play is not Installed", Toast.LENGTH_SHORT).show();
            return;
        }
        // Initialize the Fields from Layout
        this.tv_connectionStatus = findViewById(R.id.tv_connectionStatus);
        this.tv_longitude = findViewById(R.id.tv_Longitude);
        this.tv_latitide = findViewById(R.id.tv_Latitude);
        this.btn_start = findViewById(R.id.button_start);
        this.btn_stop = findViewById(R.id.button_stop);
        this.tv_id = findViewById(R.id.tv_ID);
        tv_id.setText(getIntent().getStringExtra("ID"));
        // Check for permissions
        checkPermissions();
        // Initialize LocationRequest Object
        initLocationRequest();
        // Initialize LocationCallback Object
        initLocationCallback();
        // Initialize FusedLocationProviderClient Oject
        initFusedLocationProviderClient();
        // Initialize the MapFragement
        initMapFragment();
        // Create a NotificationChannel used by the Service
        createNotificationChannel(NOTIFICATION_CHANNEL_ID, NOTIFICATION_CHANNEL_NAME, NotificationManager.IMPORTANCE_LOW);
        // Create a NotificationChannel used by Geofence
        createNotificationChannel(NOTIFICATION_CHANNEL_ID_2, NOTIFICATION_CHANNEL_NAME_2, NotificationManager.IMPORTANCE_LOW);
        // Set a Listioner for button
        btn_start.setOnClickListener(this::startService);       // call startServicer(View v) method when clicked
        btn_stop.setOnClickListener(this :: stopService);       // call stopService(View v) method when clicked
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode){
            case PERMISSION_FINE_LOCATION_CODE:
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    if(ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED){
                        fusedLocationProviderClient.getLastLocation().addOnSuccessListener(MainActivity.this, new OnSuccessListener<Location>() {
                            @Override
                            public void onSuccess(Location location) {
                                // Permission Granted
                                mlocation = location;
                            }
                        });
                    }
                } else {
                    Toast.makeText(this, "Permission Denied, Closing App", Toast.LENGTH_SHORT);
                    finish();
                }
                break;
            case PERMISSION_BACKGROUND_LOCATION:
                if(grantResults[0] == PackageManager.PERMISSION_DENIED){
                    Toast.makeText(this, "This Permissions are needed by the App to function", Toast.LENGTH_LONG).show();
                    requestPermissions(new String[]{app_permissions[2]}, PERMISSION_BACKGROUND_LOCATION );
                    if(grantResults[0] != PackageManager.PERMISSION_DENIED){
                        Toast.makeText(this, "Permission Denied, Closing App", Toast.LENGTH_SHORT);
                        finish();
                    }
                }
        }
    }

    /*
     * Initialize the FusedLocationProviderClient Object
     * It will provide the new Location every second
     */
    private void initFusedLocationProviderClient(){
        this.fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
        if(ActivityCompat.checkSelfPermission(MainActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED){
            fusedLocationProviderClient.requestLocationUpdates(locationRequest, locationCallback, null);
            fusedLocationProviderClient.getLastLocation().addOnSuccessListener(MainActivity.this, new OnSuccessListener<Location>() {
                @Override
                public void onSuccess(Location location) {
                    // Permission Granted
                    mlocation = location;
                    updateUI(mlocation);
                }
            });
        }
    }

    /*
     * Initialize LocationCallback Object the update the UI every time a new location is found
     */
    private void initLocationCallback(){
        this.locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                super.onLocationResult(locationResult);
                if (locationResult == null) return;
                mlocation = locationResult.getLastLocation();
                updateUI(mlocation);
            }
        };
    }

    /*
     * Initialize the LocationRequestion Object
     */
    private void initLocationRequest(){
        this.locationRequest = LocationRequest.create();
        this.locationRequest.setInterval(DEFAULT_INTERVAL);
        this.locationRequest.setFastestInterval(DEFAULT_FAST_INTERVAL);
        this.locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
    }

    /*
     * Initialize the Map Fragment in the app
     */
    private void initMapFragment(){
        fragment = new AppMapFragment();
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frame_layout, fragment)
                .commit();
    }

    /*
     * Create a notification channel that can be used by the app
     */
    private void createNotificationChannel(String channe_id, String channel_name, int importance){
        NotificationChannel serviceChannel = new NotificationChannel(channe_id, channel_name, importance);
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(serviceChannel);

    }

    /*
     * Start the Service and start sending location data to the Server
     * Add the Geofence in the Hardcoded LatLng
     */
    public void startService(View v){
        Intent serviceIntent = new Intent(this, AppService.class);
        startForegroundService(serviceIntent);
        fragment.addGeofence(GEOFENCE_LATLNG, GEOFENCE_RADIUS);
    }

    /*
     * Stop the Service, and thus update of location to the server.
     * Remove the Geofencing
     */
    public  void stopService(View v){
        Intent serviceIntent = new Intent(this, AppService.class);
        stopService(serviceIntent);
        fragment.getGeofencingClient().removeGeofences(fragment.getPendingIntent()).addOnSuccessListener(this, new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                Toast.makeText(getApplicationContext(), "Stopped", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /*
     * Update the UI to show the current Location
     */
    private void updateUI(Location location){
        if(location != null){
            this.tv_latitide.setText(String.valueOf(location.getLatitude()));
            this.tv_longitude.setText(String.valueOf(location.getLongitude()));
        }
        else{
            this.tv_latitide.setText("Location not Detected");
            this.tv_longitude.setText("Location not Detected");
            Toast.makeText(getApplicationContext(), "GPS not detected", Toast.LENGTH_SHORT);
        }
    }

    /*
     * Check for Google play Services needed by the app to function
     */
    private boolean checkGooglePlayService(){
        return ConnectionResult.SUCCESS == GoogleApiAvailabilityLight.getInstance().isGooglePlayServicesAvailable(this);
    }

    /*
     * Ask for permissions needed by the app if not already given
     */
    private void checkPermissions(){
        if (ActivityCompat.checkSelfPermission(this, app_permissions[0]) != PackageManager.PERMISSION_GRANTED ) {
            requestPermissions(new String[]{app_permissions[0]}, PERMISSION_FINE_LOCATION_CODE );
        }
        if (ActivityCompat.checkSelfPermission(this, app_permissions[2]) != PackageManager.PERMISSION_GRANTED ) {
            requestPermissions(new String[]{app_permissions[2]}, PERMISSION_BACKGROUND_LOCATION );
        }
        if (ActivityCompat.checkSelfPermission(this, app_permissions[1]) != PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{app_permissions[1]}, PERMISSION_COARSE_LOCATION_CODE);
        }
    }

}