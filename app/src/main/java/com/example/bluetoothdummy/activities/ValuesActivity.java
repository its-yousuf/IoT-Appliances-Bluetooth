package com.example.bluetoothdummy.activities;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bluetoothdummy.R;
import com.example.bluetoothdummy.adapters.ApplianceCheckRVAdapter;
import com.example.bluetoothdummy.adapters.ValuesRVAdapter;
import com.example.bluetoothdummy.classes.DecimalFilter;
import com.example.bluetoothdummy.classes.PeekTimeService;
import com.example.bluetoothdummy.classes.SingleInstance;
import com.example.bluetoothdummy.classes.UtilityClass;
import com.example.bluetoothdummy.models.ApplianceModel;
import com.example.bluetoothdummy.models.EstimationModel;
import com.example.bluetoothdummy.models.HeadingUnitModel;
import com.example.bluetoothdummy.models.ValueModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import static com.example.bluetoothdummy.classes.GlobalVariables.optionPosition;

public class ValuesActivity extends AppCompatActivity implements View.OnClickListener, View.OnFocusChangeListener {

    private static final String TAG = "ValuesActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // Appliance UI
    private MaterialButton commonBN, resetBN;
    private TextView toolbarTitleTV;
    private RecyclerView valueRV;
    private ImageButton backIB;
    private TextInputLayout optionTIL;
    private AutoCompleteTextView optionACTV;
    // Data variables
    private static final int IDENTIFIER_COMBINED_UNITS_1_2_3 = 21;
    private static final int IDENTIFIER_COMBINED_UNITS_1_2 = 22;
    private static final int IDENTIFIER_COMBINED_UNITS_1_3 = 23;
    private static final int IDENTIFIER_COMBINED_UNITS_2_3 = 24;
    private static final int IDENTIFIER_RESET = 111;
    private List<Integer> id_List;
    private List<String> optionsList;
    private List<ValueModel> valueModelList;
    private ValueModel[] valueModelsArray;
    private List<EstimationModel> estimationModelList;
    private Thread dataReadingThread;
    private List<HeadingUnitModel> headingUnitModelList;
    private ApplianceModel applianceModel;
    private String previousVoltageValue = "", previousCurrentValue  = "", previousPowerValue = "", previousEnergyValue = "",
            previousFrequencyValue = "", previousPfValue = "", previousTimeValue = "";
    private Boolean isVoltageValueGiven, isCurrentValueGiven, isPowerValueGiven, isEnergyValueGiven,
            isFrequencyValueGiven, isPfValueGiven, isTimeValueGiven, isDecimalDialog;
    private double actual_unit = -1, total_units_per_day = -1;
    private boolean isDialogCreated = false;
    private int start_hour = -1, end_hour = -1;
    // Service variables
    private PendingIntent pendingIntent;
    private AlarmManager alarmManager;
    // Dialog variables
    private AlertDialog amountDialog, timeDialog, applianceDialog;
    private TextView dialog_TitleTV;
    private TextInputLayout dialog_amountTIL;
    private TextInputEditText dialog_amountTIET;
    private ImageButton dialog_closeIB, timeDialog_closeIB, applianceDialog_closeIB;
    private MaterialButton dialog_okBN, timeDialog_okBN, timeDialog_startBN, timeDialog_endBN, applianceDialog_okBN;
    private RecyclerView applianceDialog_applianceRV;
    // Handler Variable
    private Handler dialogHandler;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_values);

        getValuesOnCreate();
    }

    private void getValuesOnCreate() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            applianceModel = (ApplianceModel) bundle.getSerializable("applianceModel");
        }

        bindUI();
    }

    private void bindUI() {
        activity = this;
        utilityClass = new UtilityClass(activity);
        // Appliance UI
        commonBN = findViewById(R.id.turnOnBN);
        resetBN = findViewById(R.id.resetBN);
        toolbarTitleTV = findViewById(R.id.toolbarTitleTV);
        toolbarTitleTV.setText(applianceModel.getApplianceName());
        optionTIL = findViewById(R.id.optionsTIL);
        optionACTV = findViewById(R.id.optionACTV);
        optionACTV.setInputType(InputType.TYPE_NULL);
        valueRV = findViewById(R.id.applianceRV);
        valueRV.setLayoutManager(new GridLayoutManager(activity, 2, LinearLayoutManager.VERTICAL, false));
        valueRV.setHasFixedSize(true);
        backIB = findViewById(R.id.backIB);

        bindListeners();
    }

    private void bindListeners() {
        backIB.setOnClickListener(this);
        resetBN.setOnClickListener(this);
        commonBN.setOnClickListener(this);
        optionACTV.setOnFocusChangeListener(this);
        optionACTV.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (dialogHandler != null) {
                    Log.e(TAG, "onItemClick: removing handler");
                    dialogHandler.removeCallbacksAndMessages(null);
                }
                if (optionPosition == -1) {
                    methodOptionSelection(position);
                } else {
                    showConfirmationDialog(position);
                }

            }
        });

        setUpOptionDropdownMenu();
    }

    private void methodOptionSelection(int position) {
        optionPosition = position;
        commonBN.setText("");
        if (position == 0) {
            showCheckApplianceDialog();
        } else if (position == 1) {
            showAlertDialog("Enter Units / Month", "Unit", true, 1);
        } else if (position == 2) {
            createService();
        } else if (position == 3) {
            showTimeDialog();
        }
    }

    private void showConfirmationDialog(int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("CONFIRMATION");
        builder.setMessage("Are you sure you want to choose '" + optionsList.get(position) + "' option?");
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                methodOptionSelection(position);
                dialog.dismiss();
            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void showCheckApplianceDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_appliances_check, null);
        builder.setView(dialogView);

        bindApplianceDialogControls(dialogView);

        applianceDialog = builder.create();
        applianceDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        applianceDialog.setCanceledOnTouchOutside(false);
        applianceDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        applianceDialog.setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    setDropDownSelection();
                    applianceDialog.dismiss();
                    return true;
                }
                return false;
            }
        });
        applianceDialog.show();
    }

    private void bindApplianceDialogControls(View view) {
        applianceDialog_closeIB = view.findViewById(R.id.dialog_closeIB);
        applianceDialog_okBN = view.findViewById(R.id.dialog_okBN);
        applianceDialog_applianceRV = view.findViewById(R.id.dialog_applianceRV);
        applianceDialog_applianceRV.setHasFixedSize(true);
        applianceDialog_applianceRV.setLayoutManager(new LinearLayoutManager(this));

        List<ApplianceModel> applianceModelList = new ArrayList<>();
        applianceModelList.add(new ApplianceModel(1, R.drawable.ic_bulb, "Device 1", 2, 1, 25, 41, 42, 61));
        applianceModelList.add(new ApplianceModel(2, R.drawable.ic_air_conditioner, "Device 2", 4, 3, 26, 43, 44, 62));
        applianceModelList.add(new ApplianceModel(3, R.drawable.ic_lamp, "Device 3", 6, 5, 27, 45, 46, 63));

        ApplianceCheckRVAdapter adapter = new ApplianceCheckRVAdapter(applianceModelList);
        applianceDialog_applianceRV.setAdapter(adapter);

        bindApplianceDialogListeners();
    }

    private void bindApplianceDialogListeners() {
        applianceDialog_closeIB.setOnClickListener(this);
        applianceDialog_okBN.setOnClickListener(this);
    }

    private void showAlertDialog(String title, String hint, Boolean isDecimalValue, Integer decimalPlaces) {
        isDecimalDialog = isDecimalValue;
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_enter_amount, null);
        builder.setView(dialogView);

        bindDialogControls(dialogView, title, hint, decimalPlaces);

        amountDialog = builder.create();
        amountDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        amountDialog.setCanceledOnTouchOutside(false);
        amountDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        amountDialog.setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    setDropDownSelection();
                    amountDialog.dismiss();
                    return true;
                }
                return false;
            }
        });
        amountDialog.show();
    }

    private void bindDialogControls(View view, String title, String hint, Integer decimalPlaces) {
        dialog_TitleTV = view.findViewById(R.id.dialog_TitleTV);
        dialog_amountTIL = view.findViewById(R.id.dialog_amountTIL);
        dialog_amountTIET = view.findViewById(R.id.dialog_amountTIET);
        dialog_closeIB = view.findViewById(R.id.dialog_closeIB);
        dialog_okBN = view.findViewById(R.id.dialog_okBN);

        dialog_TitleTV.setText(title);
        dialog_amountTIL.setHint(hint);
        if (isDecimalDialog) {
            dialog_amountTIET.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            dialog_amountTIET.addTextChangedListener(new DecimalFilter(activity, dialog_amountTIET, decimalPlaces));
        } else {
//            dialog_amountTIL.setPrefixText("Rs. ");
            dialog_amountTIET.setInputType(InputType.TYPE_CLASS_NUMBER);
            setUpDialogTIET_TextWatcher();
        }

        bindDialogListeners();
    }

    private void bindDialogListeners() {
        dialog_closeIB.setOnClickListener(this);
        dialog_okBN.setOnClickListener(this);
    }

    private void setUpDialogTIET_TextWatcher() {
        dialog_amountTIET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                utilityClass.validateField(dialog_amountTIET, dialog_amountTIL, null);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void createService() {
        Intent intent = new Intent(this, PeekTimeService.class);
        pendingIntent = PendingIntent.getBroadcast(this, 0, intent, 0);
        alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        Integer start_hour = getSharedPreferences("deviceDetails", MODE_PRIVATE).getInt("peekTimeStartHour", -1);
        Integer start_minute = getSharedPreferences("deviceDetails", MODE_PRIVATE).getInt("peekTimeStartMinute", -1);
        Log.e(TAG, "createService: " + start_hour + " : " + start_minute );
        String starTime = null;
        if (start_hour == -1) {
            starTime = "06:00 PM";
            start_hour = 18;
            start_minute = 0;
        } else {
            if (start_hour < 12 && start_hour >= 0) {
                starTime = String.format("%02d", start_hour) + ":" +
                        String.format("%02d", start_minute) + " AM";
            } else {
                starTime = String.format("%02d", start_hour - 12) + ":" +
                        String.format("%02d", start_minute) +  " PM";
            }
        }
        Calendar alarmStartTime = Calendar.getInstance();
        Calendar now = Calendar.getInstance();
        alarmStartTime.set(Calendar.HOUR_OF_DAY, start_hour);
        alarmStartTime.set(Calendar.MINUTE, start_minute);
        alarmStartTime.set(Calendar.SECOND, 0);
        if (now.after(alarmStartTime)) {
            alarmStartTime.add(Calendar.DATE, 1);
            Log.e(TAG,"Adding a day");
        }
        alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, alarmStartTime.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pendingIntent);
        Toast.makeText(activity, "Peak time reminder for " + starTime + " created.", Toast.LENGTH_SHORT).show();
        checkForCombinedUnitOption();
        sendData(applianceModel.getIdentifier_unit_peak());
        commonBN.setText(R.string.text_list);
        commonBN.setVisibility(View.VISIBLE);
        resetBN.setVisibility(View.VISIBLE);
        showData();
    }

    private void showTimeDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_enter_time, null);
        builder.setView(dialogView);

        bindTimeDialogControls(dialogView);

        timeDialog = builder.create();
        timeDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        timeDialog.setCanceledOnTouchOutside(false);
        timeDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        timeDialog.setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    setDropDownSelection();
                    timeDialog.dismiss();
                    return true;
                }
                return false;
            }
        });
        timeDialog.show();
    }

    private void bindTimeDialogControls(View view) {
        timeDialog_closeIB = view.findViewById(R.id.dialog_closeIB);
        timeDialog_okBN = view.findViewById(R.id.dialog_okBN);
        timeDialog_startBN = view.findViewById(R.id.dialog_startTimeBN);
        timeDialog_endBN = view.findViewById(R.id.dialog_endTimeBN);

        bindTimeDialogListeners();
    }

    private void bindTimeDialogListeners() {
        timeDialog_closeIB.setOnClickListener(this);
        timeDialog_okBN.setOnClickListener(this);
        timeDialog_startBN.setOnClickListener(this);
        timeDialog_endBN.setOnClickListener(this);
    }

    private void setUpOptionDropdownMenu() {
        optionsList = new ArrayList<>();
        optionsList.add("Centralized Units / Day");
        optionsList.add("Unit/Month");
        optionsList.add("Peak Time");
        optionsList.add("Particular Time");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_dropdown_item_1line, optionsList);
        optionACTV.setAdapter(adapter);

        setUpLists();
    }

    private void setUpLists() {
        headingUnitModelList = new ArrayList<>();
        headingUnitModelList.add(new HeadingUnitModel("Voltage", "V"));
        headingUnitModelList.add(new HeadingUnitModel("Current", "A"));
        headingUnitModelList.add(new HeadingUnitModel("Power", "W"));
        headingUnitModelList.add(new HeadingUnitModel("Energy", "KWH"));
        headingUnitModelList.add(new HeadingUnitModel("Frequency", "HZ"));
        headingUnitModelList.add(new HeadingUnitModel("Pf", "PF"));
        headingUnitModelList.add(new HeadingUnitModel("Time", "HH:MM:SS"));

        estimationModelList = new ArrayList<>();
        estimationModelList.add(new EstimationModel(579, 5.79, 100));
        estimationModelList.add(new EstimationModel(1622, 8.11, 200));
        estimationModelList.add(new EstimationModel(3060, 10.20, 300));
        estimationModelList.add(new EstimationModel(12320, 17.60, 700));
        estimationModelList.add(new EstimationModel(14490, 20.70, 700));


        optionPosition = utilityClass.getOptionPosition(applianceModel.getId());
        Log.e(TAG, "Option Position: " + optionPosition);

        if (optionPosition != -1) {
            resetBN.setVisibility(View.VISIBLE);
        }

        if (optionPosition == 0) {
            commonBN.setText(R.string.text_add);
            commonBN.setVisibility(View.VISIBLE);
        } else if (optionPosition == 1) {
            String amount = utilityClass.getValueFromSharedPreference("unitOptionAmount");
            if (amount != null) {
//                unitOptionCalculationMethod(Integer.valueOf(amount));
                unitOptionCalculationMethod(Double.valueOf(amount));
            }
            String value = utilityClass.getValueFromSharedPreference(applianceModel.getApplianceName());
            if (value != null && value.equalsIgnoreCase("off")) {
                commonBN.setText(R.string.text_turn_on);
                commonBN.setVisibility(View.VISIBLE);
            }
        } else if (optionPosition == 2) {
            commonBN.setText(R.string.text_list);
            commonBN.setVisibility(View.VISIBLE);
        }

        if (optionPosition != -1) {
            optionACTV.setText(optionsList.get(optionPosition), false);
        }

        String strInput = utilityClass.getValueFromSharedPreference("input");
        Log.e(TAG, "Our Input: "+ utilityClass.getValueFromSharedPreference("input"));
        if (strInput != null) {
            String[] device_data = strInput.split("Device_data");
            showDataInRV(device_data, true);
        }
        showData();
    }

    private void showData() {
        dataReadingThread = new Thread() {
            @Override
            public void run() {
                InputStream inputStream;
                try {
                    if (SingleInstance.mBTSocket == null) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(activity, "Cannot read data from the device.", Toast.LENGTH_LONG).show();
                                onBackPressed();
                            }
                        });
                    } else {
                        inputStream = SingleInstance.mBTSocket.getInputStream();
                        while (!Thread.currentThread().isInterrupted()) {
                            byte[] buffer = new byte[256];
                            if (inputStream.available() > 0) {
                                inputStream.read(buffer);
                                int i = 0;
                                /*
                                 * This is needed because new String(buffer) is taking the entire buffer i.e. 256 chars on Android 2.3.4 http://stackoverflow.com/a/8843462/1287554
                                 */
                                for (i = 0; i < buffer.length && buffer[i] != 0; i++) {
                                }
                                final String strInput = new String(buffer, 0, i);
                                String[] device_data = strInput.split("Device_data");
                                showDataInRV(device_data, true);

                            }
                            Thread.sleep(500);
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "showData: Exception: " + e);
                    e.printStackTrace();
                }
            }
        };
        dataReadingThread.start();
    }

    private void showDataInRV(String[] device_data, Boolean isThread) {
        if (device_data.length <= 1) {
            return;
        }
        utilityClass.putValueInSharedPreference("input", device_data[1]);
        String[] entries = device_data[1].split(";");
        String[] values = entries[applianceModel.getId() - 1].split(",");
        Log.e(TAG, "Device " + (applianceModel.getId() - 1) + " Entry: " + entries[applianceModel.getId() - 1]);
        valueModelList = new ArrayList<>();
        valueModelsArray = new ValueModel[7];
        isVoltageValueGiven = false;
        isCurrentValueGiven = false;
        isPowerValueGiven = false;
        isEnergyValueGiven = false;
        isFrequencyValueGiven = false;
        isPfValueGiven = false;
        isTimeValueGiven = false;
        for (int k = 0; k < values.length; k++) {
            Log.e(TAG, "Value: " + values[k]);
            if (values[k].contains("V")) {
                isVoltageValueGiven = true;
                previousVoltageValue = values[k].substring(0, values[k].length() - 1);
                Float a = Float.valueOf(previousVoltageValue);
                valueModelsArray[0] = new ValueModel(previousVoltageValue, headingUnitModelList.get(0));
            } else if (values[k].contains("A")) {
                isCurrentValueGiven = true;
                previousCurrentValue = values[k].substring(0, values[k].length() - 1);
                valueModelsArray[1] = new ValueModel(previousCurrentValue, headingUnitModelList.get(1));
            } else if (values[k].matches("^[0-9]+(\\.[0-9]{1,2})?+W$")) {
                isPowerValueGiven = true;
                previousPowerValue = values[k].substring(0, values[k].length() - 1);
                valueModelsArray[2] = new ValueModel(previousPowerValue, headingUnitModelList.get(2));
            } else if (values[k].contains("KWh")) {
                isEnergyValueGiven = true;
                previousEnergyValue = values[k].substring(0, values[k].length() - 3);
                valueModelsArray[3] = new ValueModel(previousEnergyValue, headingUnitModelList.get(3));
            } else if (values[k].contains("Hz")) {
                isFrequencyValueGiven = true;
                previousFrequencyValue = values[k].substring(0, values[k].length() - 2);
                valueModelsArray[4] = new ValueModel(previousFrequencyValue, headingUnitModelList.get(4));
            } else if (values[k].contains(":")) {
                isTimeValueGiven = true;
                previousTimeValue = values[k];
                valueModelsArray[6] = new ValueModel(previousTimeValue, headingUnitModelList.get(6));
            } else if (values[k].contains("pf")) {
                isPfValueGiven = true;
                previousPfValue = values[k].substring(0, values[k].length() - 2);
                valueModelsArray[5] = new ValueModel(previousPfValue, headingUnitModelList.get(5));
            }
        }
        if (!isVoltageValueGiven) {
            valueModelsArray[0] = new ValueModel(previousVoltageValue, headingUnitModelList.get(0));
        }
        if (!isCurrentValueGiven) {
            valueModelsArray[1] = new ValueModel(previousCurrentValue, headingUnitModelList.get(1));
        }
        if (!isPowerValueGiven) {
            valueModelsArray[2] = new ValueModel(previousPowerValue, headingUnitModelList.get(2));
        }
        if (!isEnergyValueGiven) {
            valueModelsArray[3] = new ValueModel(previousEnergyValue, headingUnitModelList.get(3));
        }
        if (!isFrequencyValueGiven) {
            valueModelsArray[4] = new ValueModel(previousFrequencyValue, headingUnitModelList.get(4));
        }
        if (!isPfValueGiven) {
            valueModelsArray[5] = new ValueModel(previousPfValue, headingUnitModelList.get(5));
        }
        if (!isTimeValueGiven) {
            valueModelsArray[6] = new ValueModel(previousTimeValue, headingUnitModelList.get(6));
        }
        if (isThread) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    setUpRV();
                }
            });

        } else {
            setUpRV();
        }
    }

    private void setUpRV() {
        ValuesRVAdapter adapter = new ValuesRVAdapter(valueModelsArray);

        valueRV.setAdapter(adapter);

        if (optionPosition == 1) {
            try {
                String value = valueModelsArray[3].getValue();
                if (value != null || !value.equals("")) {
                    actual_unit = Double.valueOf(valueModelsArray[3].getValue());
                    if (total_units_per_day != -1 && actual_unit > total_units_per_day && !isDialogCreated) {
                        isDialogCreated = true;
                        showTurnOffDialog();
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "setUpRV: Exception: " + e);
            }
        }
    }

    @Override
    public void onClick(View v) {
        if (v == backIB) {
            onBackPressed();
        } else if (applianceDialog_closeIB != null && v == applianceDialog_closeIB) {
            setDropDownSelection();
            applianceDialog.dismiss();
        } else if (applianceDialog_okBN != null && v == applianceDialog_okBN) {
            getSelectedApplianceMethod();
        } else if (dialog_closeIB != null && v == dialog_closeIB) {
            setDropDownSelection();
            amountDialog.dismiss();
        } else if (dialog_okBN != null && v == dialog_okBN) {
            validateAmountMethod();
        } else if (v == commonBN) {
            turnOnMethod();
        } else if (v == resetBN) {
            resetMethod();
        } else if (timeDialog_closeIB != null && v == timeDialog_closeIB) {
            setDropDownSelection();
            timeDialog.dismiss();
        } else if (timeDialog_startBN != null && v == timeDialog_startBN) {
            timePickerMethod("Select Start Time");
        } else if (timeDialog_endBN != null && v == timeDialog_endBN) {
            timePickerMethod("Select End Time");
        } else if (timeDialog_okBN != null && v == timeDialog_okBN) {
            validateTimeMethod();
        }
    }

    private void getSelectedApplianceMethod() {
        id_List = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            View viewHolder = applianceDialog_applianceRV.findViewHolderForAdapterPosition(i).itemView;
            MaterialCheckBox applianceCB = viewHolder.findViewById(R.id.applianceCB);
            if (applianceCB.isChecked()) {
                id_List.add(i+1);
            }
        }
        if (id_List.size() < 1) {
            Toast.makeText(activity, "Please select at least 2 devices.", Toast.LENGTH_SHORT).show();
        } else {
            showAlertDialog("Enter Units / Day", "Units", true, 1);
            applianceDialog.dismiss();
        }
    }

    private void validateAmountMethod() {
        String units = dialog_amountTIET.getText().toString().trim();
        Double value = Double.valueOf(units);
        if (utilityClass.checkIsNullOrEmpty(units)) {
            utilityClass.enableTILError(dialog_amountTIL, "Can not be empty");
        } else if (value == 0) {
            utilityClass.enableTILError(dialog_amountTIL, "'0' is not valid unit");
        } else {
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent);
            }
            if (optionPosition == 0) {
                if (commonBN.getText().toString().equalsIgnoreCase(getString(R.string.text_add))) {
                    value = value * 100;
                    sendData(value.intValue());
                    sendData(applianceModel.getIdentifier_extra());
//                    showData();
                } else {
                    value = value * 10;
                    sendData(value.intValue());
                    if (id_List.size() == 3) {
                        sendData(IDENTIFIER_COMBINED_UNITS_1_2_3);
                        utilityClass.putValueInSharedPreference("optionPositionDevice_1", String.valueOf(optionPosition));
                        utilityClass.putValueInSharedPreference("optionPositionDevice_2", String.valueOf(optionPosition));
                        utilityClass.putValueInSharedPreference("optionPositionDevice_3", String.valueOf(optionPosition));
                        utilityClass.putValueInSharedPreference("combinedDevices", "1,2,3");
                    } else if (id_List.get(0) == 1) {
                        if (id_List.get(1) == 2) {
                            sendData(IDENTIFIER_COMBINED_UNITS_1_2);
                            utilityClass.putValueInSharedPreference("optionPositionDevice_1", String.valueOf(optionPosition));
                            utilityClass.putValueInSharedPreference("optionPositionDevice_2", String.valueOf(optionPosition));
                            utilityClass.putValueInSharedPreference("combinedDevices", "1,2");
                        } else if (id_List.get(1) == 3) {
                            sendData(IDENTIFIER_COMBINED_UNITS_1_3);
                            utilityClass.putValueInSharedPreference("optionPositionDevice_1", String.valueOf(optionPosition));
                            utilityClass.putValueInSharedPreference("optionPositionDevice_3", String.valueOf(optionPosition));
                            utilityClass.putValueInSharedPreference("combinedDevices", "1,3");
                        }
                    } else if (id_List.get(0) == 2) {
                        sendData(IDENTIFIER_COMBINED_UNITS_2_3);
                        utilityClass.putValueInSharedPreference("optionPositionDevice_2", String.valueOf(optionPosition));
                        utilityClass.putValueInSharedPreference("optionPositionDevice_3", String.valueOf(optionPosition));
                        utilityClass.putValueInSharedPreference("combinedDevices", "2,3");
                    }
                    commonBN.setText(R.string.text_add);
                    commonBN.setVisibility(View.VISIBLE);
                }
                resetBN.setVisibility(View.VISIBLE);
                amountDialog.dismiss();
            } else if (optionPosition == 1) {
                checkForCombinedUnitOption();
                unitOptionCalculationMethod(value);
                utilityClass.putValueInSharedPreference("unitOptionAmount", String.valueOf(value));
                sendData(applianceModel.getIdentifier_unit_peak());
                resetBN.setVisibility(View.VISIBLE);
                commonBN.setVisibility(View.GONE);
                amountDialog.dismiss();
            }
        }

