package com.example.bluetoothdummy.adapters;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bluetoothdummy.R;
import com.example.bluetoothdummy.activities.AppliancesActivity;
import com.example.bluetoothdummy.classes.SingleInstance;
import com.example.bluetoothdummy.models.BluetoothDeviceModel;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import br.com.simplepass.loadingbutton.customViews.CircularProgressButton;

public class BluetoothRVAdpater extends RecyclerView.Adapter<BluetoothRVAdpater.ItemBluetooth> {

    private List<BluetoothDeviceModel> bluetoothDeviceModelList;
    private Integer previousExpandedItemPosition;


    public BluetoothRVAdpater(List<BluetoothDeviceModel> bluetoothDeviceModelList) {
        this.bluetoothDeviceModelList = bluetoothDeviceModelList;
        previousExpandedItemPosition = -1;
    }

    @NonNull
    @Override
    public ItemBluetooth onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ItemBluetooth(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bluetooth, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ItemBluetooth holder, int position) {
        if (bluetoothDeviceModelList.get(position) != null) {
            holder.bind(bluetoothDeviceModelList.get(position));
        }
    }

    @Override
    public int getItemCount() {
        return bluetoothDeviceModelList.size();
    }

    @Override
    public long getItemId(int position) {
        return position;
    }
    

    public class ItemBluetooth extends RecyclerView.ViewHolder implements View.OnClickListener {

        private TextView deviceNameTV, deviceDescriptionTV;
        private CircularProgressButton connectBN;
        private LinearLayout expandLL;
        // Bluetooth variables
        private BluetoothSocket mBTSocket;
        private Boolean mIsBluetoothConnected;
        private BluetoothDevice mDevice;
        private UUID mDeviceUUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
        private boolean mConnectSuccessful = true;

        public ItemBluetooth(@NonNull View itemView) {
            super(itemView);
            deviceNameTV = itemView.findViewById(R.id.deviceNameTV);
            deviceDescriptionTV = itemView.findViewById(R.id.deviceDescriptionTV);
            connectBN = itemView.findViewById(R.id.connectBN);
            expandLL = itemView.findViewById(R.id.expandLL);
            mIsBluetoothConnected = false;
        }

        public void bind(BluetoothDeviceModel model) {
            mDevice = model.getBluetoothDevice();
            deviceNameTV.setText(model.getBluetoothDevice().getName());
            deviceDescriptionTV.setText(model.getBluetoothDevice().getAddress());
            expandLL.setVisibility(model.isExpanded() ? View.VISIBLE : View.GONE);
            connectBN.setOnClickListener(this);
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            if (v == connectBN) {
                connectBluetoothDevice();
            } else if (v == itemView) {
                if (previousExpandedItemPosition != -1 && previousExpandedItemPosition != getAdapterPosition() && bluetoothDeviceModelList.get(previousExpandedItemPosition).isExpanded()) {
                    BluetoothDeviceModel model = bluetoothDeviceModelList.get(previousExpandedItemPosition);
                    model.setExpanded(!model.isExpanded());
                    notifyItemChanged(previousExpandedItemPosition);
                }
                BluetoothDeviceModel model = bluetoothDeviceModelList.get(getAdapterPosition());
                model.setExpanded(!model.isExpanded());
                notifyItemChanged(getAdapterPosition());
                previousExpandedItemPosition = getAdapterPosition();
            }
        }

        private void connectBluetoothDevice() {
//            connectBN.startAnimation();
//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    connectBN.stopAnimation();
//                    connectBN.doneLoadingAnimation(android.R.color.white, BitmapFactory.decodeResource(itemView.getContext().getResources(), R.drawable.ic_done_white_48dp));
//                }
//            }, 3000);


            new AsyncTask<Void, Void, Void>() {
                @Override
                protected void onPreExecute() {
                    connectBN.saveInitialState();
                    connectBN.startAnimation();
                }

                @Override
                protected Void doInBackground(Void... devices) {

                    try {
                        if (mBTSocket == null || !mIsBluetoothConnected) {
                            mBTSocket = mDevice.createInsecureRfcommSocketToServiceRecord(mDeviceUUID);
                            BluetoothAdapter.getDefaultAdapter().cancelDiscovery();
                            mBTSocket.connect();
                            SingleInstance.mBTSocket = mBTSocket;
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                        mConnectSuccessful = false;
                    }
                    return null;
                }

                @SuppressLint("StaticFieldLeak")
                @Override
                protected void onPostExecute(Void result) {
                    super.onPostExecute(result);
                    if (!mConnectSuccessful) {
                        Toast.makeText(itemView.getContext(), "Could not connect to device. Make sure it is connected.", Toast.LENGTH_LONG).show();
                        connectBN.setDrawableBackground(itemView.getResources().getDrawable(R.drawable.shape_default));
                        connectBN.revertAnimation();
                    } else {
                        mIsBluetoothConnected = true;
                        connectBN.stopAnimation();
                        connectBN.doneLoadingAnimation(android.R.color.white, BitmapFactory.decodeResource(itemView.getContext().getResources(), R.drawable.ic_done_white_48dp));
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                itemView.getContext().startActivity(new Intent(itemView.getContext(), AppliancesActivity.class));
                            }
                        }, 500);
                    }
                }
            }.execute();
        }
    }
}
