package com.example.bluetoothdummy.classes;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.animation.CycleInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static android.content.Context.INPUT_METHOD_SERVICE;
import static android.content.Context.MODE_PRIVATE;

public class UtilityClass {

    private Activity activity;

    public UtilityClass(Activity activity) {
        this.activity = activity;
    }

    public void putValueInSharedPreference(String key, String value) {
        SharedPreferences.Editor editor = activity.getSharedPreferences("userDetails", MODE_PRIVATE).edit();
        editor.putString(key, value);
        editor.apply();
        editor.commit();
    }

    public String getValueFromSharedPreference(String key) {
        SharedPreferences sharedPreferences = activity.getSharedPreferences("userDetails", MODE_PRIVATE);
        return sharedPreferences.getString(key, null);
    }

    public void clearSharedPreference() {
        SharedPreferences.Editor editor = activity.getSharedPreferences("userDetails", MODE_PRIVATE).edit();
        editor.clear().apply();
    }

    public int getOptionPosition(int key) {
        String optionPosition = getValueFromSharedPreference("optionPositionDevice_" + key);
        if (optionPosition != null)
            return Integer.valueOf(optionPosition);
        else
            return -1;
    }

    public void enableTILError(TextInputLayout view, String errorMsg){
        view.setErrorEnabled(true);
        view.setError(errorMsg);
        animateView(view);
    }

    public void disableTILError(TextInputLayout view){
        view.setErrorEnabled(false);
    }

    public void animateDialog(AlertDialog dialog) {
        dialog.getWindow()
                .getDecorView()
                .animate()
                .translationX(16f)
                .setInterpolator(new CycleInterpolator(7f));
    }

    public void animateView(View view) {
        view.animate()
                .translationX(16f)
                .setInterpolator(new CycleInterpolator(7f));
    }

    public boolean checkIsNullOrEmpty(String value) {
        if (value == null || value.isEmpty() || value.equals("")){
            return true;
        } else {
            return false;
        }
    }

    public boolean validateField(TextInputEditText textInputEditText, TextInputLayout textInputLayout, String msgTIL) {
        if (checkIsNullOrEmpty(textInputEditText.getText().toString().trim())) {
            if (msgTIL != null)
                enableTILError(textInputLayout, msgTIL);
            return true;
        } else {
            disableTILError(textInputLayout);
            return false;
        }
    }

    public void hideSoftKeyboard() {
        if(activity.getCurrentFocus()!=null) {
            InputMethodManager inputMethodManager = (InputMethodManager) activity.getSystemService(INPUT_METHOD_SERVICE);
            inputMethodManager.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), 0);
        }
    }

    public void showToast(String Message) {
        Toast.makeText(activity, Message, Toast.LENGTH_LONG).show();
    }
}
