package com.example.bodycomposition;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bodycomposition.database.MeasurementEntity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {
    private final List<MeasurementEntity> measurements = new ArrayList<>();
    private HistoryViewModel model;
    private HistoryAdapter adapter;
    private Integer errorMessage;
    private boolean loaded;
    private RecyclerView list;
    private TextView message;
    private MaterialButton clear;
    private MaterialButton retry;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        ScreenInsets.apply(this, findViewById(R.id.history_root));

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.history_heading);
        }
        toolbar.setNavigationContentDescription(R.string.screen_back);
        toolbar.setNavigationOnClickListener(view -> finish());

        list = findViewById(R.id.rvHistory);
        message = findViewById(R.id.tvEmptyHistory);
        clear = findViewById(R.id.btnClearHistory);
        retry = findViewById(R.id.history_retry);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistoryAdapter(measurements, item -> {
            Intent intent = new Intent(this, HistoryDetailActivity.class);
            intent.putExtra(HistoryDetailActivity.EXTRA_MEASUREMENT_ID, item.getId());
            startActivity(intent);
        });
        list.setAdapter(adapter);

        model = new ViewModelProvider(this).get(HistoryViewModel.class);
        clear.setOnClickListener(view -> confirmClear());
        retry.setOnClickListener(view -> model.load());
        model.measurements().observe(this, entries -> {
            loaded = true;
            measurements.clear();
            measurements.addAll(entries);
            adapter.notifyDataSetChanged();
            renderState();
        });
        model.error().observe(this, error -> {
            errorMessage = error;
            renderState();
        });
        model.clearing().observe(this, clearing -> renderState());
        renderState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        model.load();
    }

    private void renderState() {
        boolean hasEntries = !measurements.isEmpty();
        list.setVisibility(hasEntries ? View.VISIBLE : View.GONE);
        message.setVisibility(!hasEntries || errorMessage != null ? View.VISIBLE : View.GONE);
        message.setText(errorMessage != null ? errorMessage
                : loaded ? R.string.history_empty : R.string.history_loading);
        retry.setVisibility(errorMessage != null ? View.VISIBLE : View.GONE);
        clear.setVisibility(hasEntries ? View.VISIBLE : View.GONE);
        clear.setEnabled(hasEntries && !Boolean.TRUE.equals(model.clearing().getValue()));
    }

    private void confirmClear() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.history_clear)
                .setMessage(R.string.history_clear_confirm)
                .setPositiveButton(R.string.history_delete, (dialog, button) -> model.clear())
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
