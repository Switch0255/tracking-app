package com.example.tutorial;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    Button btn_start, btn_stop;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btn_start = findViewById(R.id.button_start);
        btn_stop = findViewById(R.id.button_stop);

    }


    @Override
    public void onClick(View view) {
        if(view == btn_start){

        }
        else if (view == btn_stop){

        }
    }
}