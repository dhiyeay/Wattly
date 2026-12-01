package com.example.individualassg;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillDetailsActivity extends AppCompatActivity {

    DataHelper dataHelper;

    TextView tvDetailMonth, tvDetailUnits;
    TextView tvDetailTotal, tvDetailRebate;
    TextView tvDetailRebateAmount, tvDetailFinalCost;

    Button btnEditBill, btnDeleteBill, btnBackDetails;

    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        dataHelper = new DataHelper(this);

        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnits = findViewById(R.id.tvDetailUnits);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailRebateAmount = findViewById(R.id.tvDetailRebateAmount);
        tvDetailFinalCost = findViewById(R.id.tvDetailFinalCost);

        btnEditBill = findViewById(R.id.btnEditBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);
        btnBackDetails = findViewById(R.id.btnBackDetails);

        billId = getIntent().getIntExtra("BILL_ID", -1);

        loadBillDetails();

        btnBackDetails.setOnClickListener(v -> finish());

        btnEditBill.setOnClickListener(v -> {

            android.content.Intent intent =
                    new android.content.Intent(
                            BillDetailsActivity.this,
                            MainActivity.class
                    );

            intent.putExtra("BILL_ID", billId);

            intent.addFlags(
                    android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
        });

        btnDeleteBill.setOnClickListener(v -> {

            new android.app.AlertDialog.Builder(this)
                    .setTitle("Delete Bill")
                    .setMessage("Are you sure you want to delete this bill?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        boolean deleted = dataHelper.deleteBill(billId);

                        if (deleted) {
                            Toast.makeText(this,
                                    "Bill deleted successfully!",
                                    Toast.LENGTH_SHORT).show();

                            finish();

                        } else {
                            Toast.makeText(this,
                                    "Failed to delete bill.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void loadBillDetails() {

        if (billId == -1) {
            Toast.makeText(this, "Bill not found.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Cursor cursor = dataHelper.getBillById(billId);

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow(DataHelper.COL_MONTH));

                int units = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DataHelper.COL_UNITS));

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DataHelper.COL_REBATE));

                double total = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(DataHelper.COL_TOTAL));

                double rebateAmount = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(DataHelper.COL_REBATE_AMOUNT));

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(DataHelper.COL_FINAL_COST));

                tvDetailMonth.setText("Month: " + month);
                tvDetailUnits.setText("Electricity Usage: " + units + " kWh");
                tvDetailTotal.setText("Total Charges: RM " +
                        String.format(Locale.getDefault(), "%.2f", total));
                tvDetailRebate.setText("Rebate: " + rebate + "%");
                tvDetailRebateAmount.setText("Rebate Amount: RM " +
                        String.format(Locale.getDefault(), "%.2f", rebateAmount));
                tvDetailFinalCost.setText("Final Cost: RM " +
                        String.format(Locale.getDefault(), "%.2f", finalCost));

            } else {
                Toast.makeText(this, "Bill not found.",
                        Toast.LENGTH_SHORT).show();
                finish();
            }

            cursor.close();
        }
    }
}