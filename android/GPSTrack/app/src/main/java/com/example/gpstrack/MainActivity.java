package com.example.gpstrack;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;


import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public class MainActivity extends AppCompatActivity {


    private TextView tv_connection, tv_longitude, tv_latitude, tv_lastUpdate, tv_locations;
    private String[] app_permissions = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_BACKGROUND_LOCATION};

    private final int PERMISSION_FINE_LOCATION = 99;
    private final int DEFAULT_INTERVAL = 1000;
    private final int DEFAULT_FAST_INTERVAL = 1000;

    private static SimpleDateFormat formatter = new SimpleDateFormat("HH:mm:ss");
    private static Date date = new Date();

    private FusedLocationProviderClient fusedLocationProviderClient;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;
    private TreeMap<Date, Location> locationMap = new TreeMap<>();


    // #######################################
    private StringBuffer stringBuffer = new StringBuffer("");
    protected static Location locationThis;

    private boolean isConnected = false;



    Thread thread = new Thread(new Runnable() {
        @Override
        public void run() {


            while (!Thread.interrupted())
                try {
                    Thread.sleep(5000);
                    runOnUiThread(new Runnable() // start actions in UI thread
                    {
                        @Override
                        public void run() {

                            updateUI(locationThis);
                            if (!isConnected) {
                                locationMap.put(date, locationThis);
                            }
                            if (!isConnected && !locationMap.isEmpty()) {
                                // ############# TO DO #################
                                // Send the Data to the server and empty the Map

                                FirebaseConnectivity.writeData(new ArrayList<Location>(locationMap.values()),
                                        "rY1UNukx3sXl6rDYVz9V"); //Beispiel-User
                            }
                        }
                    });
                } catch (InterruptedException e) {
                    Toast.makeText(getApplicationContext(), "Error Occured", Toast.LENGTH_SHORT);
                }
        }
    });

    @RequiresApi(api = Build.VERSION_CODES.S)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        this.tv_connection = findViewById(R.id.tv_Connection);
        this.tv_longitude = findViewById(R.id.tv_longitude);
        this.tv_latitude = findViewById(R.id.tv_latitude);
        this.tv_lastUpdate = findViewById(R.id.tv_lastUpdate);
        this.tv_locations = findViewById(R.id.tv_locations);
        this.tv_locations.setMovementMethod(new ScrollingMovementMethod());
        this.fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
        this.locationRequest = LocationRequest.create();
        this.locationRequest.setInterval(DEFAULT_INTERVAL);
        this.locationRequest.setFastestInterval(DEFAULT_FAST_INTERVAL);
        this.locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        while (ActivityCompat.checkSelfPermission(this, app_permissions[0]) != PackageManager.PERMISSION_GRANTED) {
            // Permission not granted
            requestPermissions(new String[]{app_permissions[0]}, PERMISSION_FINE_LOCATION);
        }

        this.locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                super.onLocationResult(locationResult);
                if (locationResult == null) return;
                locationThis = locationResult.getLastLocation();
            }
        };

        start();
        thread.start();
        //startService(new Intent(this,MyService.class));

    }

    private void start(){
        if(ActivityCompat.checkSelfPermission(MainActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED){
            fusedLocationProviderClient.requestLocationUpdates(locationRequest, locationCallback, null);
            fusedLocationProviderClient.getLastLocation().addOnSuccessListener(MainActivity.this, new OnSuccessListener<Location>() {
                @Override
                public void onSuccess(Location location) {
                    // Permission Granted
                    locationThis = location;
                }
            });
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode){
            case PERMISSION_FINE_LOCATION:
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    if(ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED){
                        fusedLocationProviderClient.getLastLocation().addOnSuccessListener(MainActivity.this, new OnSuccessListener<Location>() {
                            @Override
                            public void onSuccess(Location location) {
                                // Permission Granted
                                locationThis = location;
                            }
                        });
                    }
                } else {
                    Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT);
                    finish();
                }
                break;
        }
    }

    private void updateUI(Location location){
        if(location != null){
            this.tv_latitude.setText(String.valueOf(location.getLatitude()));
            this.tv_longitude.setText(String.valueOf(location.getLongitude()));
            date = new Date();
            this.tv_lastUpdate.setText(formatter.format(date));
            stringBuffer = stringBuffer.insert(0,tv_lastUpdate.getText() + " " + tv_latitude.getText() + " " + tv_longitude.getText() + "\n");
            this.tv_locations.setText(stringBuffer.toString());

        }
        else{
            this.tv_latitude.setText("Location not Detected");
            this.tv_longitude.setText("Location not Detected");
            Toast.makeText(getApplicationContext(), "GPS not detected", Toast.LENGTH_SHORT);

        }
    }



}




/*
package com.checkgpslocationservicesisenabled_android_examples.com;
import android.app.Activity;
import android.content.Context;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
public class MainActivity extends Activity { Button button; TextView textview; Context context; LocationManager locationManager ; boolean GpsStatus ; @Override protected void onCreate(Bundle savedInstanceState) { super.onCreate(savedInstanceState); setContentView(R.layout.activity_main); button = (Button)findViewById(R.id.button1); textview = (TextView)findViewById(R.id.textView1); context = getApplicationContext(); button.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { // TODO Auto-generated method stub CheckGpsStatus() ; if(GpsStatus == true) { textview.setText("Location Services Is Enabled"); }else { textview.setText("Location Services Is Disabled"); } } }); } public void CheckGpsStatus(){ locationManager = (LocationManager)context.getSystemService(Context.LOCATION_SERVICE); GpsStatus = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER); } }
 */
