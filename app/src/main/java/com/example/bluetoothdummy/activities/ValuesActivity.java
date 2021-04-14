package com.example.bluetoothdummy.activities;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.DialogInterface;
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
import com.example.bluetoothdummy.adapters.ValuesRVAdapter;
import com.example.bluetoothdummy.classes.DecimalFilter;
import com.example.bluetoothdummy.classes.GlobalVariables;
import com.example.bluetoothdummy.classes.SingleInstance;
import com.example.bluetoothdummy.classes.UtilityClass;
import com.example.bluetoothdummy.models.ApplianceModel;
import com.example.bluetoothdummy.models.EstimationModel;
import com.example.bluetoothdummy.models.HeadingUnitModel;
import com.example.bluetoothdummy.models.ValueModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static com.example.bluetoothdummy.classes.GlobalVariables.optionPosition;

public class ValuesActivity extends AppCompatActivity implements View.OnClickListener, View.OnFocusChangeListener {

    private static final String TAG = "ValuesActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // Appliance UI
    private MaterialButton turnOnBN, resetBN;
    private TextView toolbarTitleTV;
    private RecyclerView valueRV;
    private ImageButton backIB;
    private TextInputLayout optionTIL;
    private AutoCompleteTextView optionACTV;
    // Data variables
    private static final int IDENTIFIER_COMBINED_UNITS = 7;
    private static final int IDENTIFIER_RESET = 11;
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
    // Dialog variables
    private AlertDialog enterAmountDialog;
    private TextView dialog_TitleTV;
    private TextInputLayout dialog_amountTIL;
    private TextInputEditText dialog_amountTIET;
    private ImageButton dialog_closeIB;
    private MaterialButton dialog_okBN;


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
        turnOnBN = findViewById(R.id.turnOnBN);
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

        if (optionPosition == 0) {
            turnOnBN.setVisibility(View.VISIBLE);
            turnOnBN.setText("+");
            resetBN.setVisibility(View.VISIBLE);
        }

