package com.example.bluetoothdummy.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bluetoothdummy.R;
import com.example.bluetoothdummy.adapters.BluetoothRVAdpater;
import com.example.bluetoothdummy.models.BluetoothDeviceModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class BluetoothActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "BluetoothActivity";
    private Activity activity;
    // Bluetooth UI
    private TextView toolbarTitleTV;
    private RecyclerView bluetoothRV;
    private ImageButton powerIB;
    // Bluetooth variables
    private BluetoothAdapter mBTAdapter;
    private static final int BT_ENABLE_REQUEST = 10; // This is the code we use for BT Enable
    private static final int SETTINGS = 20;
    private UUID mDeviceUUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private int mBufferSize = 50000; //Default
    public static final String DEVICE_EXTRA = "com.example.anysensormonitoring.SOCKET";
    public static final String DEVICE_UUID = "com.example.anysensormonitoring.uuid";
    public static final String BUFFER_SIZE = "com.example.anysensormonitoring.buffersize";
    private List<BluetoothDeviceModel> bluetoothDeviceList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bluetooth);

        bindUI();
    }


    private void bindUI() {
        activity = this;
        // Bluetooth variables
        mBTAdapter = BluetoothAdapter.getDefaultAdapter();

        // Bluetooth UI
        toolbarTitleTV = findViewById(R.id.toolbarTitleTV);
        toolbarTitleTV.setText("Devices");
        bluetoothRV = findViewById(R.id.bluetoothRV);
        bluetoothRV.setLayoutManager(new LinearLayoutManager(activity));
        bluetoothRV.setHasFixedSize(true);
        powerIB = findViewById(R.id.powerIB);

        bindListeners();
    }

    private void bindListeners() {
        powerIB.setOnClickListener(this);

//        setUpBluetoothList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mBTAdapter == null) {
            Toast.makeText(getApplicationContext(), "Bluetooth not found", Toast.LENGTH_SHORT).show();
        } else if (!mBTAdapter.isEnabled()) {
            Intent enableBT = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBT, BT_ENABLE_REQUEST);
        } else {
            new SearchDevices().execute();
        }
    }

//    private void setUpBluetoothList() {
//        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
//        adapter.startDiscovery();
//        bluetoothDeviceList = new ArrayList<>();
//        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
//        registerReceiver(mReceiver, filter);
//    }
//
//    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
//        public void onReceive(Context context, Intent intent) {
//            String action = intent.getAction();
//            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
//                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
//                bluetoothDeviceList.add(new BluetoothDeviceModel(device));
//                Log.i("BT", device.getName() + "\n" + device.getAddress());
//                bluetoothRV.setAdapter(new BluetoothRVAdpater(bluetoothDeviceList));
//            }
//        }
//    };

    @Override
    public void onClick(View v) {
        if (v == powerIB) {
            finishAffinity();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case BT_ENABLE_REQUEST:
                if (resultCode == RESULT_OK) {
                    msg("Bluetooth Enabled successfully");
                    new SearchDevices().execute();
                } else {
                    msg("Bluetooth couldn't be enabled");
                }
                break;
//            case SETTINGS: //If the settings have been updated
//                SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
//                String uuid = prefs.getString("prefUuid", "Null");
//                mDeviceUUID = UUID.fromString(uuid);
//                Log.d(TAG, "UUID: " + uuid);
//                String bufSize = prefs.getString("prefTextBuffer", "Null");
//                mBufferSize = Integer.parseInt(bufSize);
//
//                String orientation = prefs.getString("prefOrientation", "Null");
//                Log.d(TAG, "Orientation: " + orientation);
//                if (orientation.equals("Landscape")) {
//                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
//                } else if (orientation.equals("Portrait")) {
//                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
//                } else if (orientation.equals("Auto")) {
//                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR);
//                }
//                break;
//            default:
//                break;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void msg(String str) {
        Toast.makeText(getApplicationContext(), str, Toast.LENGTH_SHORT).show();
    }

    private class SearchDevices extends AsyncTask<Void, Void, List<BluetoothDeviceModel>> {

        @Override
        protected List<BluetoothDeviceModel> doInBackground(Void... params) {
            Set<BluetoothDevice> pairedDevices = mBTAdapter.getBondedDevices();
            List<BluetoothDeviceModel> listDevices = new ArrayList<>();
            for (BluetoothDevice device : pairedDevices) {
                listDevices.add(new BluetoothDeviceModel(device));
            }
            return listDevices;

        }

        @Override
        protected void onPostExecute(List<BluetoothDeviceModel> listDevices) {
            super.onPostExecute(listDevices);
            if (listDevices.size() > 0) {
                BluetoothRVAdpater adapter = new BluetoothRVAdpater(listDevices);
                bluetoothRV.setAdapter(adapter);
            } else {
                msg("No paired devices found, please pair your serial BT device and try again");
            }
        }

    }


}