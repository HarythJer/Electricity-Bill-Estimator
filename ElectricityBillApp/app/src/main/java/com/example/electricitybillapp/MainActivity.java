package com.example.electricitybillapp;

import android.os.Bundle;
import android.os.Handler;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;
import com.example.electricitybillapp.data.*;
import com.example.electricitybillapp.utils.BillCalculator;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekBarRebate;
    private TextView tvRebateValue, tvTotalCharges, tvFinalCost;
    private Button btnCalculate, btnSave, btnHistory, btnAbout;

    private AppDatabase database;
    private BillRepository repository;

    private double currentTotalCharges = 0.0;
    private int currentRebatePercent = 0;

    private final String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Install splash screen FIRST - before super.onCreate
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);

        // Keep splash screen visible for 2 seconds so you can see it
        splashScreen.setKeepOnScreenCondition(() -> true);

        setContentView(R.layout.activity_main);

        // Initialize database (do this while splash is visible)
        database = AppDatabase.getInstance(this);
        repository = new BillRepository(database.billDao());

        initViews();
        setupSpinner();
        setupSeekBar();
        setupButtons();

        // After 2 seconds, remove splash screen and show app
        new Handler().postDelayed(() -> {
            splashScreen.setKeepOnScreenCondition(() -> false);
        }, 2000);
    }

    private void initViews() {
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        btnCalculate = findViewById(R.id.btnCalculate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);
        spinnerMonth.setSelection(0);
    }

    private void setupSeekBar() {
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentRebatePercent = progress;
                tvRebateValue.setText(progress + "%");
                if (currentTotalCharges > 0) {
                    updateFinalCost();
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void setupButtons() {
        btnCalculate.setOnClickListener(v -> calculateBill());
        btnSave.setOnClickListener(v -> saveToDatabase());
        btnHistory.setOnClickListener(v -> startActivity(new android.content.Intent(this, HistoryActivity.class)));
        btnAbout.setOnClickListener(v -> startActivity(new android.content.Intent(this, AboutActivity.class)));
    }

    private void calculateBill() {
        String unitsText = etUnits.getText().toString().trim();
        if (spinnerMonth.getSelectedItem() == null) {
            showError("Please select a month");
            return;
        }
        if (unitsText.isEmpty()) {
            etUnits.setError("Please enter units used");
            etUnits.requestFocus();
            return;
        }
        int units;
        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number");
            etUnits.requestFocus();
            return;
        }
        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000");
            etUnits.requestFocus();
            return;
        }
        currentTotalCharges = BillCalculator.calculateCharges(units);
        updateFinalCost();
        DecimalFormat df = new DecimalFormat("#.00");
        tvTotalCharges.setText("Total Charges: RM " + df.format(currentTotalCharges));
        btnSave.setEnabled(true);
        Toast.makeText(this, "Calculation complete!", Toast.LENGTH_SHORT).show();
    }

    private void updateFinalCost() {
        double finalCost = BillCalculator.calculateFinalCost(currentTotalCharges, currentRebatePercent);
        DecimalFormat df = new DecimalFormat("#.00");
        tvFinalCost.setText("Final Cost: RM " + df.format(finalCost));
    }

    private void saveToDatabase() {
        if (currentTotalCharges == 0.0) {
            Toast.makeText(this, "Please calculate first", Toast.LENGTH_SHORT).show();
            return;
        }
        String month = spinnerMonth.getSelectedItem().toString();
        int units = Integer.parseInt(etUnits.getText().toString().trim());
        double finalCost = BillCalculator.calculateFinalCost(currentTotalCharges, currentRebatePercent);
        BillEntity bill = new BillEntity(month, units, currentTotalCharges, currentRebatePercent, finalCost);
        repository.insertBill(bill, () -> runOnUiThread(() -> {
            Toast.makeText(MainActivity.this, "Saved successfully!", Toast.LENGTH_SHORT).show();
            resetForm();
        }));
    }

    private void resetForm() {
        etUnits.setText("");
        seekBarRebate.setProgress(0);
        tvTotalCharges.setText("Total Charges: RM 0.00");
        tvFinalCost.setText("Final Cost: RM 0.00");
        currentTotalCharges = 0.0;
        btnSave.setEnabled(false);
    }

    private void showError(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Error")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}