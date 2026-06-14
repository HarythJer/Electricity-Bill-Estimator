package com.example.electricitybillapp;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.electricitybillapp.data.*;
import com.example.electricitybillapp.utils.BillCalculator;
import java.text.DecimalFormat;

public class DetailActivity extends AppCompatActivity {

    private TextView tvMonth, tvUnits, tvTotalCharges, tvRebate, tvFinalCost;
    private Button btnEdit, btnDelete, btnBack;

    private AppDatabase database;
    private BillRepository repository;
    private BillEntity currentBill;
    private int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        billId = getIntent().getIntExtra("bill_id", -1);

        database = AppDatabase.getInstance(this);
        repository = new BillRepository(database.billDao());

        initViews();
        loadBillData();
        setupButtons();
    }

    private void initViews() {
        tvMonth = findViewById(R.id.tvDetailMonth);
        tvUnits = findViewById(R.id.tvDetailUnits);
        tvTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvRebate = findViewById(R.id.tvDetailRebate);
        tvFinalCost = findViewById(R.id.tvDetailFinalCost);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);
    }

    private void loadBillData() {
        repository.getBillById(billId, bill -> {
            runOnUiThread(() -> {
                if (bill != null) {
                    currentBill = bill;
                    displayBillDetails();
                } else {
                    Toast.makeText(DetailActivity.this, "Bill not found", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        });
    }

    private void displayBillDetails() {
        DecimalFormat df = new DecimalFormat("#.00");
        tvMonth.setText("Month: " + currentBill.getMonth());
        tvUnits.setText("Units Used: " + currentBill.getUnits() + " kWh");
        tvTotalCharges.setText("Total Charges: RM " + df.format(currentBill.getTotalCharges()));
        tvRebate.setText("Rebate: " + currentBill.getRebatePercent() + "%");
        tvFinalCost.setText("Final Cost: RM " + df.format(currentBill.getFinalCost()));
    }

    private void setupButtons() {
        btnEdit.setOnClickListener(v -> showEditDialog());
        btnDelete.setOnClickListener(v -> confirmDelete());
        btnBack.setOnClickListener(v -> finish());
    }

    private void showEditDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Bill");

        // Create input fields
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        EditText etUnits = new EditText(this);
        etUnits.setHint("Enter units (1-1000 kWh)");
        etUnits.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etUnits.setText(String.valueOf(currentBill.getUnits()));

        EditText etRebate = new EditText(this);
        etRebate.setHint("Enter rebate (0-5%)");
        etRebate.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etRebate.setText(String.valueOf((int)currentBill.getRebatePercent()));

        layout.addView(etUnits);
        layout.addView(etRebate);

        builder.setView(layout);

        builder.setPositiveButton("Save", (dialog, which) -> {
            try {
                int newUnits = Integer.parseInt(etUnits.getText().toString());
                int newRebate = Integer.parseInt(etRebate.getText().toString());

                // Validate
                if (newUnits < 1 || newUnits > 1000) {
                    Toast.makeText(this, "Units must be between 1 and 1000", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (newRebate < 0 || newRebate > 5) {
                    Toast.makeText(this, "Rebate must be between 0 and 5", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Calculate new values
                double newTotalCharges = BillCalculator.calculateCharges(newUnits);
                double newFinalCost = BillCalculator.calculateFinalCost(newTotalCharges, newRebate);

                // Update bill
                currentBill.setUnits(newUnits);
                currentBill.setTotalCharges(newTotalCharges);
                currentBill.setRebatePercent(newRebate);
                currentBill.setFinalCost(newFinalCost);

                repository.updateBill(currentBill, () -> {
                    runOnUiThread(() -> {
                        Toast.makeText(DetailActivity.this, "Updated successfully!", Toast.LENGTH_SHORT).show();
                        loadBillData(); // Refresh display
                    });
                });

            } catch (NumberFormatException e) {
                Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    repository.deleteBill(currentBill, () -> {
                        runOnUiThread(() -> {
                            Toast.makeText(DetailActivity.this, "Deleted successfully!", Toast.LENGTH_SHORT).show();
                            finish(); // Go back to history
                        });
                    });
                })
                .setNegativeButton("No", null)
                .show();
    }
}