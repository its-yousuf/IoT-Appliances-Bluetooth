package com.example.bluetoothdummy.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import com.example.bluetoothdummy.R;
import com.example.bluetoothdummy.adapters.ApplianceOnOffRVAdapter;
import com.example.bluetoothdummy.adapters.ApplianceRVAdapter;
import com.example.bluetoothdummy.classes.UtilityClass;
import com.example.bluetoothdummy.models.ApplianceModel;

import java.util.ArrayList;
import java.util.List;

public class PeekTimeActivity extends AppCompatActivity implements View.OnClickListener {

    private Activity activity;
    private UtilityClass utilityClass;
    // Peek Time UI
    private TextView toolbarTitleTV;
    private RecyclerView applianceRV;
    private ImageButton backIB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_peek_time);

        bindUI();
    }


    private void bindUI() {
        activity = this;
        utilityClass = new UtilityClass(activity);
        // Appliance UI
        toolbarTitleTV = findViewById(R.id.toolbarTitleTV);
        toolbarTitleTV.setText("Peek Time");
        applianceRV = findViewById(R.id.applianceRV);
        applianceRV.setLayoutManager(new LinearLayoutManager(this));
        applianceRV.setHasFixedSize(true);
        backIB = findViewById(R.id.backIB);

        bindListeners();
    }

    private void bindListeners() {
        backIB.setOnClickListener(this);

        setUpApplianceList();
    }

    private void setUpApplianceList() {
        List<ApplianceModel> applianceModelList = new ArrayList<>();
        Integer position = utilityClass.getOptionPosition(1);
        if (position == 2) {
            applianceModelList.add(new ApplianceModel(1, R.drawable.ic_bulb, "Bulb", 2, 1, 25, 41, 42, 61));
        }
        position = utilityClass.getOptionPosition(2);
        if (position == 2) {
            applianceModelList.add(new ApplianceModel(2, R.drawable.ic_air_conditioner, "Air Conditioner", 4, 3, 26, 43, 44, 62));
        }
        position = utilityClass.getOptionPosition(3);
        if (position == 2) {
            applianceModelList.add(new ApplianceModel(3, R.drawable.ic_lamp, "Lamp", 6, 5, 27, 45, 46, 63));
        }
        position = utilityClass.getOptionPosition(4);
        if (position == 2) {
            applianceModelList.add(new ApplianceModel(4, R.drawable.ic_refrigerator, "Refrigerator", 8, 7, 28, 47, 48, 64));
        }
        position = utilityClass.getOptionPosition(5);
        if (position == 2) {
            applianceModelList.add(new ApplianceModel(5, R.drawable.ic_television, "Television", 11, 9, 29, 49, 50, 65));
        }
        ApplianceOnOffRVAdapter adapter = new ApplianceOnOffRVAdapter(applianceModelList, utilityClass);
        applianceRV.setAdapter(adapter);
    }

    @Override
    public void onClick(View v) {
        if (v == backIB) {
            onBackPressed();
        }
    }
}