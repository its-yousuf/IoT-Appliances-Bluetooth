package com.example.bluetoothdummy.adapters;

import android.content.Intent;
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
import com.example.bluetoothdummy.models.ApplianceModel;
import com.example.bluetoothdummy.models.ValueModel;

import java.util.List;

public class ApplianceRVAdapter extends RecyclerView.Adapter<ApplianceRVAdapter.ItemAppliance> {

    private List<ApplianceModel> applianceModelList;

    public ApplianceRVAdapter(List<ApplianceModel> applianceModelList) {
        this.applianceModelList = applianceModelList;
    }

    @NonNull
    @Override
    public ItemAppliance onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ItemAppliance(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_appliance, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ItemAppliance holder, int position) {
        if (applianceModelList.get(position) != null) {
            holder.bind(applianceModelList.get(position));
        }
    }

    @Override
    public int getItemCount() {
        return applianceModelList.size();
    }

    public class ItemAppliance extends RecyclerView.ViewHolder implements View.OnClickListener {

        private ImageView applianceImageIV;
        private TextView applianceNameTV;
        private ApplianceModel applianceModel;

        public ItemAppliance(@NonNull View itemView) {
            super(itemView);
            applianceImageIV = itemView.findViewById(R.id.applianceImageIV);
            applianceNameTV = itemView.findViewById(R.id.applianceNameTV);
        }

        public void bind(ApplianceModel model) {
            applianceModel = model;
            Glide.with(itemView.getContext()).load(model.getApplianceImage()).into(applianceImageIV);
            applianceNameTV.setText(model.getApplianceName());
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            if (v == itemView) {
                Intent intent = new Intent(itemView.getContext(), ValuesActivity.class);
                intent.putExtra("applianceName", applianceModel.getApplianceName());
                itemView.getContext().startActivity(intent);
            }
        }
    }

}
