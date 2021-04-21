package com.example.bluetoothdummy.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import com.example.bluetoothdummy.R;
import com.example.bluetoothdummy.adapters.ApplianceRVAdapter;
import com.example.bluetoothdummy.models.ApplianceModel;

import java.util.ArrayList;
import java.util.List;

public class AppliancesActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "AppliancesActivity";
    private Activity activity;
    // Appliance UI
    private TextView toolbarTitleTV;
    private RecyclerView applianceRV;
    private ImageButton backIB;
    // Data variables
    private List<ApplianceModel> applianceModelList;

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

        bindListeners();
    }

    private void bindListeners() {
        backIB.setOnClickListener(this);

        setUpApplianceList();
    }

    private void setUpApplianceList() {
        applianceModelList = new ArrayList<>();
        applianceModelList.add(new ApplianceModel(0, R.drawable.ic_bulb, "Bulb", 2, 1, 8, 13, 14));
        applianceModelList.add(new ApplianceModel(1, R.drawable.ic_air_conditioner, "Air Conditioner", 4, 3, 9, 15, 16));
        applianceModelList.add(new ApplianceModel(2, R.drawable.ic_lamp, "Lamp", 6, 5, 12, 17, 18));
//        applianceModelList.add(new ApplianceModel(R.drawable.ic_refrigerator, "Refrigerator"));
//        applianceModelList.add(new ApplianceModel(R.drawable.ic_television, "Television"));

        ApplianceRVAdapter adapter = new ApplianceRVAdapter(applianceModelList);
        applianceRV.setAdapter(adapter);
    }

    @Override
    public void onClick(View v) {
        if (v == backIB) {
            onBackPressed();
        }
    }
}