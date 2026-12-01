package com.example.individualassg;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnits;
    SeekBar seekBarRebate;
    TextView tvRebate;

    Button btnCalculate;

    LinearLayout layoutResult;
    TextView tvTotalCharges;
    TextView tvRebateAmount;
    TextView tvFinalCost;

    DataHelper dataHelper;

    int rebatePercentage = 0;
    int editingBillId = -1;
    boolean isEditing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        dataHelper = new DataHelper(this);

        // Connect Java variables to XML views
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebate = findViewById(R.id.tvRebate);

        btnCalculate = findViewById(R.id.btnCalculate);

        layoutResult = findViewById(R.id.layoutResult);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvRebateAmount = findViewById(R.id.tvRebateAmount);
        tvFinalCost = findViewById(R.id.tvFinalCost);

        // Set up month spinner
        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Update rebate percentage when SeekBar moves
        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        rebatePercentage = progress;
                        tvRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Calculate button
        btnCalculate.setOnClickListener(v -> calculateBill());
        int billId = getIntent().getIntExtra("BILL_ID", -1);

        if (billId != -1) {
            loadBillForEditing(billId);
        }

        Button btnAbout = findViewById(R.id.btnAbout);

        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });

        Button btnViewBills = findViewById(R.id.btnViewBills);

        btnViewBills.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

    }


    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);

        setIntent(intent);

        int billId = intent.getIntExtra("BILL_ID", -1);

        if (billId != -1) {
            loadBillForEditing(billId);
        }
    }


    private void loadBillForEditing(int billId) {

        android.database.Cursor cursor = dataHelper.getBillById(billId);

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow(DataHelper.COL_MONTH));

                int units = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DataHelper.COL_UNITS));

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DataHelper.COL_REBATE));

                spinnerMonth.setSelection(
                        ((ArrayAdapter<String>) spinnerMonth.getAdapter())
                                .getPosition(month));

                etUnits.setText(String.valueOf(units));

                seekBarRebate.setProgress(rebate);

                editingBillId = billId;
                isEditing = true;

                btnCalculate.setText("UPDATE BILL");

                Toast.makeText(this,
                        "Edit your saved bill",
                        Toast.LENGTH_SHORT).show();

            } else {
                Toast.makeText(this,
                        "Bill not found.",
                        Toast.LENGTH_SHORT).show();
            }

            cursor.close();
        }
    }

    private void calculateBill() {

        String unitsText = etUnits.getText().toString().trim();

        // Check empty input
        if (unitsText.isEmpty()) {
            etUnits.setError("Please enter electricity usage");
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

        // Check input range
        if (units < 1 || units > 1000) {
            etUnits.setError("Enter units between 1 and 1000");
            etUnits.requestFocus();
            return;
        }

        // Calculate total charges before rebate
        double totalCharges = calculateTotalCharges(units);

        // Calculate rebate amount
        double rebateAmount =
                totalCharges * rebatePercentage / 100.0;

        // Calculate final cost after rebate
        double finalCost = totalCharges - rebateAmount;

        String selectedMonth = spinnerMonth.getSelectedItem().toString();

        boolean isSaved;

        if (isEditing) {

            isSaved = dataHelper.updateBill(
                    editingBillId,
                    selectedMonth,
                    units,
                    rebatePercentage,
                    totalCharges,
                    rebateAmount,
                    finalCost
            );

            if (isSaved) {
                Toast.makeText(this, "Bill updated successfully!",
                        Toast.LENGTH_SHORT).show();

                isEditing = false;
                editingBillId = -1;
                btnCalculate.setText("CALCULATE & SAVE BILL");

                Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);

                finish();

                return;
            }

        } else {

            isSaved = dataHelper.insertBill(
                    selectedMonth,
                    units,
                    rebatePercentage,
                    totalCharges,
                    rebateAmount,
                    finalCost
            );
        }

        if (isSaved) {
            Toast.makeText(this, "Bill calculated and saved successfully!",
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save bill.",
                    Toast.LENGTH_SHORT).show();
        }

        // Display results
        tvTotalCharges.setText(
                String.format(Locale.getDefault(),
                        "RM %.2f", totalCharges)
        );

        tvRebateAmount.setText(
                String.format(Locale.getDefault(),
                        "- RM %.2f", rebateAmount)
        );

        tvFinalCost.setText(
                String.format(Locale.getDefault(),
                        "RM %.2f", finalCost)
        );

        // Show result card
        layoutResult.setVisibility(View.VISIBLE);
    }

    private double calculateTotalCharges(int units) {

        double total = 0;
        int remainingUnits = units;

        // First 200 kWh: RM 0.218 per kWh
        int firstBlock = Math.min(remainingUnits, 200);
        total += firstBlock * 0.218;
        remainingUnits -= firstBlock;

        // Next 100 kWh: RM 0.334 per kWh
        if (remainingUnits > 0) {
            int secondBlock = Math.min(remainingUnits, 100);
            total += secondBlock * 0.334;
            remainingUnits -= secondBlock;
        }

        // Next 300 kWh: RM 0.516 per kWh
        if (remainingUnits > 0) {
            int thirdBlock = Math.min(remainingUnits, 300);
            total += thirdBlock * 0.516;
            remainingUnits -= thirdBlock;
        }

        // Remaining units: RM 0.546 per kWh
        if (remainingUnits > 0) {
            total += remainingUnits * 0.546;
        }

        return total;
    }
}
