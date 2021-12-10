package com.example.gpstrack;

import static com.example.gpstrack.MainActivity.TAG;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;

public class LoginActivity extends AppCompatActivity {

    EditText edit_ID;
    Button btn_login;

    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        this.edit_ID = findViewById(R.id.edit_id);
        this.btn_login = findViewById(R.id.btn_login);

        sharedPreferences = this.getSharedPreferences(Utils.LOGIN, MODE_PRIVATE);
        editor = sharedPreferences.edit();
        btn_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                login(edit_ID.getText().toString());
            }
        });

    }

    private void checkLogin(){
        if(sharedPreferences == null){
            sharedPreferences = this.getSharedPreferences(Utils.LOGIN, MODE_PRIVATE);
        }
        String id = sharedPreferences.getString(Utils.ID, "");

        if(id != null && !id.equals("")){
            login(id);
        }
    }

    private void login(String id) {
        if(id.equals(null)){
            Toast.makeText(getApplicationContext(), "ID is Empty", Toast.LENGTH_SHORT).show();
            return;
        }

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
                        Toast.makeText(getApplicationContext(), "ID is incorrect", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.d(TAG, "get failed with ", task.getException());
                }
            }
        });

        /*
        if (Utils.checkIdInDB(id)) {

        }
        else{

        }*/
    }



}