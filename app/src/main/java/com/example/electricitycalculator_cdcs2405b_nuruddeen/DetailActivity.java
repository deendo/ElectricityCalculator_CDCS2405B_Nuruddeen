package com.example.electricitycalculator_cdcs2405b_nuruddeen;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private Spinner spinnerDetailMonth;
    private EditText etDetailUnit;
    private SeekBar seekBarDetailRebate;
    private TextView tvDetailRebate, tvDetailTotal, tvDetailFinal;
    private DatabaseHelper dbHelper;
    private int billId;
    private double currentRebate = 0.0;

    private final String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        setTitle("Bill Details");

        dbHelper = new DatabaseHelper(this);
        billId = getIntent().getIntExtra("BILL_ID", -1);

        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        etDetailUnit = findViewById(R.id.etDetailUnit);
        seekBarDetailRebate = findViewById(R.id.seekBarDetailRebate);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);

        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerDetailMonth.setAdapter(adapter);

        seekBarDetailRebate.setMax(50);
        seekBarDetailRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentRebate = progress / 10.0;
                tvDetailRebate.setText(String.format(Locale.getDefault(), "Rebate Percentage: %.1f%%", currentRebate));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        loadBillDetails();

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadBillDetails() {
        Cursor cursor = dbHelper.getBillById(billId);
        if (cursor.moveToFirst()) {
            String month = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));
            int unit = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNIT));
            currentRebate = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REBATE));
            double total = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOTAL_CHARGES));
            double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FINAL_COST));

            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    spinnerDetailMonth.setSelection(i);
                    break;
                }
            }
            etDetailUnit.setText(String.valueOf(unit));
            seekBarDetailRebate.setProgress((int) Math.round(currentRebate * 10));
            tvDetailRebate.setText(String.format(Locale.getDefault(), "Rebate Percentage: %.1f%%", currentRebate));
            tvDetailTotal.setText(String.format(Locale.getDefault(), "Total Charges: RM %.2f", total));
            tvDetailFinal.setText(String.format(Locale.getDefault(), "Final Cost After Rebate: RM %.2f", finalCost));
        }
        cursor.close();
    }

    private void updateRecord() {
        String unitStr = etDetailUnit.getText().toString().trim();
        if (unitStr.isEmpty()) {
            etDetailUnit.setError("Enter unit used (1 - 1000 kWh)");
            return;
        }
        int unit = Integer.parseInt(unitStr);
        if (unit < 1 || unit > 1000) {
            etDetailUnit.setError("Unit must be between 1 and 1000 kWh");
            return;
        }

        String month = spinnerDetailMonth.getSelectedItem().toString();
        double totalCharges = MainActivity.calculateTotalCharges(unit);
        double finalCost = MainActivity.calculateFinalCost(totalCharges, currentRebate);

        if (dbHelper.updateBill(billId, month, unit, currentRebate, totalCharges, finalCost)) {
            tvDetailTotal.setText(String.format(Locale.getDefault(), "Total Charges: RM %.2f", totalCharges));
            tvDetailFinal.setText(String.format(Locale.getDefault(), "Final Cost After Rebate: RM %.2f", finalCost));
            Toast.makeText(this, "Record updated successfully!", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill Record")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteBill(billId)) {
                        Toast.makeText(this, "Record deleted!", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}