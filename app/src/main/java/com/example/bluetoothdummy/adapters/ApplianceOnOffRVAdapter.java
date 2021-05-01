package com.example.bluetoothdummy.adapters;

import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bluetoothdummy.R;
import com.example.bluetoothdummy.activities.ValuesActivity;
import com.example.bluetoothdummy.classes.SingleInstance;
import com.example.bluetoothdummy.classes.UtilityClass;
import com.example.bluetoothdummy.models.ApplianceModel;
import com.github.angads25.toggle.interfaces.OnToggledListener;
import com.github.angads25.toggle.model.ToggleableView;
import com.github.angads25.toggle.widget.LabeledSwitch;

import java.util.List;

public class ApplianceOnOffRVAdapter extends RecyclerView.Adapter<ApplianceOnOffRVAdapter.Item_Appliance_On_Off> {

    private static final String TAG = "ApplianceOnOffRVAdapter";
    private List<ApplianceModel> applianceModelList;
    private UtilityClass utilityClass;

    public ApplianceOnOffRVAdapter(List<ApplianceModel> applianceModelList, UtilityClass utilityClass) {
        this.applianceModelList = applianceModelList;
        this.utilityClass = utilityClass;
    }

    @NonNull
    @Override
    public Item_Appliance_On_Off onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Item_Appliance_On_Off(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_appliance_on_off, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Item_Appliance_On_Off holder, int position) {
        if (applianceModelList.get(position) != null)
            holder.bind(applianceModelList.get(position));
    }

    @Override
    public int getItemCount() {
        return applianceModelList.size();
    }

    public class Item_Appliance_On_Off extends RecyclerView.ViewHolder {

        private ImageView applianceImageIV;
        private TextView applianceNameTV;
        private LabeledSwitch applianceSW;

        public Item_Appliance_On_Off(@NonNull View itemView) {
            super(itemView);
            applianceImageIV = itemView.findViewById(R.id.applianceImageIV);
            applianceNameTV = itemView.findViewById(R.id.applianceNameTV);
            applianceSW = itemView.findViewById(R.id.applianceSW);
        }

        public void bind(ApplianceModel model) {
            Glide.with(itemView.getContext()).load(model.getApplianceImage()).into(applianceImageIV);
            applianceNameTV.setText(model.getApplianceName());
            String value = utilityClass.getValueFromSharedPreference(model.getApplianceName());
            if (value != null) {
                if (value.equalsIgnoreCase("off"))
                    applianceSW.setOn(false);
                else if (value.equalsIgnoreCase("on"))
                    applianceSW.setOn(true);
            }
            applianceSW.setOnToggledListener(new OnToggledListener() {
                @Override
                public void onSwitched(ToggleableView toggleableView, boolean isOn) {
                    if (isOn) {
                        sendData(92);
                        sendData(model.getIdentifier_on());
                        utilityClass.putValueInSharedPreference(model.getApplianceName(), "on");
                    } else {
                        sendData(51);
                        sendData(model.getIdentifier_off());
                        utilityClass.putValueInSharedPreference(model.getApplianceName(), "off");
                    }
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException e) {
                        Log.e(TAG, "onSwitched: Exception: " + e);
                    }
                }
            });
        }

        private void sendData(int data) {
            try {
                SingleInstance.mBTSocket.getOutputStream().write(data);
            } catch (Exception e) {
                Log.e(TAG, "sendData: " + e);
            }
        }
    }
}
