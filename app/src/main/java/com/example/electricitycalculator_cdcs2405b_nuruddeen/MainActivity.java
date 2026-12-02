package com.example.electricitycalculator_cdcs2405b_nuruddeen;

import android.content.Intent;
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

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnit;
    private SeekBar seekBarRebate;
    private TextView tvRebateValue, tvTotalCharges, tvFinalCost;
    private DatabaseHelper dbHelper;
    private double selectedRebate = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("VoltCalc - Electricity Bill Estimator");

        dbHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnit = findViewById(R.id.etUnit);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);

        Button btnCalculateSave = findViewById(R.id.btnCalculateSave);
        Button btnViewHistory = findViewById(R.id.btnViewHistory);
        Button btnAbout = findViewById(R.id.btnAbout);

        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(adapter);

        seekBarRebate.setMax(50);
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedRebate = progress / 10.0;
                tvRebateValue.setText(String.format(Locale.getDefault(), "Rebate Percentage: %.1f%%", selectedRebate));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnCalculateSave.setOnClickListener(v -> processCalculationAndSave());

        btnViewHistory.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, HistoryActivity.class));
        });

        btnAbout.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AboutActivity.class));
        });
    }

    private void processCalculationAndSave() {
        String unitStr = etUnit.getText().toString().trim();

        if (unitStr.isEmpty()) {
            etUnit.setError("Please enter electricity unit used (kWh)");
            etUnit.requestFocus();
            return;
        }

        int unit;
        try {
            unit = Integer.parseInt(unitStr);
        } catch (NumberFormatException e) {
            etUnit.setError("Invalid number format");
            etUnit.requestFocus();
            return;
        }

        if (unit < 1 || unit > 1000) {
            etUnit.setError("Unit must be between 1 and 1000 kWh");
            etUnit.requestFocus();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        double totalCharges = calculateTotalCharges(unit);
        double finalCost = calculateFinalCost(totalCharges, selectedRebate);

        tvTotalCharges.setText(String.format(Locale.getDefault(), "Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format(Locale.getDefault(), "Final Cost After Rebate: RM %.2f", finalCost));

        boolean inserted = dbHelper.insertBill(month, unit, selectedRebate, totalCharges, finalCost);
        if (inserted) {
            Toast.makeText(this, "Bill calculated & saved for " + month + "!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save bill data.", Toast.LENGTH_SHORT).show();
        }
    }

    public static double calculateTotalCharges(int unit) {
        if (unit <= 200) {
            return unit * 0.218;
        } else if (unit <= 300) {
            return (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            return (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        } else {
            return (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);
        }
    }

    public static double calculateFinalCost(double totalCharges, double rebatePercent) {
        return totalCharges - (totalCharges * (rebatePercent / 100.0));
    }
}