        bindListeners();
    }



    private void bindListeners() {
        backIB.setOnClickListener(this);
        resetBN.setOnClickListener(this);
        turnOnBN.setOnClickListener(this);
        optionACTV.setOnFocusChangeListener(this);
        optionACTV.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                optionPosition = position;
                if (position == 0) {
                    showAlertDialog("Enter Units", "Units", true, 1);
                } else if (position == 1) {
                    showAlertDialog("Enter Amount", "Amount", false, 0);
                }
            }
        });

        setUpOptionDropdownMenu();
    }

    private void showAlertDialog(String title, String hint, Boolean isDecimalValue, Integer decimalPlaces) {
        isDecimalDialog = isDecimalValue;
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_enter_amount, null);
        builder.setView(dialogView);

        bindDialogControls(dialogView, title, hint, decimalPlaces);

        enterAmountDialog = builder.create();
        enterAmountDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        enterAmountDialog.setCanceledOnTouchOutside(false);
        enterAmountDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        enterAmountDialog.setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    optionACTV.clearFocus();
                    optionACTV.getText().clear();
                    enterAmountDialog.dismiss();
                    return true;
                }
                return false;
            }
        });
        enterAmountDialog.show();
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
            dialog_amountTIET.setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL);
            dialog_amountTIET.addTextChangedListener(new DecimalFilter(activity, dialog_amountTIET, decimalPlaces));
        } else {
            dialog_amountTIL.setPrefixText("Rs. ");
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

    private void setUpOptionDropdownMenu() {
        optionsList = new ArrayList<>();
        optionsList.add("Combined Units");
        optionsList.add("Unit");
        optionsList.add("Time");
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

        showData();
    }

    private void showData() {
        dataReadingThread = new Thread() {
            @Override
            public void run() {
                InputStream inputStream;
                try {
                    if (SingleInstance.mBTSocket == null) {
                        Toast.makeText(activity, "Cannot read data from the device.", Toast.LENGTH_LONG).show();
                        onBackPressed();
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
                                String[] entries = strInput.split(";");
//                                for (int j = 0; j < entries.length; j++) {
                                    String[] values = entries[applianceModel.getId()].split(",");
                                    Log.e(TAG, "Entry: " + entries[applianceModel.getId()]);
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
                                            previousVoltageValue = values[k].substring(0, values[k].length()-1);
                                            Float a = Float.valueOf(previousVoltageValue);
                                            valueModelsArray[0] = new ValueModel(previousVoltageValue, headingUnitModelList.get(0));
//                                            valueModelList.add(new ValueModel(previousVoltageValue, headingUnitModelList.get(0)));
                                        } else if (values[k].contains("A")) {
                                            isCurrentValueGiven = true;
                                            previousCurrentValue = values[k].substring(0, values[k].length()-1);
                                            valueModelsArray[1] = new ValueModel(previousCurrentValue, headingUnitModelList.get(1));
//                                            valueModelList.add(new ValueModel(previousCurrentValue, headingUnitModelList.get(1)));
                                        } else if (values[k].matches("^[0-9]+(\\.[0-9]{1,2})?+W$")) {
                                            isPowerValueGiven = true;
                                            previousPowerValue = values[k].substring(0, values[k].length()-1);
                                            valueModelsArray[2] = new ValueModel(previousPowerValue, headingUnitModelList.get(2));
//                                            valueModelList.add(new ValueModel(previousPowerValue, headingUnitModelList.get(2)));
                                        } else if (values[k].contains("KWh")) {
                                            isEnergyValueGiven = true;
                                            previousEnergyValue = values[k].substring(0, values[k].length()-3);
                                            valueModelsArray[3] = new ValueModel(previousEnergyValue, headingUnitModelList.get(3));
//                                            valueModelList.add(new ValueModel(previousEnergyValue, headingUnitModelList.get(3)));
                                        } else if (values[k].contains("Hz")) {
                                            isFrequencyValueGiven = true;
                                            previousFrequencyValue = values[k].substring(0, values[k].length()-2);
                                            valueModelsArray[4] = new ValueModel(previousFrequencyValue, headingUnitModelList.get(4));
//                                            valueModelList.add(new ValueModel(previousFrequencyValue, headingUnitModelList.get(4)));
                                        } else if (values[k].contains(":")) {
                                            isTimeValueGiven = true;
                                            previousTimeValue = values[k];
                                            valueModelsArray[6] = new ValueModel(previousTimeValue, headingUnitModelList.get(6));
//                                            valueModelList.add(new ValueModel(previousTimeValue, headingUnitModelList.get(6)));
                                        } else if (values[k].contains("pf")) {
                                            isPfValueGiven = true;
                                            previousPfValue = values[k].substring(0, values[k].length()-2);
                                            valueModelsArray[5] = new ValueModel(previousPfValue, headingUnitModelList.get(5));
//                                            valueModelList.add(new ValueModel(previousPfValue, headingUnitModelList.get(5)));
                                        }
                                    }
                                    if (!isVoltageValueGiven) {
//                                        valueModelList.add(new ValueModel(previousVoltageValue, headingUnitModelList.get(0)));
                                        valueModelsArray[0] = new ValueModel(previousVoltageValue, headingUnitModelList.get(0));
                                    } if (!isCurrentValueGiven) {
//                                        valueModelList.add(new ValueModel(previousCurrentValue, headingUnitModelList.get(1)));
                                        valueModelsArray[1] = new ValueModel(previousCurrentValue, headingUnitModelList.get(1));
                                    } if (!isPowerValueGiven) {
//                                        valueModelList.add(new ValueModel(previousPowerValue, headingUnitModelList.get(2)));
                                        valueModelsArray[2] = new ValueModel(previousPowerValue, headingUnitModelList.get(2));
                                    } if (!isEnergyValueGiven) {
//                                        valueModelList.add(new ValueModel(previousEnergyValue, headingUnitModelList.get(3)));
                                        valueModelsArray[3] = new ValueModel(previousEnergyValue, headingUnitModelList.get(3));
                                    } if (!isFrequencyValueGiven) {
//                                        valueModelList.add(new ValueModel(previousFrequencyValue, headingUnitModelList.get(4)));
                                        valueModelsArray[4] = new ValueModel(previousFrequencyValue, headingUnitModelList.get(4));
                                    } if (!isPfValueGiven) {
//                                        valueModelList.add(new ValueModel(previousPfValue, headingUnitModelList.get(5)));
                                        valueModelsArray[5] = new ValueModel(previousPfValue, headingUnitModelList.get(5));
                                    } if (!isTimeValueGiven) {
//                                        valueModelList.add(new ValueModel(previousTimeValue, headingUnitModelList.get(6)));
                                        valueModelsArray[6] = new ValueModel(previousTimeValue, headingUnitModelList.get(6));
                                    }
                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            // approach 1
//                                            ValuesRVAdapter adapter = new ValuesRVAdapter(valueModelList);

                                            // approach 2
                                            ValuesRVAdapter adapter = new ValuesRVAdapter(valueModelsArray);

                                            valueRV.setAdapter(adapter);

                                            actual_unit = Double.valueOf(valueModelsArray[3].getValue());
                                            if (total_units_per_day != -1 && actual_unit > total_units_per_day && !isDialogCreated) {
                                                isDialogCreated = true;
                                                showTurnOffDialog();
                                            }
                                        }
                                    });
//                                }
                            }
                            Thread.sleep(500);
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "showData: Exception" + e);
                    e.printStackTrace();
                }
            }
        };
        dataReadingThread.start();
    }

    @Override
    public void onClick(View v) {
        if (v == backIB) {
            onBackPressed();
        } else if (v == dialog_closeIB) {
            optionACTV.clearFocus();
            optionACTV.getText().clear();
            enterAmountDialog.dismiss();
        } else if (v == dialog_okBN) {
            validateAmount();
        } else if (v == turnOnBN) {
            if (isDecimalDialog) {
                showAlertDialog("Enter Extra Units", "Extra Units", true, 2);
            } else {
                turnOnBN.setVisibility(View.GONE);
                sendData(92);
                sendData(applianceModel.getIdentifier_on());
//                sendData(92);
//                sendData(2);
                showData();
            }
        } else if (v == resetBN) {
            sendData(92);
            sendData(IDENTIFIER_RESET);
        }
    }

    private void validateAmount() {
        String amount = dialog_amountTIET.getText().toString().trim();
        if (utilityClass.checkIsNullOrEmpty(amount)) {
            utilityClass.enableTILError(dialog_amountTIL, "Can not be empty");
        } else if (isDecimalDialog) {
            if (Double.valueOf(amount) == 0) {
                utilityClass.enableTILError(dialog_amountTIL, "'0' is not valid unit");
            } else {
                if (turnOnBN.getText().toString().equalsIgnoreCase("+")) {
                    Double value = Double.valueOf(amount) * 100;
                    sendData(value.intValue());
                    sendData(applianceModel.getIdentifier_extra());
                } else {
                    Double value = Double.valueOf(amount) * 10;
                    sendData(value.intValue());
                    sendData(IDENTIFIER_COMBINED_UNITS);
                    turnOnBN.setVisibility(View.VISIBLE);
                    turnOnBN.setText("+");
                    resetBN.setVisibility(View.VISIBLE);
                }
                enterAmountDialog.dismiss();
            }
        } else {
            if (Integer.valueOf(amount) == 0) {
                utilityClass.enableTILError(dialog_amountTIL, "'0' is not valid amount");
            } else {
                int input = Integer.parseInt(amount);
                for (int i = 0; i < estimationModelList.size(); i++) {
                    if (input <= 579) {
                        double total_units_per_month = (input / estimationModelList.get(0).getRate());
                        total_units_per_day = (total_units_per_month / 30);
                        Log.e("UNIT", "Total Units Per day: " + total_units_per_day);
                        Log.e("UNIT", "Actual Units: " + actual_unit);
                        if (actual_unit != -1 && actual_unit > total_units_per_day) {
                            showTurnOffDialog();
                        }
                        break;
                    }
                    if (input < estimationModelList.get(i).getRupees()) {
                        int rupees = estimationModelList.get(i - 1).getRupees();
                        double rate = estimationModelList.get(i).getRate();
                        int unit = estimationModelList.get(i - 1).getUnit();
                        double total_units_per_month = (unit + ((input - rupees) / rate));
                        total_units_per_day = (total_units_per_month / 30);
                        Log.e("UNIT", "Total Units Per day: " + total_units_per_day);
                        Log.e("UNIT", "Actual Units: " + actual_unit);
                        if (actual_unit != -1 && actual_unit > total_units_per_day) {
                            isDialogCreated = true;
                            showTurnOffDialog();
                        }
                        break;
                    }
                }
                enterAmountDialog.dismiss();
            }
        }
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
                new Handler().postDelayed(new Runnable() {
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
//                dialog.dismiss();
                dataReadingThread.interrupt();
                turnOnBN.setVisibility(View.VISIBLE);
                sendData(51);
                sendData(applianceModel.getIdentifier_off());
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
        super.onBackPressed();
    }

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        if (v == optionACTV) {
            utilityClass.hideSoftKeyboard();
        }
    }
}