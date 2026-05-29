package com.example.bodycomposition;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bodycomposition.database.AppDatabase;
import com.example.bodycomposition.database.MeasurementEntity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView rvHistory;
    private TextView tvEmptyHistory;
    private MaterialButton btnClearHistory;
    private HistoryAdapter adapter;
    private List<MeasurementEntity> measurements = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        initViews();
        setupToolbar();
        loadHistory();
        setupButtons();
        setupBackPressedCallback();
    }

    private void initViews() {
        rvHistory = findViewById(R.id.rvHistory);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);
        btnClearHistory = findViewById(R.id.btnClearHistory);

        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistoryAdapter(measurements, measurement -> {
            // Обработка клика по элементу - просмотр деталей
            Intent intent = new Intent(HistoryActivity.this, HistoryDetailActivity.class);
            intent.putExtra("measurement_id", measurement.getId());
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
        rvHistory.setAdapter(adapter);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("История измерений");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadHistory() {
        new Thread(() -> {
            List<MeasurementEntity> allMeasurements = AppDatabase.getInstance(this)
                    .measurementDao()
                    .getAllMeasurements();

            runOnUiThread(() -> {
                measurements.clear();
                measurements.addAll(allMeasurements);
                adapter.notifyDataSetChanged();

                if (measurements.isEmpty()) {
                    tvEmptyHistory.setVisibility(View.VISIBLE);
                    rvHistory.setVisibility(View.GONE);
                    btnClearHistory.setEnabled(false);
                } else {
                    tvEmptyHistory.setVisibility(View.GONE);
                    rvHistory.setVisibility(View.VISIBLE);
                    btnClearHistory.setEnabled(true);
                }
            });
        }).start();
    }

    private void setupButtons() {
        btnClearHistory.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Очистить историю")
                    .setMessage("Вы уверены, что хотите удалить все сохраненные измерения? Это действие нельзя отменить.")
                    .setPositiveButton("Удалить", (dialog, which) -> {
                        new Thread(() -> {
                            AppDatabase.getInstance(this).measurementDao().deleteAll();
                            runOnUiThread(() -> {
                                measurements.clear();
                                adapter.notifyDataSetChanged();
                                tvEmptyHistory.setVisibility(View.VISIBLE);
                                rvHistory.setVisibility(View.GONE);
                                btnClearHistory.setEnabled(false);
                            });
                        }).start();
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        });
    }

    private void setupBackPressedCallback() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistory();
    }
}