//        String amount = dialog_amountTIET.getText().toString().trim();
//        if (utilityClass.checkIsNullOrEmpty(amount)) {
//            utilityClass.enableTILError(dialog_amountTIL, "Can not be empty");
//        } else if (isDecimalDialog) {
//            if (Double.valueOf(amount) == 0) {
//                utilityClass.enableTILError(dialog_amountTIL, "'0' is not valid unit");
//            } else {
//                if (pendingIntent != null) {
//                    alarmManager.cancel(pendingIntent);
//                }
//                if (commonBN.getText().toString().equalsIgnoreCase(getString(R.string.text_add))) {
//                    Log.e(TAG, "validateAmountMethod: " + "If");
//                    Double value = Double.valueOf(amount) * 100;
//                    sendData(value.intValue());
//                    sendData(applianceModel.getIdentifier_extra());
//                    showData();
//                } else {
//                    Log.e(TAG, "validateAmountMethod: " + "else");
//                    Double value = Double.valueOf(amount) * 10;
//                    sendData(value.intValue());
//                    if (id_List.size() == 3) {
//                        sendData(IDENTIFIER_COMBINED_UNITS_1_2_3);
//                        utilityClass.putValueInSharedPreference("optionPositionDevice_1", String.valueOf(optionPosition));
//                        utilityClass.putValueInSharedPreference("optionPositionDevice_2", String.valueOf(optionPosition));
//                        utilityClass.putValueInSharedPreference("optionPositionDevice_3", String.valueOf(optionPosition));
//                        utilityClass.putValueInSharedPreference("combinedDevices", "1,2,3");
//                    } else if (id_List.get(0) == 1) {
//                        if (id_List.get(1) == 2) {
//                            sendData(IDENTIFIER_COMBINED_UNITS_1_2);
//                            utilityClass.putValueInSharedPreference("optionPositionDevice_1", String.valueOf(optionPosition));
//                            utilityClass.putValueInSharedPreference("optionPositionDevice_2", String.valueOf(optionPosition));
//                            utilityClass.putValueInSharedPreference("combinedDevices", "1,2");
//                        } else if (id_List.get(1) == 3) {
//                            sendData(IDENTIFIER_COMBINED_UNITS_1_3);
//                            utilityClass.putValueInSharedPreference("optionPositionDevice_1", String.valueOf(optionPosition));
//                            utilityClass.putValueInSharedPreference("optionPositionDevice_3", String.valueOf(optionPosition));
//                            utilityClass.putValueInSharedPreference("combinedDevices", "1,3");
//                        }
//                    } else if (id_List.get(0) == 2) {
//                        sendData(IDENTIFIER_COMBINED_UNITS_2_3);
//                        utilityClass.putValueInSharedPreference("optionPositionDevice_2", String.valueOf(optionPosition));
//                        utilityClass.putValueInSharedPreference("optionPositionDevice_3", String.valueOf(optionPosition));
//                        utilityClass.putValueInSharedPreference("combinedDevices", "2,3");
//                    }
//                    commonBN.setText(R.string.text_add);
//                    commonBN.setVisibility(View.VISIBLE);
//                }
//                resetBN.setVisibility(View.VISIBLE);
//                amountDialog.dismiss();
//                showData();
//            }
//        } else {
//            if (Integer.valueOf(amount) == 0) {
//                utilityClass.enableTILError(dialog_amountTIL, "'0' is not valid amount");
//            } else {
//                checkForCombinedUnitOption();
//                if (pendingIntent != null) {
//                    alarmManager.cancel(pendingIntent);
//                }
//                int input = Integer.parseInt(amount);
//                unitOptionCalculationMethod(input);
//                utilityClass.putValueInSharedPreference("unitOptionAmount", String.valueOf(input));
//                sendData(applianceModel.getIdentifier_unit_peak());
//                resetBN.setVisibility(View.VISIBLE);
//                commonBN.setVisibility(View.GONE);
//                amountDialog.dismiss();
//                showData();
//            }
//        }
    }

    private void unitOptionCalculationMethod(double input) {
        if (input <= 0) {
            Toast.makeText(activity, "Unit can not not be '0' or less than '0'", Toast.LENGTH_SHORT).show();
        } else {
            total_units_per_day = (input / 30);
            if (actual_unit != -1 && actual_unit > total_units_per_day) {
                isDialogCreated = true;
                showTurnOffDialog();
            }
        }
    }

