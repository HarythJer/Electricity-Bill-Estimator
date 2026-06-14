package com.example.electricitybillapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.electricitybillapp.adapter.BillAdapter;
import com.example.electricitybillapp.data.*;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BillAdapter adapter;
    private BillRepository repository;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        recyclerView = findViewById(R.id.recyclerView);
        btnBack = findViewById(R.id.btnBack);

        AppDatabase database = AppDatabase.getInstance(this);
        repository = new BillRepository(database.billDao());

        adapter = new BillAdapter(bill -> {
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra("bill_id", bill.getId());
            startActivity(intent);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadData();

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadData() {
        repository.getAllBills(bills -> {
            runOnUiThread(() -> adapter.setBillList(bills));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData(); // Refresh when returning from detail
    }
}