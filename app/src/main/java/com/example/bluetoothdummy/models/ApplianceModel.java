package com.example.bluetoothdummy.models;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class ApplianceModel {
    private int applianceImage;
    private String applianceName;

    public ApplianceModel(int applianceImage, String applianceName) {
        this.applianceImage = applianceImage;
        this.applianceName = applianceName;
    }

    public int getApplianceImage() {
        return applianceImage;
    }

    public String getApplianceName() {
        return applianceName;
    }
}
