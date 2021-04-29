package com.example.bluetoothdummy.adapters;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bluetoothdummy.R;
import com.example.bluetoothdummy.classes.SingleInstance;
import com.example.bluetoothdummy.models.ApplianceModel;
import com.github.angads25.toggle.interfaces.OnToggledListener;
import com.github.angads25.toggle.model.ToggleableView;
import com.github.angads25.toggle.widget.LabeledSwitch;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.List;

public class ApplianceCheckRVAdapter extends RecyclerView.Adapter<ApplianceCheckRVAdapter.Item_Appliance_Check> {

    private static final String TAG = "ApplianceOnOffRVAdapter";
    private List<ApplianceModel> applianceModelList;

    public ApplianceCheckRVAdapter(List<ApplianceModel> applianceModelList) {
        this.applianceModelList = applianceModelList;
    }

    @NonNull
    @Override
    public Item_Appliance_Check onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Item_Appliance_Check(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_appliance_check, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Item_Appliance_Check holder, int position) {
        if (applianceModelList.get(position) != null)
            holder.bind(applianceModelList.get(position));
    }

    @Override
    public int getItemCount() {
        return applianceModelList.size();
    }

    public class Item_Appliance_Check extends RecyclerView.ViewHolder {

        private ImageView applianceImageIV;
        private TextView applianceNameTV;
        private MaterialCheckBox applianceCB;

        public Item_Appliance_Check(@NonNull View itemView) {
            super(itemView);
            applianceImageIV = itemView.findViewById(R.id.applianceImageIV);
            applianceNameTV = itemView.findViewById(R.id.applianceNameTV);
            applianceCB = itemView.findViewById(R.id.applianceCB);
        }

        public void bind(ApplianceModel model) {
            Glide.with(itemView.getContext()).load(model.getApplianceImage()).into(applianceImageIV);
            applianceNameTV.setText(model.getApplianceName());
        }
    }
}
