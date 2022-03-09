package com.example.gpstrack;

import static com.example.gpstrack.MainActivity.TAG;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.Locale;

/*
 * Class for the Login in the app
 */
public class LoginActivity extends AppCompatActivity {

    EditText edit_ID;
    Button btn_login;

    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;

    private boolean internetAvailable;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        this.edit_ID = findViewById(R.id.edit_id);
        this.btn_login = findViewById(R.id.btn_login);

        sharedPreferences = this.getSharedPreferences(Utils.LOGIN, MODE_PRIVATE);
        editor = sharedPreferences.edit();

        /*
         * Check the connection with the server and login.
         *          if the connection is not available, make the user known that the internet is not available.
         */
        btn_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ConnectivityManager connectivityManager = getSystemService(ConnectivityManager.class);
                Network currentNetwork = connectivityManager.getActiveNetwork();

                NetworkCapabilities caps = connectivityManager.getNetworkCapabilities(currentNetwork);

                if(caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)){
                    login(edit_ID.getText().toString().toUpperCase(Locale.ROOT).replaceAll("-", "").replaceAll(" ", ""));
                }
                else{
                    Toast.makeText(getApplicationContext(), Utils.ERROR_CODE.get(Utils.INTERNET_NOT_AVAILABLE), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /*
     * Login Method
     *
     * Make the user known of the Error of the input for login is empty or null
     *
     * When the input is not null or empty, check through the database if the input(Licence Plate number) exists in the database.
     *      When login is successful, finish the activity so that the user can go back to login without logging out (see MainActivity -> logout())
     *      Save the user name for further use so that the user only has to login once.
     *
     *      When login is unsuccessful, let the user know with a toast that login was not successful.
     *
     */
    private void login(String id) {
        if(id.equals(null) || id.equals("")){
            Toast.makeText(getApplicationContext(), Utils.ERROR_CODE.get(Utils.LOGIN_ERROR_CODE), Toast.LENGTH_SHORT).show();
            return;
        }
        //id = id.toUpperCase(Locale.ROOT).replaceAll("-", "").replaceAll(" ", "");

        DocumentReference docRef = FirebaseConnectivity.db.collection("fahrzeuge").document(id);
        docRef.get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {
                        editor.putBoolean(Utils.LOGIN_SUCCESSFUL, true);
                        editor.putString(Utils.ID, id);
                        editor.commit();

                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        editor.putBoolean(Utils.LOGIN_SUCCESSFUL, false);
                        Toast.makeText(getApplicationContext(), Utils.ERROR_CODE.get(Utils.LOGIN_ERROR_CODE), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getApplicationContext(), Utils.ERROR_CODE.get(Utils.LOGIN_ERROR_CODE), Toast.LENGTH_SHORT).show();
                }
            }
        });

    }



}