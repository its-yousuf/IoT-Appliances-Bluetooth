package com.example.bluetoothdummy.activities;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bluetoothdummy.R;
import com.example.bluetoothdummy.adapters.ApplianceRVAdapter;
import com.example.bluetoothdummy.models.ApplianceModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.util.ArrayList;
import java.util.List;

public class AppliancesActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "AppliancesActivity";
    private Activity activity;
    // Appliance UI
    private TextView toolbarTitleTV;
    private RecyclerView applianceRV;
    private ImageButton backIB, settingIB;
    // Data variables
    private List<ApplianceModel> applianceModelList;
    // Dialog variables
    private AlertDialog timeDialog;
    private TextView timeDialog_TitleTV;
    private ImageButton timeDialog_closeIB;
    private MaterialButton timeDialog_okBN, timeDialog_startBN, timeDialog_endBN;
    // Peek time variables
    private Integer start_hour = -1, end_hour = -1, start_minute = -1, end_minute = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appliances);

        bindUI();
    }

    private void bindUI() {
        activity = this;
        // Appliance UI
        toolbarTitleTV = findViewById(R.id.toolbarTitleTV);
        toolbarTitleTV.setText("Appliances");
        applianceRV = findViewById(R.id.applianceRV);
        applianceRV.setLayoutManager(new GridLayoutManager(activity, 2, LinearLayoutManager.VERTICAL, false));
        applianceRV.setHasFixedSize(true);
        backIB = findViewById(R.id.backIB);
        settingIB = findViewById(R.id.settingIB);

        bindListeners();
    }

    private void bindListeners() {
        backIB.setOnClickListener(this);
        settingIB.setOnClickListener(this);

        setUpApplianceList();
    }

    private void setUpApplianceList() {
        applianceModelList = new ArrayList<>();
        applianceModelList.add(new ApplianceModel(1, R.drawable.ic_bulb, "Device 1", 2, 1, 25, 41, 42, 61));
        applianceModelList.add(new ApplianceModel(2, R.drawable.ic_air_conditioner, "Device 2", 4, 3, 26, 43, 44, 62));
        applianceModelList.add(new ApplianceModel(3, R.drawable.ic_lamp, "Device 3", 6, 5, 27, 45, 46, 63));
        applianceModelList.add(new ApplianceModel(4, R.drawable.ic_refrigerator, "Device 4", 8, 7, 28, 47, 48, 64));
        applianceModelList.add(new ApplianceModel(5, R.drawable.ic_television, "Device 5", 11, 9, 29, 49, 50, 65));

        ApplianceRVAdapter adapter = new ApplianceRVAdapter(applianceModelList);
        applianceRV.setAdapter(adapter);
    }

    @Override
    public void onClick(View v) {
        if (v == backIB) {
            onBackPressed();
        } else if (v == settingIB) {
            showTimeDialog();
        } else if (timeDialog_closeIB != null && v == timeDialog_closeIB) {
            timeDialog.dismiss();
        } else if (timeDialog_startBN != null && v == timeDialog_startBN) {
            timePickerMethod("Select Start Time");
        } else if (timeDialog_endBN != null && v == timeDialog_endBN) {
            timePickerMethod("Select End Time");
        } else if (timeDialog_okBN != null && v == timeDialog_okBN) {
            validateTimeMethod();
        }
    }

    private void showTimeDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_enter_time, null);
        builder.setView(dialogView);

        bindTimeDialogControls(dialogView);

        timeDialog = builder.create();
        timeDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        timeDialog.setCanceledOnTouchOutside(false);
        timeDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        timeDialog.setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    timeDialog.dismiss();
                    return true;
                }
                return false;
            }
        });
        timeDialog.show();
    }

    private void bindTimeDialogControls(View view) {
        timeDialog_closeIB = view.findViewById(R.id.dialog_closeIB);
        timeDialog_okBN = view.findViewById(R.id.dialog_okBN);
        timeDialog_startBN = view.findViewById(R.id.dialog_startTimeBN);
        timeDialog_endBN = view.findViewById(R.id.dialog_endTimeBN);
        timeDialog_TitleTV = view.findViewById(R.id.dialog_TitleTV);

        timeDialog_TitleTV.setText("ENTER PEAK TIME");

        bindTimeDialogListeners();
    }

    private void bindTimeDialogListeners() {
        timeDialog_closeIB.setOnClickListener(this);
        timeDialog_okBN.setOnClickListener(this);
        timeDialog_startBN.setOnClickListener(this);
        timeDialog_endBN.setOnClickListener(this);

        bindPreviousValues();
    }

    private void bindPreviousValues() {
        if (getSharedPreferences("deviceDetails", MODE_PRIVATE).contains("peekTimeStartHour")) {
            Integer start_hour = getSharedPreferences("deviceDetails", MODE_PRIVATE).getInt("peekTimeStartHour", -1);
            Integer start_minute = getSharedPreferences("deviceDetails", MODE_PRIVATE).getInt("peekTimeStartMinute", -1);
            if (start_hour < 12 && start_hour >= 0) {
                timeDialog_startBN.setText("Start Time: " + String.format("%02d", start_hour) + ":" +
                        String.format("%02d", start_minute) + " AM");
            } else {
                timeDialog_startBN.setText("Start Time: " + String.format("%02d", start_hour - 12) + ":" +
                        String.format("%02d", start_minute) + " PM");
            }

            Integer end_hour = getSharedPreferences("deviceDetails", MODE_PRIVATE).getInt("peekTimeEndHour", -1);
            Integer end_minute = getSharedPreferences("deviceDetails", MODE_PRIVATE).getInt("peekTimeEndMinute", -1);
            if (end_hour < 12 && end_hour >= 0) {
                timeDialog_endBN.setText("End Time: " + String.format("%02d", end_hour) + ":" +
                        String.format("%02d", end_minute) + " AM");
            } else {
                timeDialog_endBN.setText("End Time: " + String.format("%02d", end_hour - 12) + ":" +
                        String.format("%02d", end_minute) + " PM");
            }
        }
    }

    private void timePickerMethod(String title) {
        MaterialTimePicker materialTimePicker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setTitleText(title)
                .build();
        materialTimePicker.show(getSupportFragmentManager(), "Time Picker");
        materialTimePicker.addOnPositiveButtonClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String time = null;
                if (materialTimePicker.getHour() < 12 && materialTimePicker.getHour() >= 0) {
                    time = String.format("%02d", materialTimePicker.getHour()) + ":" +
                            String.format("%02d", materialTimePicker.getMinute()) + " AM";
                } else {
                    time = String.format("%02d", materialTimePicker.getHour() - 12) + ":" +
                            String.format("%02d", materialTimePicker.getMinute()) + " PM";
                }
                if (title.equalsIgnoreCase("Select Start Time")) {
                    start_hour = materialTimePicker.getHour();
                    start_minute = materialTimePicker.getMinute();
                    timeDialog_startBN.setText("start time : " + time);
                } else if (title.equalsIgnoreCase("Select End Time")) {
                    end_hour = materialTimePicker.getHour();
                    end_minute = materialTimePicker.getMinute();
                    timeDialog_endBN.setText("end time : " + time);
                }
            }
        });
    }

    private void validateTimeMethod() {
        if (timeDialog_startBN.getText().toString().equalsIgnoreCase("Start time")) {
            Toast.makeText(activity, "Choose start time.", Toast.LENGTH_SHORT).show();
        } else if (timeDialog_endBN.getText().toString().equalsIgnoreCase("End time")) {
            Toast.makeText(activity, "Choose end time.", Toast.LENGTH_SHORT).show();
        } else {
            SharedPreferences.Editor editor = activity.getSharedPreferences("deviceDetails", MODE_PRIVATE).edit();
            editor.putInt("peekTimeStartHour", start_hour);
            editor.putInt("peekTimeStartMinute", start_minute);
            editor.putInt("peekTimeEndHour", end_hour);
            editor.putInt("peekTimeEndMinute", end_minute);
            editor.apply();
            editor.commit();
            Toast.makeText(activity, "Peak Time setting Changed.", Toast.LENGTH_SHORT).show();
            timeDialog.dismiss();
        }
    }
}