package com.example.bluetoothdummy.models;

import android.bluetooth.BluetoothDevice;

public class BluetoothDeviceModel {
    private BluetoothDevice bluetoothDevice;
    private boolean isExpanded;

    public BluetoothDeviceModel(BluetoothDevice bluetoothDevice) {
        this.bluetoothDevice = bluetoothDevice;
    }

    public BluetoothDevice getBluetoothDevice() {
        return bluetoothDevice;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }

    public boolean isExpanded() {
        return isExpanded;
    }
}
