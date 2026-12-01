package com.example.individualassg;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    Button btnBackHistory;

    DataHelper dataHelper;

    ArrayList<String> billList;
    ArrayList<Integer> billIds;

    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewBills = findViewById(R.id.listViewBills);
        btnBackHistory = findViewById(R.id.btnBackHistory);

        dataHelper = new DataHelper(this);

        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listViewBills.setAdapter(adapter);

        btnBackHistory.setOnClickListener(v -> {
            Intent intent = new Intent(HistoryActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {

            int selectedBillId = billIds.get(position);

            Intent intent = new Intent(
                    HistoryActivity.this,
                    BillDetailsActivity.class
            );

            intent.putExtra("BILL_ID", selectedBillId);
            startActivity(intent);
        });

        loadBills();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {

        billList.clear();
        billIds.clear();

        Cursor cursor = dataHelper.getAllBills();

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                do {
                    int billId = cursor.getInt(
                            cursor.getColumnIndexOrThrow(DataHelper.COL_ID)
                    );

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow(DataHelper.COL_MONTH)
                    );

                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow(DataHelper.COL_FINAL_COST)
                    );

                    String bill = month + "\nFinal Cost: RM "
                            + String.format(Locale.getDefault(), "%.2f", finalCost);

                    billIds.add(billId);
                    billList.add(bill);

                } while (cursor.moveToNext());
            }

            cursor.close();
        }

        adapter.notifyDataSetChanged();

        if (billList.isEmpty()) {
            Toast.makeText(this,
                    "No saved bills yet.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}