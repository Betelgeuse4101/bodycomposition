package com.example.bodycomposition;

import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.bodycomposition.database.AppDatabase;
import com.example.bodycomposition.database.MeasurementEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HistoryDetailActivity extends AppCompatActivity {

    private TextView tvDate, tvName, tvBMI, tvHeight, tvWeight, tvBMIStatus;
    private TextView tvFatValue, tvMuscleValue, tvBoneValue, tvRemainingValue;
    private TextView tvSpecificGravity, tvWaterPercent;
    private ProgressBar progressFat, progressMuscle, progressBone;

    private long measurementId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_detail);

        measurementId = getIntent().getLongExtra("measurement_id", -1);

        if (measurementId == -1) {
            finish();
            return;
        }

        initViews();
        setupToolbar();
        loadMeasurement();
        setupBackPressedCallback();
    }

    private void initViews() {
        tvDate = findViewById(R.id.tvDate);
        tvName = findViewById(R.id.tvName);
        tvBMI = findViewById(R.id.tvBMI);
        tvHeight = findViewById(R.id.tvHeight);
        tvWeight = findViewById(R.id.tvWeight);
        tvBMIStatus = findViewById(R.id.tvBMIStatus);

        tvFatValue = findViewById(R.id.tvFatValue);
        tvMuscleValue = findViewById(R.id.tvMuscleValue);
        tvBoneValue = findViewById(R.id.tvBoneValue);
        tvRemainingValue = findViewById(R.id.tvRemainingValue);

        tvSpecificGravity = findViewById(R.id.tvSpecificGravity);
        tvWaterPercent = findViewById(R.id.tvWaterPercent);

        progressFat = findViewById(R.id.progressFat);
        progressMuscle = findViewById(R.id.progressMuscle);
        progressBone = findViewById(R.id.progressBone);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Детали измерения");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadMeasurement() {
        new Thread(() -> {
            MeasurementEntity measurement = AppDatabase.getInstance(this)
                    .measurementDao()
                    .getMeasurementById(measurementId);

            runOnUiThread(() -> {
                if (measurement != null) {
                    displayMeasurement(measurement);
                } else {
                    finish();
                }
            });
        }).start();
    }

    private void displayMeasurement(MeasurementEntity m) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault());
        tvDate.setText(sdf.format(new Date(m.getTimestamp())));

        String genderText = m.getGender().equals("M") ? "Мужчина" : "Женщина";
        tvName.setText(m.getName() + ", " + m.getAge() + " лет • " + genderText);

        tvBMI.setText(String.format("%.1f", m.getBmi()));
        tvHeight.setText(m.getHeight() + " см");
        tvWeight.setText(m.getWeight() + " кг");

        String bmiStatus = getBMIInterpretation(m.getBmi());
        tvBMIStatus.setText(bmiStatus);
        tvBMIStatus.setBackgroundColor(getBMIColor(m.getBmi()));

        tvFatValue.setText(String.format("%.1f кг (%.1f%%)", m.getFatAbsolute(), m.getFatPercentage()));
        tvMuscleValue.setText(String.format("%.1f кг (%.1f%%)", m.getMuscleAbsolute(), m.getMusclePercentage()));
        tvBoneValue.setText(String.format("%.1f кг (%.1f%%)", m.getBoneAbsolute(), m.getBonePercentage()));

        double remainingPct = 100 - m.getFatPercentage() - m.getMusclePercentage() - m.getBonePercentage();
        double remainingAbs = m.getWeight() - m.getFatAbsolute() - m.getMuscleAbsolute() - m.getBoneAbsolute();
        tvRemainingValue.setText(String.format("%.1f кг (%.1f%%)", remainingAbs, remainingPct));

        tvSpecificGravity.setText(String.format("%.3f г/см³", m.getSpecificGravity()));
        tvWaterPercent.setText(String.format("%.1f%%", m.getWaterPercent()));

        progressFat.setProgress(Math.min(50, (int) Math.round(m.getFatPercentage())));
        progressMuscle.setProgress(Math.min(60, (int) Math.round(m.getMusclePercentage())));
        progressBone.setProgress(Math.min(20, (int) Math.round(m.getBonePercentage())));
    }

    private String getBMIInterpretation(double bmi) {
        if (bmi < 18.5) return "Недостаточный вес";
        else if (bmi < 25) return "Нормальный вес";
        else if (bmi < 30) return "Избыточный вес";
        else return "Ожирение";
    }

    private int getBMIColor(double bmi) {
        if (bmi < 18.5) return 0xFFF39C12;
        else if (bmi < 25) return 0xFF27AE60;
        else if (bmi < 30) return 0xFFF39C12;
        else return 0xFFE74C3C;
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
}