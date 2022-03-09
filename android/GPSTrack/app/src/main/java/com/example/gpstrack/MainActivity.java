package com.example.gpstrack;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailabilityLight;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.Locale;

/*
 * Main Class used for tracking
 */
public class MainActivity extends AppCompatActivity {

    public static final String TAG = "MainActivity";

    // TEXT VIEWS
    private TextView tv_latitide, tv_longitude, tv_connectionStatus, tv_id, tv_location, tv_background, tv_fine;
    // BUTTONS
    private Button btn_start, btn_stop, btn_logout, btn_refresh_permission;

    private FusedLocationProviderClient fusedLocationProviderClient;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;
    protected Location mlocation;

    private AppMapFragment fragment;
    private String[] app_permissions = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_BACKGROUND_LOCATION};

    private SharedPreferences sharedPreferences;

    /*
     * Create the App
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Check if Google Play Services are available . Return if not

        if(!checkGooglePlayService()){
            Toast.makeText(this,Utils.ERROR_CODE.get(Utils.GOOGLE_PLAY_SERVICES), Toast.LENGTH_SHORT).show();
            finish();
        }

        checkLogin(); // Check For Login

        // Initialize the Fields from Layout
        this.tv_connectionStatus = findViewById(R.id.tv_connectionStatus);
        this.tv_longitude = findViewById(R.id.tv_Longitude);
        this.tv_latitide = findViewById(R.id.tv_Latitude);
        this.tv_location = findViewById(R.id.tv_location);
        this.tv_background = findViewById(R.id.tv_backgournd);
        this.tv_fine = findViewById(R.id.tv_fine);

        this.btn_start = findViewById(R.id.button_start);
        this.btn_stop = findViewById(R.id.button_stop);
        this.btn_logout = findViewById(R.id.button_logout);
        this.btn_refresh_permission = findViewById(R.id.btn_refresh_permission);


        //initMapFragment();                          // Initialize the MapFragement

        createNotificationChannel(Utils.NOTIFICATION_CHANNEL_ID_SERVICE, Utils.NOTIFICATION_CHANNEL_NAME_SERVICE, NotificationManager.IMPORTANCE_LOW);         // Create a NotificationChannel used by the Service
        createNotificationChannel(Utils.NOTIFICATION_CHANNEL_ID_GEOFENCE, Utils.NOTIFICATION_CHANNEL_NAME_GEOFENCE, NotificationManager.IMPORTANCE_LOW);        // Create a NotificationChannel used by Geofence
        btn_start.setOnClickListener(this::startService);       // call startServicer(View v) method when clicked
        btn_stop.setOnClickListener(this :: stopService);       // call stopService(View v) method when clicked
        btn_logout.setOnClickListener(this :: logout);
        btn_refresh_permission.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkPermissions();
            }
        });

        checkPermissions();
        initLocationRequest();                      // Initialize LocationRequest Object
        initLocationCallback();                     // Initialize LocationCallback Object
        initFusedLocationProviderClient();          // Initialize FusedLocationProviderClient Oject

    }

    /*
     * Stop the service if it is running and remove the user id from automatic logging in.
     * Go back to LoginActivity
     *
     */
    private void logout(View view) {
        stopService(view);
        sharedPreferences.edit().clear();
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();

    }

    /*
     * Method for way to proceed when permission has been granted or denied
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode){
            case Utils.PERMISSION_COARSE_LOCATION_CODE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    this.tv_location.setText(Utils.GRANTED);
                    if(ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED){
                        fusedLocationProviderClient.getLastLocation().addOnSuccessListener(MainActivity.this, new OnSuccessListener<Location>() {
                            @Override
                            public void onSuccess(Location location) {
                                // Permission Granted
                                mlocation = location;
                            }
                        });
                    }
                } else if(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_DENIED){
                    this.tv_location.setText(Utils.DENIED);
                    Toast.makeText(this, Utils.ERROR_CODE.get(Utils.PERMISSION_COARSE_LOCATION_CODE), Toast.LENGTH_SHORT).show();
                }
                break;
            case Utils.PERMISSION_BACKGROUND_LOCATION:
                if(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                    this.tv_background.setText(Utils.GRANTED);
                }
                else{
                    this.tv_background.setText(Utils.DENIED);
                }
                break;
            case Utils.PERMISSION_FINE_LOCATION_CODE:
                if(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                    this.tv_fine.setText(Utils.GRANTED);
                }
                else {
                    Toast.makeText(this, Utils.ERROR_CODE.get(Utils.PERMISSION_FINE_LOCATION_CODE), Toast.LENGTH_LONG).show();
                    this.tv_fine.setText(Utils.DENIED);
                }
                break;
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
        this.locationRequest.setInterval(Utils.DEFAULT_INTERVAL);
        this.locationRequest.setFastestInterval(Utils.DEFAULT_FAST_INTERVAL);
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
        if(ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION ) == PackageManager.PERMISSION_GRANTED  && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED){
            if(checkInternet()){
                Intent serviceIntent = new Intent(this, AppService.class);
                startForegroundService(serviceIntent);
            }

        }
        else if(ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED){
            Toast.makeText(getApplicationContext(), Utils.ERROR_CODE.get(Utils.PERMISSION_COARSE_LOCATION_CODE), Toast.LENGTH_SHORT).show();
        }
        else if(ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED){
            Toast.makeText(getApplicationContext(), Utils.ERROR_CODE.get(Utils.PERMISSION_BACKGROUND_LOCATION), Toast.LENGTH_SHORT).show();
        }

//        fragment.addGeofence(Utils.GEOFENCE_LATLNG, Utils.GEOFENCE_RADIUS);
    }

    /*
     * Stop the Service, and thus update of location to the server.
     *
     */
    public  void stopService(View v){
        Intent serviceIntent = new Intent(this, AppService.class);
        stopService(serviceIntent);
        /*
        fragment.getGeofencingClient().removeGeofences(fragment.getPendingIntent()).addOnSuccessListener(this, new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                Toast.makeText(getApplicationContext(), "Stopped", Toast.LENGTH_SHORT).show();
            }
        });
         */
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
            this.tv_latitide.setText(Utils.ERROR_CODE.get(Utils.LOCATION_NOT_FOUND));
            this.tv_longitude.setText(Utils.ERROR_CODE.get(Utils.LOCATION_NOT_FOUND));
            Toast.makeText(getApplicationContext(), Utils.ERROR_CODE.get(Utils.GPS_ERROR_CODE), Toast.LENGTH_SHORT).show();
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
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION}, Utils.PERMISSION_COARSE_LOCATION_CODE);
        }
        else if(ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_DENIED){
            this.tv_background.setText(Utils.DENIED);
        }
        else{
            this.tv_background.setText(Utils.GRANTED);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, Utils.PERMISSION_FINE_LOCATION_CODE );
        }
        else if(ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_DENIED){
            this.tv_fine.setText(Utils.DENIED);
        }
        else{
            this.tv_fine.setText(Utils.GRANTED);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED ) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_BACKGROUND_LOCATION}, Utils.PERMISSION_BACKGROUND_LOCATION );
        }
        else if(ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_DENIED){
            this.tv_background.setText(Utils.DENIED);
        }
        else{
            this.tv_background.setText(Utils.GRANTED);
        }



    }

    /*
     * Check if id is valid or not
     */
    private void checkLogin(){
        sharedPreferences = this.getSharedPreferences(Utils.LOGIN, MODE_PRIVATE);
        String id = sharedPreferences.getString(Utils.ID, "");
        if(id == null || id.equals("")){
            goToLoginActivity(0);
        }
        else{
            checkInDB(id);
        }
        this.tv_id = findViewById(R.id.tv_ID);
        this.tv_id.setText(id);
    }

    /*
     * Check if the Id is in the Database
     */
    private void checkInDB(String id){
        DocumentReference docRef = FirebaseConnectivity.db.collection(Utils.DATABASE_NAME).document(id);
        docRef.get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {

                    } else {
                        goToLoginActivity(Utils.LOGIN_ERROR_CODE);
                    }
                } else {
                    Log.d(TAG, "get failed with ", task.getException());
                }
            }
        });
    }

    /*
     * Finish the MainActivity and return to LoginActivity
     */
    private void goToLoginActivity(int errorCode){
        if(errorCode != 0){
            Toast.makeText(getApplicationContext(), Utils.ERROR_CODE.get(errorCode), Toast.LENGTH_SHORT).show();
        }
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    /*
     * Check if the internet connection is available
     */
    private boolean checkInternet(){
        ConnectivityManager connectivityManager = getSystemService(ConnectivityManager.class);
        Network currentNetwork = connectivityManager.getActiveNetwork();

        NetworkCapabilities caps = connectivityManager.getNetworkCapabilities(currentNetwork);

        if(caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)){
            return true;
        }
        else{
            Toast.makeText(getApplicationContext(), Utils.ERROR_CODE.get(Utils.INTERNET_NOT_AVAILABLE), Toast.LENGTH_SHORT).show();
        }
        return false;

    }

}