//    private void unitOptionCalculationMethod(int input) {
//        for (int i = 0; i < estimationModelList.size(); i++) {
//            if (input <= 579) {
//                double total_units_per_month = (input / estimationModelList.get(0).getRate());
//                total_units_per_day = (total_units_per_month / 30);
//                Log.e("UNIT", "Total Units Per day: " + total_units_per_day);
//                Log.e("UNIT", "Actual Units: " + actual_unit);
//                if (actual_unit != -1 && actual_unit > total_units_per_day) {
//                    showTurnOffDialog();
//                }
//                break;
//            } else if (input < estimationModelList.get(i).getRupees()) {
//                int rupees = estimationModelList.get(i - 1).getRupees();
//                double rate = estimationModelList.get(i).getRate();
//                int unit = estimationModelList.get(i - 1).getUnit();
//                double total_units_per_month = (unit + ((input - rupees) / rate));
//                total_units_per_day = (total_units_per_month / 30);
//                Log.e("UNIT", "Total Units Per day: " + total_units_per_day);
//                Log.e("UNIT", "Actual Units: " + actual_unit);
//                if (actual_unit != -1 && actual_unit > total_units_per_day) {
//                    isDialogCreated = true;
//                    showTurnOffDialog();
//                }
//                break;
//            }
//        }
//    }

    private void checkForCombinedUnitOption() {
        utilityClass.putValueInSharedPreference("optionPositionDevice_" + applianceModel.getId(), String.valueOf(optionPosition));
        String combinedDevices = utilityClass.getValueFromSharedPreference("combinedDevices");
        if (combinedDevices != null) {
            if (applianceModel.getId() < 4) {
                String[] arr = combinedDevices.split(",");
                for (int i = 0; i < arr.length; i++) {
                    if (Integer.valueOf(arr[i]) != applianceModel.getId()) {
                        utilityClass.putValueInSharedPreference("optionPositionDevice_" + arr[i], String.valueOf(-1));
                    }
                }
                utilityClass.putValueInSharedPreference("combinedDevices", null);
            }
        }
    }

    private void turnOnMethod() {
        String buttonText = commonBN.getText().toString();
//        if (isDecimalDialog) {
        if (buttonText.equalsIgnoreCase(getString(R.string.text_add))) {
            showAlertDialog("Enter Extra Units", "Extra Units", true, 2);
        } else if (buttonText.equalsIgnoreCase(getString(R.string.text_turn_on))) {
            commonBN.setVisibility(View.GONE);
            sendData(92);
            sendData(applianceModel.getIdentifier_on());
//                sendData(92);
//                sendData(2);
            showData();
            utilityClass.putValueInSharedPreference(applianceModel.getApplianceName(), null);
        } else if (buttonText.equals(getString(R.string.text_list))) {
            startActivity(new Intent(activity, PeekTimeActivity.class));
        }
    }

    private void resetMethod() {
        sendData(92);
        sendData(IDENTIFIER_RESET);
        utilityClass.clearSharedPreference();
        optionACTV.clearListSelection();
        resetBN.setVisibility(View.GONE);
        commonBN.setVisibility(View.GONE);
    }

    private void timePickerMethod(String title) {
        MaterialTimePicker materialTimePicker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setTitleText(title)
                .build();
        materialTimePicker.show(getSupportFragmentManager(), "Time Picker");
        materialTimePicker.addOnPositiveButtonClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (title.equalsIgnoreCase("Select Start Time")) {
                    start_hour = materialTimePicker.getHour();
                    timeDialog_startBN.setText("start time : " + start_hour);
                } else if (title.equalsIgnoreCase("Select End Time")) {
                    end_hour = materialTimePicker.getHour();
                    timeDialog_endBN.setText("end time : " + end_hour);
                }
            }
        });
    }

    private void validateTimeMethod() {
        if (timeDialog_startBN.getText().toString().equalsIgnoreCase("Start time")) {
            Toast.makeText(activity, "Choose start time.", Toast.LENGTH_SHORT).show();
        } else if (timeDialog_endBN.getText().toString().equalsIgnoreCase("End time")) {
            Toast.makeText(activity, "Choose end time.", Toast.LENGTH_SHORT).show();
        } else {
            checkForCombinedUnitOption();
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent);
            }
            sendData(start_hour);
            sendData(applianceModel.getIdentifier_startTime());
            try {
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                Log.e(TAG, "validateTimeMethod: Exception: " + e);
                timeDialog.dismiss();
            }
            sendData(end_hour);
            sendData(applianceModel.getIdentifier_endTime());
            commonBN.setVisibility(View.GONE);
            resetBN.setVisibility(View.VISIBLE);
            timeDialog.dismiss();
            showData();
        }
    }

    private void setDropDownSelection() {
        optionPosition = utilityClass.getOptionPosition(applianceModel.getId());
        if (optionPosition == -1)
            optionACTV.clearListSelection();
        else
            optionACTV.setText(optionsList.get(optionPosition), false);
    }

    @SuppressLint("NewApi")
    private void showTurnOffDialog() {
        TextView title = new TextView(activity);
        title.setText("CONSUMPTION ALERT");
        title.setPadding(20, 30, 20, 30);
        title.setTextSize(20F);
        title.setTypeface(null, Typeface.BOLD);
        title.setBackgroundColor(getColor(R.color.yellowColorPrimary));
        title.setTextColor(Color.WHITE);
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setCustomTitle(title);
        builder.setMessage("Do you wish to turn off the appliance?");
        builder.setPositiveButton("Remind me later", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                dialogHandler = new Handler();
                dialogHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        showTurnOffDialog();
                    }
                }, 60000);
            }
        });
        builder.setNegativeButton("Turn Off", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                dataReadingThread.interrupt();
                commonBN.setText(R.string.text_turn_on);
                commonBN.setVisibility(View.VISIBLE);
                sendData(51);
                sendData(applianceModel.getIdentifier_off());
                utilityClass.putValueInSharedPreference(applianceModel.getApplianceName(), "off");
            }
        });
        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(getColor(R.color.yellowColorPrimary));
        dialog.getButton(DialogInterface.BUTTON_NEGATIVE).setTextColor(Color.RED);
    }

    private void sendData(String data) {
        try {
            SingleInstance.mBTSocket.getOutputStream().write(data.getBytes()); // bytes[] -> string -> double/int // [10,20,30] -> "1.2" -> double.parse(1.2)
        } catch (Exception e) {
            Log.e(TAG, "sendData: " + e);
        }
    }

    private void sendData(int data) {
        try {
            SingleInstance.mBTSocket.getOutputStream().write(data);
        } catch (Exception e) {
            Log.e(TAG, "sendData: " + e);
        }
    }

    @Override
    public void onBackPressed() {
        dataReadingThread.interrupt();
        if (dialogHandler != null) {
            Log.e(TAG, "onBackPressed: removing handler");
            dialogHandler.removeCallbacksAndMessages(null);
        }
        super.onBackPressed();
    }

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        if (v == optionACTV) {
            utilityClass.hideSoftKeyboard();
        }
    }
}