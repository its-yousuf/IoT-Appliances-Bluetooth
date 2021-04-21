package com.example.bluetoothdummy.classes;

import android.app.Activity;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnKeyListener;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;

public class DecimalFilter implements TextWatcher {

    private int count= -1 ;
    private TextInputEditText input;
    private Activity activity;
    private Integer decimalPlaces;

    public DecimalFilter(Activity activity, TextInputEditText input, Integer decimalPlaces) {
        this.input = input;
        this.activity = activity;
        this.decimalPlaces = decimalPlaces;
    }

    public void afterTextChanged(Editable s) {

        if (s.length() > 0) {
            String str = input.getText().toString();
            input.setOnKeyListener(new OnKeyListener() {

                public boolean onKey(View v, int keyCode, KeyEvent event) {
                    if (keyCode == KeyEvent.KEYCODE_DEL) {
                        count--;
                        InputFilter[] fArray = new InputFilter[1];
                        fArray[0] = new InputFilter.LengthFilter(100);//Re sets the maxLength of edittext to 100.
                        input.setFilters(fArray);
                    }
                    if (count > decimalPlaces) {
                        String msg = "Only " + decimalPlaces + (decimalPlaces == 1 ? " place" : " places") + " allowed.";
                        Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show();
                    }
                    return false;
                }
            });

            char t = str.charAt(s.length() - 1);

            if (t == '.') {
                count = 0;
            }

            if (count >= 0) {
                if (count == decimalPlaces) {
                    InputFilter[] fArray = new InputFilter[1];
                    fArray[0] = new InputFilter.LengthFilter(s.length());
                    input.setFilters(fArray); // sets edittext's maxLength to number of digits now entered.

                }
                count++;
            }
        }

    }

    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
// TODO Auto-generated method stub
    }

    public void onTextChanged(CharSequence s, int start, int before, int count) {
// TODO Auto-generated method stub
    }

}
