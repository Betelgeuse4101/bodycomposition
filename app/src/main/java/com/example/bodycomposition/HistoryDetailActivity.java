package com.example.bodycomposition;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import java.text.DateFormat;
import java.util.Date;

public class HistoryDetailActivity extends AppCompatActivity {
    static final String EXTRA_MEASUREMENT_ID = "measurement_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        long measurementId = getIntent().getLongExtra(EXTRA_MEASUREMENT_ID, -1);
        if (measurementId < 1) {
            finish();
            return;
        }

        setContentView(R.layout.activity_results);
        ScreenInsets.apply(this, findViewById(R.id.summary_root));
        ((TextView) findViewById(R.id.summary_title)).setText(R.string.history_detail);
        findViewById(R.id.summary_actions).setVisibility(View.GONE);
        View summary = findViewById(R.id.result_content);
        TextView message = findViewById(R.id.summary_message);
        summary.setVisibility(View.GONE);
        message.setVisibility(View.VISIBLE);
        message.setText(R.string.history_loading);
        View back = findViewById(R.id.summary_back);
        back.setVisibility(View.VISIBLE);
        back.setOnClickListener(view -> finish());

        HistoryViewModel model = new ViewModelProvider(this).get(HistoryViewModel.class);
        model.measurement().observe(this, entry -> {
            new MeasurementSummary(this).show(entry);
            summary.setVisibility(View.VISIBLE);
            message.setText(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                    .format(new Date(entry.getTimestamp())));
        });
        model.error().observe(this, error -> {
            if (error != null) {
                message.setText(error);
            }
        });
        model.loadDetail(measurementId);
    }
}
