package com.example.bluetoothdummy.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;

import com.example.bluetoothdummy.R;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        checkIfSerialNumberExist();
    }

    private void checkIfSerialNumberExist() {
        SharedPreferences sharedPreferences = getSharedPreferences("deviceDetails", MODE_PRIVATE);
        String serialNumber = sharedPreferences.getString("serialNumber", null);
        Class activity;
        if (serialNumber != null) {
            activity = BluetoothActivity.class;
        } else {
            activity = LoginActivity.class;
        }
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                startActivity(new Intent(SplashActivity.this, activity));
            }
        }, 3000);
    }
}