package com.example.bluetoothdummy.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bluetoothdummy.R;
import com.example.bluetoothdummy.classes.UtilityClass;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import br.com.simplepass.loadingbutton.customViews.CircularProgressButton;

public class LoginActivity extends AppCompatActivity {

    private Activity activity;
    private UtilityClass utilityClass;
    // Login UI
    private TextInputLayout serialNumberTIL;
    private TextInputEditText serialNumberTIET;
    private CircularProgressButton loginBN;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        bindUI();
    }

    private void bindUI() {
        activity = this;
        utilityClass = new UtilityClass(activity);
        // Login UI
        serialNumberTIL = findViewById(R.id.serialNumberTIL);
        serialNumberTIET = findViewById(R.id.serialNumberTIET);
        loginBN = findViewById(R.id.loginBN);

        setUpTIET_TextWatcher();
    }


    private void setUpTIET_TextWatcher() {
        serialNumberTIET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                utilityClass.validateField(serialNumberTIET, serialNumberTIL, null);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        bindListeners();
    }

    private void bindListeners() {
        loginBN.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String inputSerialNumber = serialNumberTIET.getText().toString().trim();
                if (utilityClass.checkIsNullOrEmpty(inputSerialNumber)) {
                    utilityClass.enableTILError(serialNumberTIL, "Can not be empty");
                } else {
                    loginBN.saveInitialState();
                    loginBN.startAnimation();
                    Boolean check;
                    if (inputSerialNumber.equals("6226#&FK89")) {
                        SharedPreferences.Editor editor = activity.getSharedPreferences("deviceDetails", MODE_PRIVATE).edit();
                        editor.putString("serialNumber", "6226#&FK89");
                        editor.apply();
                        editor.commit();
                        check = true;
                      } else {
                        check = false;
                    }
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (check) {
                                loginBN.stopAnimation();
                                loginBN.doneLoadingAnimation(android.R.color.white, BitmapFactory.decodeResource(activity.getResources(), R.drawable.ic_done_white_48dp));
                                new Handler().postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        startActivity(new Intent(activity, BluetoothActivity.class));
                                    }
                                }, 300);
                            } else {
                                utilityClass.enableTILError(serialNumberTIL, "Invalid Serial Number");
                                Toast.makeText(activity, "Invalid Serial Number", Toast.LENGTH_SHORT).show();
                                loginBN.setDrawableBackground(activity.getResources().getDrawable(R.drawable.shape_default));
                                loginBN.revertAnimation();
                            }
                        }
                    }, 3000);

                }
            }
        });
    }

}