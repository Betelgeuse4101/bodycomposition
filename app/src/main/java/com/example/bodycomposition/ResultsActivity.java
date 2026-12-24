package com.example.bodycomposition;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.bodycomposition.models.BodyComposition;
import com.example.bodycomposition.models.CalculationResult;
import com.google.android.material.button.MaterialButton;

import java.util.UUID;

public class ResultsActivity extends AppCompatActivity {
    private static final String STATE_SAVED = "measurement_saved";
    private static final String STATE_ATTEMPT = "save_attempt_id";
    private ResultsViewModel model;
    private String saveAttempt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        BodyComposition input = (BodyComposition) getIntent().getSerializableExtra("body_composition");
        if (input == null) {
            finish();
            return;
        }
        saveAttempt = savedInstanceState == null ? null : savedInstanceState.getString(STATE_ATTEMPT);
        if (saveAttempt == null) {
            saveAttempt = UUID.randomUUID().toString();
        }
        model = new ViewModelProvider(this).get(ResultsViewModel.class);
        CalculationResult result;
        try {
            result = model.calculate(input);
        } catch (IllegalArgumentException error) {
            Toast.makeText(this, R.string.result_unavailable, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_results);
        ScreenInsets.apply(this, findViewById(R.id.summary_root));
        new MeasurementSummary(this).show(input, result);
        MaterialButton save = findViewById(R.id.btnSaveMeasurement);
        MaterialButton history = findViewById(R.id.btnHistory);
        TextView status = findViewById(R.id.save_status);
        save.setOnClickListener(view -> model.save(saveAttempt, input));
        history.setOnClickListener(view -> startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.btnNewCalculation).setOnClickListener(view -> finish());
        model.restoreSaved(savedInstanceState != null && savedInstanceState.getBoolean(STATE_SAVED));
        model.saveState().observe(this, state -> {
            save.setEnabled(state == ResultsViewModel.SaveState.READY
                    || state == ResultsViewModel.SaveState.ERROR);
            history.setEnabled(state != ResultsViewModel.SaveState.SAVING);
            switch (state) {
                case READY:
                    status.setText(R.string.result_save_ready);
                    break;
                case SAVING:
                    status.setText(R.string.result_saving);
                    break;
                case SAVED:
                    status.setText(R.string.result_saved);
                    break;
                case ERROR:
                    status.setText(R.string.result_save_failed);
                    break;
            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_ATTEMPT, saveAttempt);
        outState.putBoolean(STATE_SAVED, model != null
                && model.saveState().getValue() == ResultsViewModel.SaveState.SAVED);
    }
}
