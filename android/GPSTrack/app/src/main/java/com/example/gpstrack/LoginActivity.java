package com.example.gpstrack;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class LoginActivity extends AppCompatActivity {

    EditText edit_ID;
    Button btn_login;

    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;

    private final String ID = "ID";
    private final String LOGIN = "LOGIN";
    // TO REMOVE
    private final String ID_Pass = "1234";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        this.edit_ID = findViewById(R.id.edit_id);
        this.btn_login = findViewById(R.id.btn_login);

        sharedPreferences = this.getSharedPreferences(LOGIN, MODE_PRIVATE);
        editor = sharedPreferences.edit();
        checkLogin();

        btn_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                login(edit_ID.getText().toString());
            }
        });

    }

    private void checkLogin(){
        if(sharedPreferences == null){
            sharedPreferences = this.getSharedPreferences(LOGIN, MODE_PRIVATE);
        }
        String id = sharedPreferences.getString(ID, "");

        if(id != null && !id.equals("")){
            login(id);
        }



    }

    private void login(String id) {
        if(id.equals(null)){
            Toast.makeText(getApplicationContext(), "ID is Empty", Toast.LENGTH_SHORT).show();
            return;
        }
        /*
         * Check in Database of the given ID is available
         * Return true if ID is correct
         * Return false if incorrect
         */

        if (idInDB(id)) {
            editor.putString("ID", id);
            editor.commit();
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("ID", id);
            startActivity(intent);
            finish();
        }
        else{
            Toast.makeText(getApplicationContext(), "ID is incorrect", Toast.LENGTH_SHORT).show();
        }



    }
    /*
     * TO DO
     *
     * Check in the database with all the registered Vehicles
     * Return true if it is correct
     * Return false if not
     *
     */
    private boolean idInDB(String id){

        // ADD CODE HERE


        // TO REMOVE
        if(id.equals(ID_Pass)){
            return true;
        }
        return false;
    }

}