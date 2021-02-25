package com.example.bluetoothdummy.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bluetoothdummy.R;
import com.example.bluetoothdummy.models.ValueModel;

import java.util.List;

public class ValuesRVAdapter extends RecyclerView.Adapter<ValuesRVAdapter.ItemValue> {

    private List<ValueModel> valueModelList;
    private ValueModel[] valueModelsArray;
    private int approach;

    public ValuesRVAdapter(List<ValueModel> valueModelList) {
        this.valueModelList = valueModelList;
        approach = 1;
    }

    public ValuesRVAdapter(ValueModel[] valueModelsArray) {
        this.valueModelsArray = valueModelsArray;
        approach = 2;
    }

    @NonNull
    @Override
    public ItemValue onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ItemValue(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_value, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ItemValue holder, int position) {
//        if (valueModelList.get(position) != null) {
            if (approach == 1) {
                holder.bind(valueModelList.get(position));
            } else if (approach == 2) {
                holder.bind(valueModelsArray[position]);
            }
//        }
    }

    @Override
    public int getItemCount() {
        if (approach == 1) {
            return valueModelList.size();
        } else if (approach == 2){
            return valueModelsArray.length;
        }
        return 0;
    }

    public class ItemValue extends RecyclerView.ViewHolder {

        private TextView headingTV, valueTV, unitTV;

        public ItemValue(@NonNull View itemView) {
            super(itemView);
            headingTV = itemView.findViewById(R.id.headingTV);
            valueTV = itemView.findViewById(R.id.valueTV);
            unitTV = itemView.findViewById(R.id.unitTV);
        }

        public void bind(ValueModel model) {
            headingTV.setText(model.getHeadingUnitModel().getHeading());
            valueTV.setText(model.getValue());
            unitTV.setText(model.getHeadingUnitModel().getUnit());
        }
    }
}
